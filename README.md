# TH15

> **東方紺珠伝 ～ Legacy of Lunatic Kingdom Android 原生移植**
>
> 本项目为非官方、非盈利的技术研究项目，与上海爱丽丝幻乐团及 ZUN 无任何关联。
>
> 《東方紺珠伝 ～ Legacy of Lunatic Kingdom.》的著作权归上海爱丽丝幻乐团及 ZUN 所有。本项目不声称对原作游戏数据拥有任何权利，使用者必须合法持有原作游戏，并仅可在个人、非商业环境中使用本项目；不得利用本项目在互联网上上传、托管、共享或以任何形式分发原版游戏数据。

> **Touhou 15 (Legacy of Lunatic Kingdom) Android Native Port**
>
> This is an unofficial, non-profit technical research project. It is not affiliated with Team Shanghai Alice or ZUN in any way.
>
> Touhou 15 ~ Legacy of Lunatic Kingdom is © Team Shanghai Alice / ZUN. This project claims no rights over the original game data. Users must legally own the original game and may use this project only for personal, non-commercial purposes. Do not upload, host, share, or distribute the original game data in any form.

> **東方紺珠伝 ～ Legacy of Lunatic Kingdom Android ネイティブ移植**
>
> 本プロジェクトは非公式・非営利の技術研究プロジェクトであり、上海アリス幻樂団および ZUN とは一切関係ありません。
>
> 『東方紺珠伝 ～ Legacy of Lunatic Kingdom.』の著作権は上海アリス幻樂団および ZUN に帰属します。本プロジェクトは原作ゲームデータに関するいかなる権利も主張しません。利用者は原作ゲームを合法的に所持している必要があり、本プロジェクトは個人的・非商業的な環境でのみ使用できます。原作ゲームデータをインターネット上にアップロード、ホスト、共有、またはいかなる形式でも配布してはなりません。

---

## 免责 / Disclaimer / 免責

本项目按“现状”提供，不提供任何明示或暗示的担保。
This project is provided "as is", without warranty of any kind, express or implied.
本プロジェクトは「現状のまま」提供され、明示・暗示を問わずいかなる保証も行いません。

若权利人认为本项目侵犯其权益，请联系 3658949146@qq.com，我将立即配合处理。
If any rights holder believes this project infringes their rights, please contact 3658949146@qq.com and I will cooperate immediately.
権利者が本プロジェクトによって権利を侵害されたと考える場合は、3658949146@qq.com までご連絡ください。直ちに対応いたします。

---

## 项目说明

《東方紺珠伝 ～ Legacy of Lunatic Kingdom.》是东方 Project 第 15 作（TH15，原版 1.00b）。
本项目把它移植到 Android：不是模拟器，不是 Winlator 封装，也不包含原版 Windows 可执行文件。

- 游戏核心：[Ritosa2333/th15](https://github.com/Ritosa2333/th15) 的 C++ 重写
- 平台基线：[saekaze/th15-switch](https://github.com/saekaze/th15-switch)（Switch 原生移植）
- Android 层：SDL2、OpenGL ES 3、Android 音频输出、Java 启动器、Gradle/NDK 打包
- 当前版本：`1.2.0`（`versionCode 10200`）。最终full `78259ad1…` 已于2026-12-27 16:48:32覆盖安装OnePlus；**GitHub Release v1.2.0 已正式发布并设为Latest**：<https://github.com/MinadukiTouka/Th15/releases/tag/v1.2.0>。新增≡菜单键移植菜单、实体硬件按键一对一映射、默认关闭的屏幕触屏按键布局编辑、两方案隔离开关及Z显示时禁手势自动射击。包名 `com.zun.th15`。
- 官网 / 发布站：<https://minadukitouka.github.io/touka-touhou-droid/>
- 发布包：[GitHub Releases](https://github.com/MinadukiTouka/Th15/releases)

## 当前状态

- [x] Android 原生入口与渲染：SDL2 窗口、OpenGL ES 3、前后台切换、存档
- [x] 游戏流程、标题画面/模式选择、战斗与全关卡通关已通过测试
- [x] BGM 与音效已通过测试
- [x] 长时间运行与稳定性已通过测试
- [x] 触屏操作沿用 TH10 方案：移动/射击、Focus、惯用手黑边 Bomb、Esc/Back
- [x] 启动器：原版图标、数据状态、语言选择、惯用手、作弊移动、美化包开关
- [x] 日文原版与简体中文；内置简体中文差异包，按语言缓存烘焙字体
- [x] 低端机渲染提交优化：TH10 式整帧顶点/实例上传与绘制命令队列
- [x] 经作者授权的第三方美化包加载
- [x] 修复灵梦 Bomb 生效期间保存检查点误用 live 动画句柄，导致最终关击破后退回启动页的问题
- [x] 修复系统文件选择器返回改名/无显示名文件时导入无法识别；官方 DLsite 1.00b 文件可导入
- [x] 修复美化开启时中文差异贴图覆盖授权美化归档，导致右侧面板与加载图未显示美化的问题
- [x] 修复 `thbgm.dat` 导入：期望 SHA-256 曾误写成 65 位，导致完全正确的原版文件也校验失败
- [x] 修复公开包导入 `th15.dat` 后仍显示缺失：内置字体待释放不再阻止已找到的数据启动，首次开始游戏时再释放字体
- [x] English 试验包：thcrap `lang_en` 的 36 个消息文件、60 个符卡名、17 曲标题/评论与 57 张兼容 PNG
- [x] 修复 English 无法启动：音乐评论曾缺少 `@bgm/` 条目标记、空行被换行折叠导致解析失败；已真机进入英文标题
- [x] 修复 English 主菜单按钮不可见：v1.0.6 曾整张排除 thcrap 的 `title_item00.png` 回退原版英文按钮；v1.0.9 改为合成图集，同时显示英文续关提示
- [x] 修复 English 下未解锁音乐警告仍是日文：使用 thcrap `stringdefs.js` 已有的五句英文提示（`th10 Music Room spoiler 1..5`）
- [x] 修复 English 符卡名不生效：`FontDevice` 的悬空 else 让英文映射从未执行，现已正确分派中文/英文
- [x] 修复完美无欠续关提示仍日文：合成 `title_item00` 图集，保留原版主菜单并采用英文续关/Yes/No/Save提示；适配英文 `pause_title`
- [x] 英文对话自动折行：原行已放下则保留；按真实32px字体16px/字节宽，超宽行折到≤74字节且每框≤2行；气泡宽度按实测，English锚点右移350px
- [x] v1.1.0 源码：启动器六种界面语言（中文/日本語/English/Русский/Español/Português，另有跟随系统共七个选项），参考 TH10；独立游戏内语言
- [x] v1.1.0 启动器六语言源码；曾加入的降帧省电显示/后台改动已撤回。v1.1.0公开包已构建并安装到荣耀JDY-AN00，中文启动器与游戏60fps初验通过
- [x] v1.1.0 运行时优化候选已编译进包：预分批三角形合并、只清扫黑边、舞台可见性矩阵代数提升；仍需同场景A/B量化收益
- [x] v1.1.0 最终公开包构建并安装到荣耀JDY-AN00：Gradle/NDK成功，版本码实际10100；真机日志中位60.3fps、无fatal；Launcher补竖屏锁
- [x] 荣耀公有目录 `/sdcard/我的文件/` 已放原版 `th15.dat`/`thbgm.dat`，SHA-256与本地一致
- [x] v1.1.1 修复高刷新率手机强制每vsync至少1 tick导致>60fps/加速：允许0 tick、保留有符号余量保持长期60Hz；公开包已构建，未推GitHub
- [x] v1.2.0 已本地构建公开包与full：≡菜单键单按打开移植菜单（物理Esc只发Esc，不再用长按）、实体键一对一重绑定（音量/键盘/手柄按键）、本地持久化；参见docs/23到docs/26
- [x] v1.2.0 已按TH10定稿同步并构建公开包与full：默认关闭、仅移植菜单可开启的屏幕触屏按键，六控件 Z/B/Shift/摇杆/Enter/跳过，默认显示前四个；摇杆八向/无文字，其余选中框提示色统一#FFF6D9
- [x] v1.2.0 已构建并装OnePlus：新增“同时启用两种操纵方案”按钮，默认关闭——启用屏幕触屏按键时隔离原TH15触屏手势；手动开启后才允许两套同时使用。固定Esc/≡菜单键不受隔离影响
- [x] v1.2.0 已本地构建公开包与full：每面结束析构旧面后释放可重建资源缓存/死亡动画池/渲染scratch/旧BGM解码缓存并归还堆页；尚未真机验证、未测内存数值
- [ ] 英文排版/富文本/ruby 完整适配：当前试验版仅纯文字与兼容图片，见 `localization/en/README.md`

本项目已经通过测试，但任何软件都无法保证没有缺陷；实际使用中仍可能存在尚未探出的 bug，
欢迎通过仓库 Issues 反馈复现步骤、设备型号和 `th15-android.log`。

## 功能与操作

### 触屏

- **移动 / 射击**：单指按住并拖动；松手后有 180 ms 射击宽限
- **低速 / 瞄准**：第二根手指按住
- **Bomb**：点击惯用手一侧的黑边，不使用双击 Bomb
- **惯用手**：在启动器切换。右手模式下 Esc 在左上、Bomb 黑边在右侧；左手模式相反
- **Esc / 返回**：圆形 `Esc` 与系统返回键仍映射为 Esc；细 `≡` 是专用菜单键（单按开移植菜单），不再当 Esc
- **移植菜单（v1.2.0 已构建）**：单按右上角的 `≡` 菜单键打开移植菜单（物理 Android MENU 键也可开合）；圆形 `Esc` 无论长短都只发 Esc，长按不再承担菜单或0.6s计时。菜单采用 TH08 `portmenu.rs`/egui 0.37 `Visuals::dark()` 的紧凑灰黑弹窗样式，可暂停游戏并进入实体硬件按键映射、屏幕触屏按键设置
- **自定义实体按键（v1.2.0 源码）**：菜单→实体按键映射→选动作→按物理键捕获；支持音量键、外接键盘、手柄按键，一对一保存于本机；Esc/返回/Home/电源等保留键除外
- **可自定义屏幕触屏按键（v1.2.0 已按TH10同步）**：默认关闭，仅菜单→屏幕触屏按键…可手动开启；六控件标签即键名 `Z/B/Shift/摇杆/Enter/跳过`，默认显示Z、B、Shift、摇杆。摇杆不画文字、30%死区、拖动产生八向位；编辑选中框所有控件统一为启动器标题色`#FFF6D9`。可拖动/调大小透明度/显隐/恢复默认，保存在本机
- **同时启用两种操纵方案（v1.2.0 已构建，默认关闭）**：触屏设置页按钮带关闭/开启状态。总开关开且该项关时，原TH15触屏手势（任意处拖动射击/第二指Focus/黑边Bomb）被隔离，只剩屏幕按钮与固定Esc/菜单键；按钮开启后才恢复两套共存。键盘、硬件映射和屏幕按钮的输入不受影响
- **Z 显示时禁手势自动射击（v1.2.0 最新源码/已构建）**：仅当触屏按键总开关开、同时启用两方案、Z键当前显示三者同时成立时，SDL表面的手指仍可拖动移动/第二指Focus，但不再自动射击；屏幕Z键仍是显式射击源。Z隐藏/共存关闭/总开关关闭时恢复原行为
- **作弊移动**：启动器开关，默认关闭；开启后自机移动不受每帧速度上限约束
- **帧率**：游戏逻辑固定 60 Hz，启动后请求面板的 60 Hz 显示模式

### 启动器与语言

- 启动界面显示数据目录、`th15.dat` / `thbgm.dat` 状态
- **导入游戏数据**按钮：通过 Android 系统文件选择器选择自己的 `th15.dat`、`thbgm.dat`
  （支持一次多选，也允许分开导入）；逐字节校验大小与 SHA-256 后原子写入应用私有目录，
  无效文件不会覆盖已有有效数据。文件被下载器/文件管理器改名、缺少显示名或带“(1)”后缀时，
  会按精确字节数与完成后的 SHA-256 识别，不依赖文件名；官方 DLsite 1.00b 原档可正常导入
- 启动器界面语言沿用 TH10：最上方常驻 **「🌐 Language」**，可选跟随系统 / 中文 / 日本語 / English / Русский / Español / Português；跟随系统不支持的 locale 回退 English，选择后立即重建界面并记住偏好
- 「游戏内语言」是独立按钮对话框，仅列当前 APK 真正可用的 日本語 / English / 简体中文；界面语言不会改游戏数据或字体
- English 是 `thcrap lang_en` 转换的**试验版**；没有提供的语言不显示、不伪造语言包
- 界面最下方是官网链接：<https://minadukitouka.github.io/touka-touhou-droid/>
- 启动器界面语言属于游戏外 UI；游戏内语言只影响游戏数据与字体。v1.1.0 已在荣耀真机显示中文启动器，其余语言切换与跟随系统待逐项验证

### 简体中文

- 日文模式使用原版 CP932 与 `msgothic.ttc`；简体中文从 Android 系统
  `NotoSansCJK-Regular.ttc` 的 SC face 烘焙实际使用的 1,604 个字形
- 中文内容来自用户提供的简体中文差异包，只覆盖有差异的 MSG、PNG、TXT；
  读取时差异文件优先，缺项回退日文基底
- 字体缓存放在应用私有目录并按语言隔离；已修复父目录未创建导致每次重烘的问题
- 已修复官方汉化音乐评论中一条 66 字节 GBK 行触发旧行长上限、导致加载完成后退出的问题
- 7 张阶段标题图因原版 ANM 图集布局与汉化 PNG 不一致而保留日文；
  其他差异纹理会检查尺寸/像素格式后应用
- 汉化文本与译文权利归原作者（喵玉汉化组 / THB学园），本项目只做数据格式与渲染适配

### English 试验版

- 数据源为 Touhou Patch Center 的 thcrap `lang_en`，不移植 thcrap 的 Windows DLL/注入层；
  用 `tools/build_en_i18n_pack.py` 转成现有差异包，仍从「游戏内语言」对话框选择
- 36 个故事/结局 MSG 共替换 1355 个对话组；60 个符卡名、17 曲音乐标题与评论为英文
- 70 张源 PNG 中：11 张尺寸/图集不兼容、2 张 `v1.00a` 旧名不用于 1.00b，实际内置 57 张
- 16 行 ruby 注音省略（保留正文行）；319 行的 thcrap 富文本标记只保留可见文字，
  丢失颜色、斜体、粗体、居中/制表位等样式；少量非 CP932 标点改成 ASCII
- 因 `title_logo`、7 张阶段 logo、2 张头像及 `ascii/loading.png` 共11张不能覆盖，那些图仍保留原版/日文
- `title_item00.png` 使用合成版：保留原版的主菜单按钮与 Slow/Pause，右侧 Shot/Bomb 和
  “Resume from last save? / Yes / No / Save data available” 用 thcrap 英文；`pause_title.png`
  英文192×256居中放进原256×256透明画布，因此暂停/游戏结束标题也为英文
- 英文译文来自 Touhou Patch Center 贡献者，按 **CC BY-SA 4.0** 许可，
  署名、修改说明和许可全文见 `localization/en/README.md`；源码许可不覆盖译文和原版素材
- 当前为试验包，尚未做英文模式真机验证；宽度、换行与菜单可能溢出

### 第三方美化包

- 作者：**封獣ぬえちゃん**（bilibili）；说明原文见
  [`beautification/AUTHOR-README.txt`](beautification/AUTHOR-README.txt)
- 作者提供的最终版是完整的 `th15.dat` 归档；与日文原版逐项比较，205 项中 24 项不同
  （front / sig / title、自机与各关敌机美术、少量 msg），其余 181 项相同
- 启动器开关：「启用第三方美化包 *bilibili@封獣ぬえちゃん*」，默认关闭
  - **OFF**：读取 `<data>/th15.dat`
  - **ON**：首次把内置归档释放到 `<data>/beautification/th15.dat`，校验 SHA-256 后使用
  - 不改存档、回放格式；可与简体中文同时使用
- **授权**：用户确认在构建前已向原作者取得授权，只要保留作者署名及转载说明即可随公开包
  （含公开 Release）分发，类似 MIT 的署名条件。作者说明原文随包附带。
- 原始归档副本在本地 `beautification/assets/th15.dat`，作者说明为
  `beautification/AUTHOR-README.txt`；原始 ZIP 与预览图仅为节省仓库体积而不入库，
  不是授权限制。从本工作区按正常流程构建公开包时会自动内置美化归档。
- `v1.0.0` 公开包已经内置该授权归档，开关可正常切换，作者署名及转载说明保留。
  此前 `v0.2.4` 的公开 APK 未含该归档，是项目当时误按未授权处理造成的历史版本差异。
- 美化 ON 时保留作者替换的加载图 `loading/sig1280.png` 与右侧面板 `front/front00.png`；
  简体中文差异包中对应的两张 PNG 是从原版美术重制的翻译版，不再覆盖美化层的这两个画面。
  其余中文 UI / 标题文字贴图仍按中文显示

### 渲染性能

- 原渲染器每个批次立即 `glBufferSubData`；在低端 Mali GPU 上提交开销过高
- 0.2.2 起参照 TH10 1.1.0，将绘制命令与顶点/实例数据排入帧内 arena，
  帧末一次上传并按顺序回放；保留 TH15 的 `renderScale`、纹理脏区、实例化和混合状态
- 动态纹理更新前会安全回放已排队命令，保证绘制顺序与内容
- 荣耀 JDY-AN00（Mali-G57）标题演示 146 个每秒样本：中位 **60.3 fps**，
  143/146 个样本 ≥59 fps，step 中位约 1.57 ms/帧；3 个低样本期间有 adb 启动/截屏操作
- 日志位于应用私有目录 `th15-android.log`。正式版只保留启动/资源/错误/存档等支持诊断，
  已移除测试用每秒 `perf:` 统计、Renderer/音频统计计数和 A/B 开关；游戏内原有FPS角标保留

## 构建 / Building

### 环境

- Windows，JDK 17，Android SDK 36，NDK r27b，Gradle 9.8.2
- [SDL2](https://github.com/libsdl-org/SDL) 2.32.10、[FreeType](https://freetype.org/) 2.15.0
  工作区副本位于 `third_party/`（不入库）
- 目标设备：Android arm64-v8a，需要 OpenGL ES 3.0；`minSdk 21`，`targetSdk 36`
- 当前真机验证：Android 14（HONOR JDY-AN00）与 Android 16（OnePlus Ace 3 PJE110）；
  其他系统版本及设备仍可反馈实际兼容结果

作者工具链位于 `C:\th08-toolchain`，环境脚本为 [`tools/env.ps1`](tools/env.ps1)；
其他机器需按 [构建与工程结构](docs/03-工程结构与构建.md) 调整工具路径。

### 字体与本地数据

`msgothic.ttc` **已经内置在公开包和 full 包中，玩家不需要另外准备或放置字体**。
源码仓库不跟踪该字体文件；仅从源码重建 APK 时，构建机需要在
`game-data/th15/msgothic.ttc` 准备一次本地字体副本作为构建输入，Gradle 会强制把它打进 APK，
缺少输入才会拒绝构建。

原版 `th15.dat`、`thbgm.dat` 不入库；公开包也不内置这两个原版基底文件，需要合法自备。

```powershell
Set-ExecutionPolicy -Scope Process Bypass -Force
. .\tools\env.ps1

# 已构建 v1.1.1 公开包；输出 dist\th15-1.1.1-android-apk.apk
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -VersionName 1.1.1
```

公开包内置字体和项目已跟踪的汉化差异资源，不内置原版 `th15.dat` / `thbgm.dat`。
第三方美化归档已获公开分发授权，在本地素材存在时会自动一并内置；`v1.1.0` 公开包已包含。

仅作者自用的完整数据测试包使用 `-BundleData`，文件名带 `-full` 后缀：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -BundleData -VersionName 1.1.0
# dist\th15-1.1.0-android-apk-full.apk
```

`-full` 包内含原版基底、BGM 与字体，**仅限个人自用，不得上传或公开分发**。
脚本使用临时 `subst` ASCII 盘符绕过 Windows GNU make 的中文路径问题，并在 `finally` 清除；
构建后调用 apksigner 与 16 KB 对齐校验，在 `dist/` 写 `.sha256` 和产物。

## 目录

| 路径 | 内容 |
| --- | --- |
| `th15-port/` | 上游游戏核心、`game/`、`portable/`、`src/` 与 Android 宿主 |
| `th15-port/android/` | Gradle/NDK 工程、Java 启动器与 GameActivity、原版图标 |
| `th15-port/android-host/` | SDL_main、触摸、JNI、性能诊断、资源本地化入口 |
| `th15-port/portable/sdl/Renderer.cpp` | GLES3 渲染器：整帧 arena + 绘制命令队列 |
| `localization/` | 简体中文差异包与生成的 GBK/字形表 |
| `artwork/` | 从原版 `th15.exe` 提取的图标及工具 |
| `beautification/` | 美化包接入说明与作者署名文本；归档本体不入库 |
| `tools/`、`scripts/` | 环境、图标提取、汉化构建/编码核对、APK 构建 |
| `docs/` | 环境、技术路线、结构、验证记录、性能与语言/美化专题、截图 |
| `game-data/`、`secrets/`、`dist/` | 自备游戏数据、签名密钥、本地产物（均不入库） |

## 已验证设备与问题追踪

- **HONOR JDY-AN00**（Android 14 / SDK 34，Mali-G57）：
  原版日文与简体中文均可进入标题；中文首次字体烘焙约 0.3–1.3 秒，二次启动命中缓存；
  标题演示性能日志中位 **60.3 fps**（146 个每秒样本）
- **OnePlus Ace 3 PJE110**（Android 16 / SDK 36）：
  作者自用 full 测试安装；简体中文 + 美化 ON 与 OFF 回退原版均能进入标题演示，
  日志分别出现 `init: archive ... (beautified)` 与 `(original)`
- 逐步记录与原始日志见 [验证记录](docs/05-验证记录.md)；
  性能见 [低端机性能优化](docs/08-低端机性能优化.md)；
  中文见 [中文启动与语言栏](docs/09-中文启动闪退与语言栏.md)；
  美化包见 [美化包接入](docs/10-美化包接入与启动页署名.md)

## 已知限制 / Known limitations

- 已通过测试，但仍可能存在尚未探出的 bug；欢迎带日志反馈
- 简体中文有 7 张阶段标题图回退日文；其余汉化文字和纹理已经做编码、尺寸和格式验证
- English 数据未提供，暂不支持；不伪造语言包
- 仅提供 arm64-v8a；不包含 x86_64 或 armeabi-v7a 构建

## 许可证 / License

本仓库新增的 Android 平台与移植代码以 [MIT License](LICENSE) 发布。
上游游戏重写及平台层的许可证与第三方声明见 `th15-port/upstream/`。

`th15-port/portable/sdl/third_party/` 中的 miniaudio、stb 等组件保留各自上游许可证。
原版游戏基底 `th15.dat`、`thbgm.dat` 不属于 MIT 许可范围，也不得公开分发。
随包使用的 `msgothic.ttc`、原版图标与简体中文汉化资源，其著作权归上海爱丽丝幻乐团 / ZUN
及各自原作者所有，本项目不主张对其拥有权利；第三方美化素材已获作者允许随公开包分发，
须保留作者署名和转载说明。

## 致谢 / Credits

- [Ritosa2333/th15](https://github.com/Ritosa2333/th15)：C++ 重写游戏核心（MIT）
- [saekaze/th15-switch](https://github.com/saekaze/th15-switch)：Switch 平台基线
- [SDL](https://github.com/libsdl-org/SDL)、[FreeType](https://freetype.org/)、miniaudio、stb：
  图形/窗口、字体烘焙、音频与图像解码
- 相邻 TH10 / TH095 移植：触控方案、延迟上传渲染优化、启动器样式与打包流程参考
- 简体中文差异包：喵玉汉化组 / THB学园汉化资源
- 第三方美化包：**封獣ぬえちゃん**（bilibili）；素材作者与转载要求见
  [`beautification/AUTHOR-README.txt`](beautification/AUTHOR-README.txt)
- 所有参与测试、反馈与提供素材的人
