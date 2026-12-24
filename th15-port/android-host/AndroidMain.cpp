// Touhou 15 for Android: first-pass SDL2 entry point (libmain.so -> SDL_main).
//
// Derived from saekaze/th15-switch src/main.cpp (CC0), which in turn replaces
// the upstream browser runtime. The game and host stay upstream's code; this
// file supplies the Android lifecycle, app-private storage, touch-to-keyboard
// policy and the JNI hooks used by GameActivity.
#include "ApplicationState.hpp"
#include "Language.hpp"
#include "LoadingScreen.hpp"
#include "Platform.hpp"
#include "SdlCompat.hpp"
#include "../game/GameKeyboard.hpp"
#include "../portable/sdl/FrameCadence.hpp"
#include "../portable/input/TouchController.hpp"
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <cstring>
#include <set>
#include <memory>
#ifdef __ANDROID__
#include <jni.h>
#include <SDL_system.h>
#endif
#ifdef __SWITCH__
#include <switch.h>
#endif

namespace th15::sdl {
namespace {
std::unique_ptr<ApplicationState> app;
struct Key {const char* code;const char* sdl;u32 scan,vk;bool hosted=false;SDL_Scancode native=SDL_SCANCODE_UNKNOWN;};
#include "../portable/input/KeyboardMap.inc"
touhou::input::TouchController gestures;
GameInput controls;
std::set<int> fingers;              // Android pointers currently down
double fire_until=0;                // hold-to-shoot grace after the last lift
std::uint32_t bomb_serial=0, escape_serial=0; // black-bar Bomb / overlay Esc
int bomb_side=1;                    // +1 right bar (right-handed), -1 left bar
bool cheat_move=false;              // uncapped touch drag, launcher option
bool power_saver=false;             // optional 30 fps presentation; logic stays 60 Hz
double window_start=0;u32 window_ticks=0;float measured_fps=60;
// Presentation counts committed frames, independently of simulation ticks
// and replay acceleration (upstream's on-screen FPS figure).
double presentation_start=-1;u32 presentation_frames=0;float presentation_fps=60;
FrameCallback fps_drawing;
touhou::sdl::Statistics perf_previous{};
double perf_tick_seconds=0;u32 perf_ticks=0;

void log_performance(float fps,u32 frames){
    auto& s=app->graphics.backend.stats;
    auto delta=[](u32 now,u32 before){return now-before;};
    host::log("perf: %.1f fps frames=%u ticks=%u calls=%u batches=%u gl_draws=%u vertex_buffers=%u sub_uploads=%u uniforms=%u program_switches=%u vao_switches=%u texture_binds=%u step_ms=%.2f",
        double(fps),frames,perf_ticks,delta(s.calls,perf_previous.calls),delta(s.batches,perf_previous.batches),
        delta(s.drawCalls,perf_previous.drawCalls),delta(s.bufferCalls,perf_previous.bufferCalls),
        delta(s.bufferSubUpdates,perf_previous.bufferSubUpdates),delta(s.uniformCalls,perf_previous.uniformCalls),
        delta(s.programSwitches,perf_previous.programSwitches),delta(s.vaoSwitches,perf_previous.vaoSwitches),
        delta(s.textureBinds,perf_previous.textureBinds),perf_tick_seconds*1000.0);
    perf_previous=s;perf_tick_seconds=0;perf_ticks=0;
}

i32 draw_frame_rate(void*){
    if(!app||app->title||app->ending||!app->run)return 1;
    // Original 4336e0 / 40c800: draw priority 72, small ASCII font, no shadow.
    // A 30 fps power-saver display is intentional, not a red performance
    // warning. Keep the original 60 fps thresholds when that mode is off.
    const float red=power_saver?20.f:30.f,amber=power_saver?27.f:40.f;
    HudTextStyle style;style.font=1;style.color=presentation_fps<red?0xff5050ff:presentation_fps<amber?0xffa0a0ff:0xffffffff;
    char text[32];std::snprintf(text,sizeof text,"%2.1ffps",double(presentation_fps)+.05);
    return app->captions.enqueue({{588,470,0},style,text})?1:5;
}
Key* key(const char* code){for(auto& k:keyboard_map)if(!std::strcmp(k.code,code))return &k;return nullptr;}
void host_key(const char* code,bool down){if(auto* k=key(code))k->hosted=down;}
void clear_inputs(){
    for(auto& k:keyboard_map)k.hosted=false;gestures.reset();controls={};fingers.clear();fire_until=0;
    if(app){app->keyboard_state={};app->touch={};if(app->scene())app->scene()->battle.player->motion.touch={};}
}
touhou::input::TouchState touch_state(){
    touhou::input::TouchState value;if(!app||!app->scene()||!app->session)return value;
    if(app->pause&&app->pause->state.screen!=PauseScreen::Inactive)return value;
    if(app->progress.replay){value.context=3;return value;}
    auto& stage=*app->scene();if(stage.messages.active()){value.context=2;return value;}
    auto& player=*stage.battle.player;auto& motion=player.motion;
    value.context=1;value.instance=app->progress.stage;value.ready=player.life.state==1&&!(app->progress.scene_flags&(4|0x70|0x4000|0x10000));
    value.x=motion.position.x;value.y=motion.position.y;value.fast=float(motion.normal_speed)/128;value.slow=float(motion.focus_speed)/128;
    value.min_x=-184;value.max_x=184;value.min_y=32;value.max_y=432;return value;
}

// Switch controller as TH15's gamepad (upstream samples an SDL joystick the
// same way): Key Config binds shot / bomb / focus / pause to these button
// numbers, and the Switch defaults below give the layout of the other ports.
//   0 B  1 A  2 L/ZL  3 R/ZR  4 +  5 X  6 Y
// The d-pad and sticks only move - they are never buttons, so Key Config
// cannot pick them. R/ZR also holds Ctrl (skip dialogue) and X / Y keep their
// Enter / Retry shortcuts while no action is bound to them. − = snapshot.
constexpr i16 switch_defaults[4]{0,1,2,4}; // shot B, bomb A, focus L, pause +
struct PadInput {u32 buttons=0;float x=0,y=0;bool minus=false;};
#ifdef __SWITCH__
PadState pad;
PadInput read_pad(){
    padUpdate(&pad);PadInput p;if(!padIsConnected(&pad))return p;
    const u64 held=padGetButtons(&pad);const auto stick=padGetStickPos(&pad,0);
    const u64 map[7]{HidNpadButton_B,HidNpadButton_A,HidNpadButton_L|HidNpadButton_ZL,HidNpadButton_R|HidNpadButton_ZR,HidNpadButton_Plus,HidNpadButton_X,HidNpadButton_Y};
    for(u32 b=0;b<7;++b)if(held&map[b])p.buttons|=1u<<b;
    p.x=float(stick.x)/32768;p.y=-float(stick.y)/32768;
    if(held&HidNpadButton_Left)p.x=-1;if(held&HidNpadButton_Right)p.x=1;if(held&HidNpadButton_Up)p.y=-1;if(held&HidNpadButton_Down)p.y=1;
    p.minus=held&HidNpadButton_Minus;return p;
}
#else
PadInput read_pad(){return {};}
#endif
bool snapshot_held=false,snapshot_requested=false;

// Upstream sample_controller: bound buttons -> actions, half-way stick -> arrows.
u32 controller_keys(const PadInput& pad){
    u32 keys=0;constexpr u32 actions[]={1,2,8,0x100};
    for(u32 i=0;i<4;i++){const i32 binding=app->controller.values[i];if(binding>=0&&(pad.buttons&(1u<<(u32(binding)&31))))keys|=actions[i];}
    if(pad.x<-.5f)keys|=0x40;if(pad.x>.5f)keys|=0x80;if(pad.y<-.5f)keys|=0x10;if(pad.y>.5f)keys|=0x20;return keys;
}
bool bound(i32 button){for(u32 i=0;i<4;i++)if(app->controller.values[i]==button)return true;return false;}

void touch_event(const SDL_Event& e){
    // SDL2 reports touches normalised to the whole screen; the game wants the
    // 4:3 picture, pillarboxed inside it. Unlike the Switch host, coordinates
    // are deliberately not clamped: dragging into a black bar must keep moving
    // the player until the playfield bound stops them.
    const auto& p=app->graphics.backend.picture;if(p.width<=0||p.height<=0)return;
    const float x=(e.tfinger.x*p.drawable_width-p.x)/p.width,y=(e.tfinger.y*p.drawable_height-p.y)/p.height;
    const bool down=e.type==SDL_FINGERDOWN,up=e.type==SDL_FINGERUP;
    if(down)fingers.insert(int(e.tfinger.fingerId));else if(up)fingers.erase(int(e.tfinger.fingerId));
    if(!fingers.empty())fire_until=host::seconds()+.18;
    // TH10 scheme: tap the black bar on the dominant-hand side to Bomb. The
    // other bar stays drag space; this finger is not forwarded as a gesture.
    if(down&&bomb_side!=0&&p.width<p.drawable_width){
        if((bomb_side>0&&x>1.f)||(bomb_side<0&&x<0.f)){++bomb_serial;return;}
    }
    const int type=down?0:up?2:1;
    gestures.pointer(type,int(e.tfinger.fingerId),x,y,SDL_GetTicks(),touch_state(),false);
}

bool sample_and_tick(bool draw=true){
    // TH10 control scheme: any held finger shoots, a second finger focuses,
    // and Bomb is triggered by tapping the dominant-hand black bar above.
    // Menus and dialogue keep using TouchController's own tap / slide gestures.
    const bool firing=!fingers.empty()||host::seconds()<fire_until;
    gestures.controls(firing,fingers.size()>1,bomb_serial,escape_serial,0,0);
    gestures.unlimited=cheat_move;
    const PadInput pad=read_pad();
    host_key("ControlLeft",pad.buttons&(1u<<3));
    host_key("Enter",(pad.buttons&(1u<<5))&&!bound(5));host_key("KeyR",(pad.buttons&(1u<<6))&&!bound(6));
    if(pad.minus&&!snapshot_held)snapshot_requested=true;snapshot_held=pad.minus;
    bool keys[256]{};const auto* physical=SDL_GetKeyboardState(nullptr);
    for(const auto& k:keyboard_map)if(k.hosted||(k.native!=SDL_SCANCODE_UNKNOWN&&physical[k.native])){if(k.vk<256)keys[k.vk]=true;if(k.vk>=160&&k.vk<=165)keys[16+(k.vk-160)/2]=true;if(k.scan==28||k.scan==156)keys[13]=true;}
    app->keyboard_state.format=2;for(u32 i=0;i<256;i++)app->keyboard_state.keys[i]=keys[i]?128:0;
    const auto sample=gestures.sample(touch_state(),SDL_GetTicks(),keys[16],keys[37]||keys[38]||keys[39]||keys[40]);
    for(u32 i=0;i<256;i++)keys[i]=keys[i]||sample.keys[i];app->touch={sample.motion,sample.x,sample.y};
    const u32 held=keyboard_keys(keys)|controller_keys(pad);controls.update(held);app->controller_buttons=pad.buttons;
    app->numbered_chapter=0;for(u32 i=1;i<=9;i++)if(keys[48+i]){app->numbered_chapter=i;break;}
    const bool ok=app->step(controls.held,controls.pressed,controls.repeated,measured_fps,false,draw);
    const double now=host::seconds();if(!window_start)window_start=now;
    if(ok){window_ticks++;const double duration=now-window_start;if(duration>=1){measured_fps=float(window_ticks/duration);window_ticks=0;window_start=now;}}
    return ok;
}

// Switch port: black until sig.anm and ascii.anm are in, then the original
// start-up screen (LoadingScreen) while the glyphs are baked (first launch
// only; later launches reuse fontcache/) and the title's images load.
void black(){
    auto& gpu=app->graphics.backend;gpu.state.target=GraphicsDevice::screen;gpu.state.depth=GraphicsDevice::depth;gpu.viewport({0,0,640,480,0,1});
    gpu.clear(1,0xff000000,1,0);gpu.present(GraphicsDevice::screen);SDL_PumpEvents();
}

// Switch port: '−' saves the current frame as a BMP into snapshot/ next to
// the saves, like the PC game's snapshot folder.
bool snapshot(){
    auto& gpu=app->graphics.backend;gpu.flush();gpu.read(GraphicsDevice::screen);auto* image=app->graphics.pixels(GraphicsDevice::screen);if(!image||image->pixels.empty())return false;
    const auto dir=host::paths().save_file("snapshot");host::make_directory(dir);char file[64];std::string path;
    for(u32 n=0;n<1000;++n){std::snprintf(file,sizeof(file),"/th15_%03u.bmp",n);path=dir+file;if(!host::exists(path))break;}
    const u32 w=image->width,h=image->height,row=w*3,pad=(4-row%4)%4,size=54+(row+pad)*h;std::vector<u8> bmp(size,0);
    auto put=[&](u32 at,u32 v,u32 n){for(u32 i=0;i<n;++i)bmp[at+i]=u8(v>>(8*i));};
    bmp[0]='B';bmp[1]='M';put(2,size,4);put(10,54,4);put(14,40,4);put(18,w,4);put(22,h,4);put(26,1,2);put(28,24,2);put(34,size-54,4);
    for(u32 y=0;y<h;++y){const u8* src=image->pixels.data()+(h-1-y)*image->pitch;u8* dst=bmp.data()+54+y*(row+pad);for(u32 x=0;x<w;++x){dst[x*3]=src[x*4];dst[x*3+1]=src[x*4+1];dst[x*3+2]=src[x*4+2];}}
    const bool ok=host::write_file(path,bmp);host::log("snapshot %s: %s",path.c_str(),ok?"ok":"failed");return ok;
}

#ifdef __ANDROID__
void android_show_error(const std::string& message);
#endif
void fatal(const std::string& message){
    host::log("fatal: %s",message.c_str());
#ifdef __ANDROID__
    // Surface the actual reason in the Java activity as well as writing the
    // persistent th15-android.log; previously init failures vanished silently.
    android_show_error(message);
#endif
    // Tear down the game (GL context, window, audio) so the console can take
    // the framebuffer, then wait for +.
    app.reset();SDL_Quit();
#ifdef __SWITCH__
    consoleInit(nullptr);
    std::printf("\n  Touhou 15: Legacy of Lunatic Kingdom - Switch port\n\n  Error: %s\n\n",message.c_str());
    std::printf("  Data folder: %s\n  Needed: th15.dat (v1.00b) and msgothic.ttc. Optional: thbgm.dat\n\n  Press + to exit.\n",host::paths().data.c_str());
    consoleUpdate(nullptr);
    while(appletMainLoop()){padUpdate(&pad);if(padGetButtonsDown(&pad)&HidNpadButton_Plus)break;consoleUpdate(nullptr);}
    consoleExit(nullptr);
#else
    std::fprintf(stderr,"%s\n",message.c_str());
#endif
}

void request_escape(){++escape_serial;}
void set_handedness(bool left){bomb_side=left?-1:1;}
void set_cheat_move(bool on){cheat_move=on;}
void set_power_saver(bool on){power_saver=on;}
void set_beautification(bool enabled){
    host::set_beautification_enabled(enabled);
    host::log("beautification requested=%d",enabled?1:0);
}

#ifdef __ANDROID__
// The Java activity owns the UI; these two helpers only report status to it.
void android_show_error(const std::string& message){
    JNIEnv* env=static_cast<JNIEnv*>(SDL_AndroidGetJNIEnv());
    jobject activity=static_cast<jobject>(SDL_AndroidGetActivity());
    if(!env||!activity)return;
    jclass cls=env->GetObjectClass(activity);
    jmethodID method=env->GetMethodID(cls,"showErrorAndFinish","(Ljava/lang/String;)V");
    if(method){jstring text=env->NewStringUTF(message.c_str());env->CallVoidMethod(activity,method,text);if(text)env->DeleteLocalRef(text);}
    env->DeleteLocalRef(cls);env->DeleteLocalRef(activity);
}
void android_finish(){
    JNIEnv* env=static_cast<JNIEnv*>(SDL_AndroidGetJNIEnv());
    jobject activity=static_cast<jobject>(SDL_AndroidGetActivity());
    if(!env||!activity)return;
    jclass cls=env->GetObjectClass(activity);
    jmethodID method=env->GetMethodID(cls,"requestFinish","()V");
    if(method)env->CallVoidMethod(activity,method);
    env->DeleteLocalRef(cls);env->DeleteLocalRef(activity);
}
#endif

bool start(){
    app=std::make_unique<ApplicationState>();
    if(!app->graphics.initialize()){app->failure=app->graphics.error;return false;}
    black();const double begin=host::seconds();
    auto loading=std::make_unique<LoadingScreen>(*app);auto* screen=loading.get(); // ~80 KB of animation slots: not on the stack
    const auto pump=[screen]{screen->pump();};
    app->loading_ready=[screen]{screen->start();};app->loading_step=app->graphics.prepared=pump;app->fonts.progress=[screen](float){screen->pump();};
    const bool ok=app->initialize(true);screen->stop();app->loading_ready=app->loading_step=app->graphics.prepared=nullptr;app->fonts.progress=nullptr;loading.reset();
    if(!ok)return false;
    host::log("game initialised in %.1fs",host::seconds()-begin);
    // First launch (no th15.cfg yet) leaves every action on button 0; use the
    // Switch layout instead. Key Config changes are kept afterwards.
    auto& v=app->controller.values;
    if(v[0]==v[1]&&v[1]==v[2]&&v[2]==v[3]){for(u32 i=0;i<4;i++)v[i]=switch_defaults[i];if(!app->save(app->controller))return false;}
    fps_drawing.owner=nullptr;fps_drawing.enabled=true;fps_drawing.run=draw_frame_rate;
    if(app->scheduler.add(fps_drawing,FramePass::Draw,72)<0)return app->fail("Frame-rate draw callback registration failed");
    for(auto& k:keyboard_map)k.native=SDL_GetScancodeFromName(k.sdl);
    // Bomb is exclusively the dominant-hand bar (no double-tap Bomb) as in TH10.
    gestures.double_tap=false;
    gestures.unlimited=false;
    clear_inputs();return true;
}
}
}

#ifdef __ANDROID__
extern "C" JNIEXPORT void JNICALL Java_com_zun_th15_GameActivity_nativeSetLanguage(JNIEnv*,jclass,jint index){
    using th15::host::GameLanguage;
    th15::host::set_language(index==1?GameLanguage::English:index==2?GameLanguage::SimplifiedChinese:GameLanguage::Japanese);
}
extern "C" JNIEXPORT void JNICALL Java_com_zun_th15_GameActivity_nativeTapEsc(JNIEnv*,jclass){
    th15::sdl::request_escape();
}
extern "C" JNIEXPORT void JNICALL Java_com_zun_th15_GameActivity_nativeSetHandedness(JNIEnv*,jclass,jint leftHanded){
    th15::sdl::set_handedness(leftHanded!=0);
}
extern "C" JNIEXPORT void JNICALL Java_com_zun_th15_GameActivity_nativeSetCheatMove(JNIEnv*,jclass,jboolean on){
    th15::sdl::set_cheat_move(on!=JNI_FALSE);
}
extern "C" JNIEXPORT void JNICALL Java_com_zun_th15_GameActivity_nativeSetPowerSaver(JNIEnv*,jclass,jboolean on){
    th15::sdl::set_power_saver(on!=JNI_FALSE);
}
extern "C" JNIEXPORT void JNICALL Java_com_zun_th15_GameActivity_nativeSetBeautification(JNIEnv*,jclass,jboolean enabled){
    th15::sdl::set_beautification(enabled!=JNI_FALSE);
}
#endif

int main(int argc,char** argv){
    using namespace th15::sdl;namespace host=th15::host;using th15::u32;
    host::locate_data(argc,argv);
#ifdef __SWITCH__
    padConfigureInput(1,HidNpadStyleSet_NpadStandard);padInitializeDefault(&pad);
    appletSetFocusHandlingMode(AppletFocusHandlingMode_SuspendHomeSleep);
#endif
    host::log("th15-android: data %s language %s",host::paths().data.c_str(),host::language_code());
    host::log("th15-android: beautification requested=%d",host::beautification_enabled()?1:0);
    host::log("th15-android: power saver requested=%d",power_saver?1:0);
    if(!host::exists(host::paths().data_file("th15.dat"))){fatal("th15.dat not found");return 1;}
    if(!start()){fatal(app?app->failure:"start-up failed");return 1;}
    // Vsync paces the loop at the panel's 60 Hz: one game tick per swap.
    // Measured time only adds catch-up ticks after a real stall (bounded to
    // 4 like upstream FrameCadence), so vsync jitter never drops a frame.
    constexpr double interval=touhou::sdl::FrameCadence::interval;
    double debt=0,previous=host::seconds();bool running=true,ok=true,foreground=true;u32 power_phase=0;
    presentation_start=previous;
    perf_previous=app->graphics.backend.stats;
    while(running&&ok
#ifdef __SWITCH__
          &&appletMainLoop()
#endif
    ){
        SDL_Event e;while(SDL_PollEvent(&e)){
            if(e.type==SDL_QUIT)running=false;
            else if(e.type==SDL_FINGERDOWN||e.type==SDL_FINGERUP||e.type==SDL_FINGERMOTION)touch_event(e);
            else if(e.type==SDL_APP_WILLENTERBACKGROUND){foreground=false;clear_inputs();if(app)app->audio_device.suspend(true);}
            else if(e.type==SDL_APP_DIDENTERFOREGROUND){foreground=true;clear_inputs();previous=host::seconds();debt=0;power_phase=0;if(app)app->audio_device.suspend(false);}
            else if(e.type==SDL_WINDOWEVENT&&e.window.event==SDL_WINDOWEVENT_FOCUS_LOST)clear_inputs();
        }
        if(!foreground){
            // TH10-style audio suspension left a 16 ms polling loop awake in
            // the background. Block on the SDL event queue instead: resume is
            // woken immediately by DIDENTERFOREGROUND and the launcher/title
            // no longer burns CPU (or keeps a high refresh clock) while hidden.
            SDL_Event waiting;
            if(SDL_WaitEventTimeout(&waiting,500)){
                if(waiting.type==SDL_QUIT)running=false;
                else if(waiting.type==SDL_APP_DIDENTERFOREGROUND){foreground=true;clear_inputs();previous=host::seconds();debt=0;power_phase=0;if(app)app->audio_device.suspend(false);}
            }
            continue;
        }
        const double now=host::seconds();debt+=std::clamp(now-previous,0.,.1);previous=now;
        u32 ticks=u32(std::floor((debt+interval*.5)/interval));ticks=std::min(4u,std::max(ticks,1u));
        debt=std::clamp(debt-ticks*interval,-interval*.5,.1);
        app->graphics.backend.defer=true;u32 completed=0;
        const double tick_begin=host::seconds();u32 presented=0;
        for(u32 n=0;n<ticks&&ok;++n){
            // Power-saver display: update every 60 Hz tick but submit a
            // picture only on alternate ticks. That removes half the GPU draw
            // commands and half the 640x480 -> screen blits, not game speed.
            const bool draw=!power_saver||(power_phase++&1u)==0;
            ok=sample_and_tick(draw);++completed;
            if(ok&&app->drew_last)++presented;
            if(app->exiting)break;
        }
        perf_tick_seconds+=host::seconds()-tick_begin;perf_ticks+=completed;
        if(ok&&snapshot_requested){snapshot_requested=false;snapshot();}
        app->graphics.backend.commit();app->graphics.backend.defer=false;app->audio_device.pump();
        if(ok&&presented)presentation_frames+=presented;
        const double elapsed=host::seconds()-presentation_start;if(elapsed>=1){
            const u32 frames=presentation_frames;presentation_fps=float(frames/elapsed);
            log_performance(presentation_fps,frames);
            presentation_start=host::seconds();presentation_frames=0;
        }
        if(ok&&app->exiting)running=false; // title menu Quit
    }
    if(!ok){fatal(app->failure.empty()?"game stopped":app->failure);return 1;}
    app->save_settings();
    app.reset();
    SDL_Quit();
#ifdef __ANDROID__
    android_finish();
#endif
    return 0;
}
