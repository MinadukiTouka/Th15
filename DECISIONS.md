# TH15 Android 技术决策

| ID | 决策 | 状态 | 理由 / 证据 |
| --- | --- | --- | --- |
| D-001 | 做源码级原生移植，不做 Windows 模拟 | 已确定（用户方向） | 用户选 TH15 安卓原生移植；相邻项目同为原生 |
| D-002 | 以 `saekaze/th15-switch` 为基线、其上游 `Ritosa2333/th15` 为游戏逻辑来源 | 已调研并导入 | 完整 SDL2/GLES3 宿主、C++ AArch64；PIN `8865550…` / `fe113b6…` |
| D-003 | Android 侧用 C++17 + SDL2 + GLES3 + ndk-build + Gradle/Java | 已实施骨架 | 与 TH10 已跑通路线一致；不引入本作不需要的 Rust/wgpu 依赖 |
| D-004 | C 盘工具只读复用，所有依赖/缓存/产物留在工作区 | 已实施 | 用户硬约束；`tools/env.ps1` 把可写目录定向到工作区 |
| D-005 | 中文路径用临时 `subst` 盘符绕过 GNU make 限制，构建后清除 | 已实施 | 不在 C 盘落 junction/文件；构建脚本验证别名指向工作区 |
| D-006 | 包名 `com.zun.th15`，minSdk 21 / target 36，默认仅 arm64-v8a | 初版约定，待真机后定稿 | 延续 TH10/TH01 约定；首版聚焦主力设备 |
| D-007 | 公开构建不含原版 TH15 数据/音乐 | 已实施，字体要求由 D-015 更新 | 公开包不含 `.dat`/音乐；用户明确要求所有包都内置字体、推到手机的包一律 full |
| D-008 | 美化包开关默认关闭、无真实包时禁用并说明 | 已实施 | 包还没提供；不能伪造可用的视觉效果 |
| D-009 | 不改相邻工程、不借用相邻发布密钥 | 已实施 | 工作区外只读；本项目生成独立调试 keystore |
| D-010 | 核心数值/回放合同保持基线的 `-ffp-contract=off` 等编译约定 | 已实施 | AArch64 浮点顺序影响回放/RNG；不要随手打开 FMA contraction |
| D-011 | 启动图标用 zip 内原版 `th15.exe` 的程序图标资源 | 已实施 | 唯一资源帧32×32；五档 mipmap 为 Lanczos 放大；移除自绘占位徽章与 Switch 商业封面 |
| D-012 | i18n 用日文基底 + 内置语言差异包 | 已实施（中日） | `th15_zh.zip` 104 文件来自用户 zip 的汉化 SDB；启动器校验/原子释放，原生 overlay + 中文 GBK/SC 字体；UI 只列可用语言 |
| D-013 | 不伪造英文包或第 7 张阶段标题贴图 | 已实施 | zip 实际没有英文游戏数据；用户确认英文日后版本补齐、当前只做中日；7 张阶段logo先回退 |
| D-014 | 当前暂停真机/adb 测试 | 已确认（用户） | 用户说明 adb 正用于测试其他事项，先不要用；本阶段以工作区内构建和静态核对为准 |
| D-015 | 给用户手机的包一律 full（数据+音乐+字体）；所有构建都内置字体 | 已确认（用户，长期规则） | 2026-12-19 用户明确“以后推我手机上的都得是含数据的 full 包，不管什么包都要内置字体”。Gradle 对所有包强制要求 `msgothic.ttc`；`-BundleData` 强制要求 `th15.dat`+`thbgm.dat`+`msgothic.ttc`。此前 D-014 的 adb 暂缓随后续授权安装而解除 |
| D-016 | TH15 渲染提交移植 TH10 的整帧 arena + 命令队列 | 已实施并真机采集 | TH10 1.1.0 在同一荣耀低端机定位为 glBuffer 提交开销；TH15 原 `issue` 每批立即 upload。保留 TH15 的 renderScale/纹理脏区，在 changed/clear/copy/resample/read/release/present/commit/prepare 前 drain；实测 146 样本中位60.3 fps、sub_uploads=0 |
| D-017 | 启动页不显示 msgothic 状态 | 已实施 | 字体已强制随所有包内置，用户明确提示无用；详情仅显示数据目录与 BGM，截图/DEX确认无提示 |
| D-018 | 中文音乐评论行长上限由66放宽到256 | 已修复并真机验证 | 官方汉化有一行GBK恰好66字节，旧解析器 `>=66` 拒收导致加载末尾退出；基底最长64所以上游未触发。动态字符串无65字节必要 |
| D-019 | 语言栏采用 TH095 的 🌐语言+Spinner；选项只用本地语言名 | 已实施 | 用户点名参照 TH095、不要无用括号；移除 AlertDialog 与 `（原版基底）`等后缀，只列实际可用语言 |
| D-020 | 字体缓存先建共享父目录 | 已实施 | 旧单层 mkdir 因 `fontcache` 根不存在静默失败，每次重烘焙；修复后二次启动命中 `cached bake` |
| D-021 | 第三方美化采用真实作者归档，不伪造不改图 | 已实施并真机 | 用户交付封獣ぬえちゃん的最终版ZIP；其th15.dat与原版205项中仅24项不同。逐字节副本在本地被忽略的beautification/assets，Gradle打包+作者说明；缺素材开关自动不可用 |
| D-022 | 美化开关是启动时归档选择，不是假UI | 已实施并真机 | OFF读<data>/th15.dat，ON读<data>/beautification/th15.dat；Java SHA-256流式释放/原子标记，native日志original/beautified；中文和美化可叠加，切换后不热换已加载任务 |
| D-023 | 启动页只留署名与官网，不放美化占位说明 | 已实施 | Switch rich text 追加斜体bilibili@封獣ぬえちゃん；整段packStatus删除；底部官网可点击并下划线；作者转载说明随APK附带 |
| D-024 | 美化素材允许随公开包 / 公开 Release 分发 | 已确认（用户） | 用户在构建前已向原作者取得授权，要求保留作者署名及转载说明（类似 MIT 署名）；不再以许可未确认阻止公开分发。v0.2.4 APK未含为项目先前误判，v1.0.0公开包将内置美化素材 |
| D-025 | v1.0.0 启动器提供系统文件选择器导入按钮，不再给玩家 adb 放置教程 | 用户确认待办，暂未实现/未构建 | 用户要求先记着，等明确允许后再构建 v1.0.0 正式版；需一个导入入口处理自备原版数据，公开 README不写 adb安装步骤 |
| D-026 | 测试结论按用户确认：BGM/音效、全关卡、长时间稳定性已通过测试 | 已确认（用户） | 只需声明可能还有尚未探出的 bug；不将已测试功能继续列为待验证。术语只用公开包与自用 -full 包，不使用其他错误称呼 |
| D-027 | 修复灵梦 Bomb 检查点崩溃 | 已修复并编译 | `BombCheckpoint::capture` 已把 `aura` 克隆为 `aura_handle`；`BombCheckpointFile.cpp` Reimu 分支却调用 `tree(aura)`（live registry 句柄），最终关章节检查点会报 `Checkpoint animation tree is unavailable`，随后 fatal 退回启动页面。改为 `tree(aura_handle)`，继承自上游的 bug |
| D-028 | v1.0.0 启动器新增「导入游戏数据」按钮 | 已实施并编译/真机打开选择器 | 一个按钮通过 ACTION_OPEN_DOCUMENT 多选/分开导入 th15.dat、thbgm.dat；流式 SHA-256+大小校验，写 .import 后替换，错误不清掉旧有效文件。不再公开 adb 安装教程 |
| D-029 | v1.0.0 公开包包含授权美化素材 | 已构建并静态核对 | 用户取得公开分发授权，保留封獣ぬえちゃん署名及转载原文；公开 APK 实际含 assets/beautification/th15.dat 80,977,315B + AUTHOR-README.txt，不含原版 th15.dat/thbgm.dat |
| D-030 | v1.0.0 / versionCode 10000 | 已构建 | 公开包 th15-1.0.0-android-apk.apk 110,667,690B；自用 full 678,563,462B；旧 v0.2.4 Release保留历史 |
| D-031 | 导入兼容性修复：不依赖显示文件名 | v1.0.1 已实现并编译 | DLsite官方 th15.dat 的 MD5 与仓库原档一致，原摘要白名单本来正确；旧 identify 只认显示名会丢弃改名/无显示名的文档。现同时按精确 SIZE 识别，最终仍完整 SHA-256+字节数校验，失败提示给实际值 |
| D-032 | 美化与中文贴图优先级 | v1.0.1 已实现并编译 | 118+1 个作者美术替换中，中文差异包只撞两张：loading/sig1280.png 与 front/front00.png。美化ON时跳过这两张中文PNG覆盖，恢复加载图/右侧面板；其他中文UI照常 |
| D-033 | v1.0.1 / versionCode 10001 | 已构建 | 公开包110,668,043B SHA dd5892...；full 678,563,820B SHA ff7e...；设备当时离线，未真机安装验证，不冒充已复测 |
| D-034 | English 试验差异包，不改语言下拉样式 | 本地 v1.0.2 已构建未发布 | 用 thcrap lang_en 构造 th15_en.zip：36 MSG/1355组、60符卡名、17曲评论、56兼容PNG；16 ruby行省略、319行仅留可见文字、12不兼容/2旧版名图排除。CC-BY-SA4.0与原作者署名、NOTICE、许可全文 |
| D-035 | v1.0.2/10002 不直接移植 thcrap | 本地构建，未 Release | 不引入Windows注入/JS/D3D；英文仅试验，无在线设备未真机验证或截图，不自动公开推送 |
| D-036 | 修正 thbgm.dat SHA-256 常量 | v1.0.3已构建/实测 | 原常量65位（多了b）导致正确原版永远失败；改为从本地文件计算的64位正确摘要。Issue #2实际摘要本来正确 |
| D-037 | 公开包找到 th15.dat 即启用开始 | v1.0.3已构建/实测 | 不再要求 pending.isEmpty；待释放msgothic.ttc不阻止识别，点开始仍由 extractThenPlay 正常释放字体。按用户明确指示把公开包装到OnePlus手测，不适用旧的只装full限制 |
| D-038 | v1.0.3/10003仅本地测试 | 未推送/未Release/未评论 | 用户要求问题解决前不要发；已在手机手动导入两文件并正常进入游戏，等确认后再发布 |
| D-039 | English musiccmt.txt 必须保留条目标记与非空占位 | v1.0.4-v1.0.6已实测 | 去掉@导致空目录；空行被读取器折叠导致固定8行错位。保留@bgm行、空行U+3000，生成器内置回读模拟 |
| D-040 | 额外排除 title_item00.png（第13张，非同12） | v1.0.6已真机验证 | thcrap英文PNG靠运行时文字替换，按钮区透明；覆盖导致可点但不可见。回退原版图；其本身含英文菜单。beauty ON/OFF菜单均可见 |
| D-041 | v1.0.6/10006为本地手机测试版 | 只安装公开包到OnePlus，未发布 | 用户明确授权此次public上手机；English+美化ON恢复，尚未推远端/Release/Issue |
| D-042 | English未解锁音乐警告采用thcrap已有英文 | v1.0.7/10007已真机验证 | 原生TitleMusicRoom硬编码8行警告；用stringdefs.js th10 Music Room spoiler1..5五句，去<c$>标记并按原版全角缩进。生成器读取校验并记录；Music Room No.4警告五句英文截图 |
| D-043 | 修复English符卡名不生效 | v1.0.9已构建 | FontDevice文本翻译的无花括号else绑定到chinese_translation内层if，English分支从未执行；明确花括号分派后启用60条映射，中文/日文不变 |
| D-044 | title_item00改为混合图集，pause_title居中适配 | v1.0.9真机续关画面已验证 | thcrap EN主菜单区透明，整张排除会漏续关提示；保留原版主菜单+仅覆盖右侧英文Shot/Bomb与Resume/Yes/No/Save区域。英文pause_title192x256居中贴入原256槽，不拉伸。最终57PNG入包 |
| D-045 | 英文对话自动折行与气泡限宽 | v1.0.9已构建 | 转换期按单词折到≤74列并断言每框≤2行；仅对opcode17，共1203行最大74。Dialogue.cpp English气泡state.width≤864（balloon+16），其他语言原样。待用户真机看长句 |
| D-046 | v1.0.9/10009为本地测试 | 只装公开包到OnePlus，未发布 | 续关/Yes/No真机英文截图；手机保持English+美化ON；未推远端/Release/Issue |
| D-047 | 修正v1.0.9英文折行错误 | v1.0.10/10010已构建上手机 | 真机截图证实两行被误并为67字符一行且溢出。实际font2 advance=16px/字节，不是9px；state.width按text.size*16，气泡锚点+350。wrap先保留≤74字节原行，仅超宽重排，仍≤2行 |
| D-048 | v1.1.0启动器界面六语言+跟随系统参考TH10 | 源码完成，按要求未构建 | UiText六套：zh/ja/en/ru/es/pt，另有独立“跟随系统”共七选项；首控件常驻🌐 Language；独立游戏内语言对话框不混用prefs；底层安装器错误详情可能仍中文 |
| D-049 | ~~v1.1.0可选省电显示~~ 已撤回 | 用户指出这不是优化 | 隔帧draw只降体验非优化；ApplicationState/AndroidMain/GameActivity/LaunchSettings/UiText省电项全部回滚 |
| D-050 | ~~v1.1.0后台事件阻塞等待~~ 已撤回 | 用户要求回滚 | 只影响后台耗电、不是原60fps运行时优化；AndroidMain恢复原轮询 |
| D-051 | v1.1.0版本号（后获批构建） | 2026-12-24 | 实际脚本计算1.1.0→10100，已把Gradle默认同步10100；修正早先11000估算；未推远端/Release/Issue |
| D-052 | 运行时性能不接受降帧充当优化 | 已定 | 回滚后从v1.0.10日志已知60fps/deferred队列生效/sub_uploads0；禁止用降帧/停后台冒充优化 |
| D-053 | draw_batch改走普通合并路径 | v1.1.0源码候选，未构建验证 | 原来是先flush再issue必然单独draw；改为复制进普通triangle batching，同state才合并，不改顺序/画面。待A/B gl_draws等 |
| D-054 | commit只清黑边不清将被覆盖的画面 | v1.1.0源码候选，未构建验证 | 高分辨率窗口每帧清全屏再blit覆盖中间；改为scissor只清pillarbox/letterbox。黑边仍每帧清，多缓冲安全；待测 |
| D-055 | 舞台可见性矩阵计算代数提升 | v1.1.0源码候选，未构建验证 | 每实例world仅平移且view/proj/screen同轮固定：预计算VPS，world*base只需替换平移行；3次4x4乘法变12乘加。FP结合顺序改变非逐位同，边界culling可能ULP差；保留旧签名，待测 |
| D-056 | 批准构建公开包并安装荣耀设备 | v1.1.0已构建/安装 | 用户说“可以，推公开包，把dat放到‘我的文件’里”；只推手机公开包+dat到公有目录，不GitHub发布。最终version10100 |
| D-057 | Launcher必须锁竖屏 | v1.1.0最终包真机验证 | force-stop回启动器继承GameActivity横屏；Manifest加screenOrientation=portrait，重装后截图竖屏；游戏仍sensorLandscape |
| D-058 | 荣耀实测不夸大优化收益 | 最终v1.1.0日志34样本 | 中位60.3fps、min49.5、无fatal；没有同场景旧版A/B，只证明候选能编译运行，继续保留待量测 |
| D-059 | v1.1.0发布剥离测试报告工具 | 最终包已构建/手机复验 | 按TH10 release做法移除每秒perf日志、Renderer Statistics/flush计数、Audio statistics、defer_draws A/B开关；保留启动/fatal诊断与原有FPS角标。最终hash a9f0... |
| D-061 | v1.1.1高刷屏必须允许0 tick | 公开包已构建，未推GitHub | 旧max(ticks,1)让未锁60Hz的120Hz面板每秒跑120tick。改有符号余量累加，0 tick不step/不swap；仿真各高刷60tick/s。未采用TH10非负累加器（144Hz仿真72tick/s） |
| D-062 | v1.2.0 硬件键映射+触屏按键+移植菜单（用户纠正后保留两者） | 双包已多次同版本重建；最终full已装OnePlus待用户自测/未推送 | 初次把“实体按键”误解成硬件键，后用户澄清指屏幕触屏键；再明确误做的也保留为新功能。TH08 touch.rs/touchedit.rs提供控件/布局/拖动/缩放/透明度/显隐/重置参考。TH15保留HardwareKeys一对一映射；新增TouchButtons+TouchButtonOverlay总开关默认关且仅移植菜单可开、十动作圆钮、独立mask；原生hardware_actions与overlay_actions分离OR入held。初版Esc长按方案后按实机反馈取消，见D065/D066 |
| D-063 | v1.2.0每面末尾回收机制 | 双包已构建，未真机/未测RSS | RunSession previous析构后调用平台release_stage_memory，release_run同样；清可重建resource_cache、死池节点/空容器、渲染scratch、停止旧BGM缓存；Android mallopt M_PURGE尽力归还。保留当前面/共享资产/存档/播放音轨，不宣称已消除已复现泄漏 |
| D-064 | 屏幕触屏按键默认关闭 | 已按TH10定稿重建；最终full13:55已装OnePlus真机自测 | `touch_buttons_enabled`默认false，无launcher入口；唯一写入点GameActivity触屏设置总开关。TH10定稿六控件Z/B/Shift/摇杆/Enter/跳过，默认前四可见；摇杆左下112dp/无文字/30%死区/八向；隐藏键淡轮廓可编辑；仅可见键接收触摸，透明区域还原SDL手势。菜单/捕获/编辑/失焦均清overlay_actions |
| D-065 | v1.2.0只由菜单键打开移植菜单 | 中间版真机单按触发正常；最终full已装OnePlus | 用户实测长按不稳定并指定只保留旁边的≡菜单键。最终≡单按openPortMenu；硬件KEYCODE_MENU开合/逐级返回并禁用其绑定；圆形/实体Esc都只发原生Esc。删除全部setOnLongClickListener、hardwareEsc计时与状态。 |
| D-066 | 移植菜单按TH08实际egui-dark复刻，不用自创粉色主题 | 最终双包已构建；full已装OnePlus，用户自测 | 重读TH08 portmenu.rs和vendor egui0.37：popup window gray27不透明/1pt gray60/6pt圆角，inner16，vertical_centered；heading18/Body13/Small9；普通灰140/weak84/strong白；按钮内容宽gray50/6pt/灰215，hover64/active40；粉FF78A0仅overlay.rs触屏圆钮。TH15用Android View按640x480 zoom换算px重绘全部菜单/捕获/编辑器，不使用egui库或AlertDialog。 |
| D-067 | v1.2.0触屏键与文案按TH10用户定稿同步 | 最终full13:55已装OnePlus；真机截图六控件可见 | 直接读C:\th10ws未提交定稿及截图。TH10六控件Z/B/Shift/摇杆/Enter/跳过，默认前四个可见，摇杆112dp左下无文字/30%死区/八向。TH15复制模型/Overlay适配包名、launcher prefs、UiText标签；旧十键数据自动回默认。硬件键十动作独立保留。主菜单仍TH15多一硬件映射入口。 |
| D-068 | TH15选中按钮提示边框全改标题色#FFF6D9 | 已真机截图验证：选中B描边RGB255,246,217 | 用户明确不是只针对Z：TH10改浅草绿，TH15就把原本粉色高亮标识统一改#FFF6D9（TH15 LauncherActivity标题色）。最终Overlay所有选中i均stroke.setColor(0xFFFFF6D9)，无Z条件，不搬草绿；未选中奶油白细边与按下粉色填充不变。截图docs/screenshots/v1.2.0-th10sync-touch-edit.png像素统计5140像素等于该色。 |
| D-069 | v1.2.0默认隔离原触屏手势与屏幕按键，设“同时启用两种操纵方案” | 最终双包已装OnePlus；默认关闭UI截图已见，切换手感待用户 | 新prefs `touch_buttons_both_schemes`默认false。总开关开且false→原生legacy_touch_enabled=false，touch_event直接忽略且gestures.enabled=false不输出原拖动/任意指射击/Focus/黑边Bomb；固定Esc脉冲因sample先处理escape仍在。手动true才两套共存；总开关关闭原手势正常。only菜单可改，键鼠/硬件映射不受影响。 |
| D-070 | v1.2.0两方案共存且Z键显示时，禁手势自动射击 | 双包已构建；最终full 78259ad1…已16:48:32装OnePlus供用户自测 | Java三条件enabled+bothSchemes+control(0).visible时下发gestureAutoFire=false，JNI nativeSetTouchAutoFireEnabled；Z显隐/重置/总开关/共存即时push。原生atomic只置gestures.controls的shoot=false，仍保留拖动motion、第二指Focus、gestures.enabled隔离、屏幕Z/键鼠/硬件注入。Z隐藏/共存关/总开关关恢复。六语言帮助已说明；javac/clang/宿主TouchController测试通过；真机切换手感由用户自测。 |
| D-071 | v1.2.0 GitHub Release只发公开包 | 已发布v1.2.0 Latest并核对资产；用户明确授权 | main与轻量tag v1.2.0→a606da6。draft上传后核对：公开APK123,426,839B digest44c8116e…；SHA256SUMS93B（LF单行，digestca49…）；再正式发布为Latest。个人full 78259ad1…不上传；官方源和build记录一并push。 |
