#include "FontDevice.hpp"
#include "FontBaker.hpp"
#include "Language.hpp"
#include "Platform.hpp"
#include <cstdio>
#include <unordered_map>
namespace th15::sdl {
namespace {
#include "zh_spellmap.inc" // generated CP932 key -> GBK value dictionary
#include "en_spellmap.inc" // generated CP932 key -> English CP932 value dictionary

const std::string* chinese_translation(const std::string& source){
    static bool ready=false;static std::unordered_map<std::string,std::string> table;
    if(!ready){
        ready=true;
        if(sizeof(zh_spellmap_blob)>=12&&!std::memcmp(zh_spellmap_blob,"TH15ZHSP",8)){
            auto u16=[](const u8* p){return u32(p[0])|u32(p[1])<<8;};
            auto u32le=[](const u8* p){return u32(p[0])|u32(p[1])<<8|u32(p[2])<<16|u32(p[3])<<24;};
            const u8* end=zh_spellmap_blob+sizeof(zh_spellmap_blob);const u8* p=zh_spellmap_blob+8;
            if(p+4<=end){const u32 count=u32le(p);p+=4;
                for(u32 i=0;i<count&&p+4<=end;++i){const u32 kn=u16(p),vn=u16(p+2);p+=4;if(kn+vn>size_t(end-p))break;
                    table.emplace(std::string(reinterpret_cast<const char*>(p),kn),std::string(reinterpret_cast<const char*>(p+kn),vn));p+=kn+vn;
                }
            }
        }
    }
    const auto found=table.find(source);return found==table.end()?nullptr:&found->second;
}

const std::string* english_translation(const std::string& source){
    static bool ready=false;static std::unordered_map<std::string,std::string> table;
    if(!ready){
        ready=true;
        if(sizeof(en_spellmap_blob)>=12&&!std::memcmp(en_spellmap_blob,"TH15ENSP",8)){
            auto u16=[](const u8* p){return u32(p[0])|u32(p[1])<<8;};
            auto u32le=[](const u8* p){return u32(p[0])|u32(p[1])<<8|u32(p[2])<<16|u32(p[3])<<24;};
            const u8* end=en_spellmap_blob+sizeof(en_spellmap_blob);const u8* p=en_spellmap_blob+8;
            if(p+4<=end){const u32 count=u32le(p);p+=4;
                for(u32 i=0;i<count&&p+4<=end;++i){const u32 kn=u16(p),vn=u16(p+2);p+=4;if(kn+vn>size_t(end-p))break;
                    table.emplace(std::string(reinterpret_cast<const char*>(p),kn),std::string(reinterpret_cast<const char*>(p+kn),vn));p+=kn+vn;
                }
            }
        }
    }
    const auto found=table.find(source);return found==table.end()?nullptr:&found->second;
}

std::string file_name(u32 slot){return slot<13?"font"+std::to_string(slot)+".bin":slot==13?"cp932.bin":"blend4444.bin";}
// Bumped whenever the baker output changes; also keyed on the source font.
std::string bake_stamp(){
    std::string stamp=std::string("th15-android-fontbake-4-")+host::language_code();const auto path=host::paths().data_file("msgothic.ttc");
    FILE* f=std::fopen(path.c_str(),"rb");long size=-1;if(f){std::fseek(f,0,SEEK_END);size=std::ftell(f);std::fclose(f);}
    return stamp+" msgothic.ttc="+std::to_string(size);
}
}
// Switch port: upstream loads each table lazily from /fonts/ (baked offline
// with Windows GDI). Here all fifteen come, in order, from:
//   1. <data>/fonts/ - those GDI tables, if copied from an upstream web build;
//   2. <save>/fontcache/ - a previous FreeType bake (see FontBaker.hpp);
//   3. a fresh FreeType bake, written to fontcache/ for the next launch.
bool FontDevice::load(u32 slot){if(slot>=loaded.size()){error="Font slot outside range";return false;}if(!loaded[slot]){error="Font table "+file_name(slot)+" unavailable";return false;}return true;}
bool FontDevice::initialize(){
    if(loaded[13]&&loaded[14])return true;
    // GBK lead bytes include 0xA1..0xDF, which CP932 treats as half-width
    // single bytes. Set this before drawing any translated string.
    raster.glyphs.set_encoding(host::uses_gbk());
    auto load_dir=[&](const std::string& dir){
        // Fonts 0-7 plus the two shared tables are required; 8-12 (fallback
        // mode only) are used when present.
        auto needed=[](u32 n){return n<8||n>=13;};std::vector<u8> data[15];
        for(u32 n=0;n<15;++n)if(!host::read_file(dir+"/"+file_name(n),data[n],32*1024*1024)&&needed(n))return false;
        TextRaster fresh;for(u32 n=0;n<15;++n)if(!data[n].empty()&&!fresh.glyphs.load(n,data[n].data(),u32(data[n].size()))&&needed(n))return false;
        for(u32 n=0;n<15;++n)loaded[n]=!data[n].empty()&&raster.glyphs.load(n,data[n].data(),u32(data[n].size()));return raster.glyphs.ready();
    };
    const auto original=host::paths().data_file("fonts");
    // Pre-baked Switch/GDI tables only carry CP932 glyphs, never use them for
    // the Chinese GBK map. Each language also gets an isolated cache directory.
    if(!host::uses_gbk()&&load_dir(original)){host::log("fonts: original GDI tables from %s",original.c_str());return true;}
    const auto cacheRoot=host::paths().save_file("fontcache");
    const auto cache=cacheRoot+"/"+host::language_code();
    const auto stamp=bake_stamp();std::vector<u8> saved;
    if(host::read_file(cache+"/stamp.txt",saved,4096)&&std::string(saved.begin(),saved.end())==stamp&&load_dir(cache)){host::log("fonts: cached bake");return true;}
    host::log("fonts: baking glyph tables (first launch only)...");const double begin=host::seconds();
    host::BakedFonts baked;if(!host::bake_fonts(baked,error,progress))return false;
    for(u32 n=0;n<15;++n)if(!baked.files[n].empty()&&!(loaded[n]=raster.glyphs.load(n,baked.files[n].data(),u32(baked.files[n].size())))){error="Baked font table rejected: "+file_name(n);return false;}
    host::log("fonts: baked in %.1fs from %s",host::seconds()-begin,baked.source.c_str());
    // host::make_directory is a single mkdir; create the shared parent first
    // or fontcache/<lang> would fail silently and bake again on every launch.
    if(host::make_directory(cacheRoot)&&host::make_directory(cache)){bool ok=true;for(u32 n=0;n<15;++n)if(!baked.files[n].empty())ok=ok&&host::write_file(cache+"/"+file_name(n),baked.files[n]);
        if(ok)host::write_file(cache+"/stamp.txt",reinterpret_cast<const u8*>(stamp.data()),stamp.size());}
    return raster.glyphs.ready();
}
bool FontDevice::preload(i32 style){return initialize()&&load(TextRaster::font_index(style,fallback));}
bool FontDevice::text(AnmVm& vm,const DialogueText& request){
    // The Chinese patch ships a Japanese->Chinese dictionary for names that
    // live in the untouched ECL files. Translate before layout so right-aligned
    // spell banners are positioned from the Chinese byte length. Already-GBK
    // dialogue/music text is not a dictionary key and passes through unchanged.
    DialogueText localized=request;
    if(host::uses_gbk()){
        if(const auto* value=chinese_translation(localized.bytes))localized.bytes=*value;
    }else if(host::current_language()==host::GameLanguage::English){
        // Keep braces around the nested if: without them the else below binds
        // to chinese_translation()'s if and the entire English branch is dead.
        if(const auto* value=english_translation(localized.bytes))localized.bytes=*value;
    }
    TextLayout layout;if(!TextLayout::dialogue(vm,localized,fallback,layout)){error="Missing text animation or style";return false;}if(!preload(localized.font))return false;const u32 handle=graphics.texture(*layout.resource,layout.texture);auto* image=graphics.pixels(handle);if(!image){error="Text texture was not prepared";return false;}
    if(!raster.write(*image,layout.region,localized.bytes,layout.style)){error="Original text raster bounds or format";return false;}graphics.changed(handle,{u32(layout.region.left),u32(layout.region.top),u32(layout.region.right),u32(layout.region.bottom)});vm.visual.flags|=1;++writes;return true;
}
}
