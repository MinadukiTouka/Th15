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
- 当前版本：`0.2.4`（`versionCode 204`），包名 `com.zun.th15`
- 官网 / 发布站：<https://minadukitouka.github.io/touka-touhou-droid/>
- 发布包：[GitHub Releases](https://github.com/MinadukiTouka/Th15/releases)

## 当前状态

- [x] Android 原生入口与渲染：SDL2 窗口、OpenGL ES 3、前后台切换、自动 checkpoint 存档
- [x] 游戏初始化、标题画面/模式选择与标题演示
- [x] Android 音频输出已接入；BGM/音效的完整流程和主观听感仍待回归
- [x] 触屏操作沿用 TH10 方案：移动/射击、Focus、惯用手黑边 Bomb、Esc/Back
- [x] 启动器：原版图标、数据状态、语言选择、惯用手、作弊移动、美化包开关
- [x] 日文原版与简体中文；内置简体中文差异包，按语言缓存烘焙字体
- [x] 低端机渲染提交优化：TH10 式整帧顶点/实例上传与绘制命令队列
- [x] 可选的第三方美化包加载（素材由使用者本地自备，见下文）
- [ ] 全关卡、全部符卡组合、长时间稳定性与所有输入的完整回归仍在继续
- [ ] English 暂缓：目前没有英文数据包，不在启动器显示不可用的语言选项

> 已验证范围是启动、加载、标题演示/模式选择、原版与中文数据读取、美化归档切换等；
> 不把上游“完整可玩”的自述当作 Android 全流程已经验收。

## 功能与操作

### 触屏

- **移动 / 射击**：单指按住并拖动；松手后有 180 ms 射击宽限
- **低速 / 瞄准**：第二根手指按住
- **Bomb**：点击惯用手一侧的黑边，不使用双击 Bomb
- **惯用手**：在启动器切换。右手模式下 Esc 在左上、Bomb 黑边在右侧；左手模式相反
- **Esc / 返回**：细 `≡` 与圆形 `Esc` 浮层、系统返回键都映射为 Esc
- **作弊移动**：启动器开关，默认关闭；开启后自机移动不受每帧速度上限约束
- **帧率**：游戏逻辑固定 60 Hz，启动后请求面板的 60 Hz 显示模式

### 启动器与语言

- 启动界面显示数据目录、`th15.dat` / `thbgm.dat` 状态
- 语言选择沿用 TH095 风格：「🌐 语言」下拉，当前只有 `日本語`、`简体中文`
- 繁体中文和 English 未提供，不显示不可用选项，不伪造语言包
- 界面最下方是官网链接：<https://minadukitouka.github.io/touka-touhou-droid/>
- 界面中文/日文属于游戏外启动器；选择「简体中文」只影响游戏内数据与字体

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

### 第三方美化包

- 作者：**封獣ぬえちゃん**（bilibili）；说明原文见
  [`beautification/AUTHOR-README.txt`](beautification/AUTHOR-README.txt)
- 作者提供的最终版是完整的 `th15.dat` 归档；与日文原版逐项比较，205 项中 24 项不同
  （front / sig / title、自机与各关敌机美术、少量 msg），其余 181 项相同
- 启动器开关：「启用第三方美化包 *bilibili@封獣ぬえちゃん*」，默认关闭
  - **OFF**：读取 `<data>/th15.dat`
  - **ON**：首次把内置归档释放到 `<data>/beautification/th15.dat`，校验 SHA-256 后使用
  - 不改存档、回放格式；可与简体中文同时使用
- **仓库和公开 Release 不包含作者的美化原始素材**。如需在本地构建中启用，须自备并放置：
  - `beautification/assets/th15.dat`：作者的 `th15.dat`
  - `beautification/AUTHOR-README.txt`：作者的转载说明
  - 原始 ZIP 与预览图不入库；公开 Release 的美化开关因此保持禁用

### 渲染性能

- 原渲染器每个批次立即 `glBufferSubData`；在低端 Mali GPU 上提交开销过高
- 0.2.2 起参照 TH10 1.1.0，将绘制命令与顶点/实例数据排入帧内 arena，
  帧末一次上传并按顺序回放；保留 TH15 的 `renderScale`、纹理脏区、实例化和混合状态
- 动态纹理更新前会安全回放已排队命令，保证绘制顺序与内容
- 荣耀 JDY-AN00（Mali-G57）标题演示 146 个每秒样本：中位 **60.3 fps**，
  143/146 个样本 ≥59 fps，step 中位约 1.57 ms/帧；3 个低样本期间有 adb 启动/截屏操作
- 日志位于应用私有目录 `th15-android.log`，每秒一行 `perf:`，记录 fps、GL 提交与耗时

## 构建 / Building

### 环境

- Windows，JDK 17，Android SDK 36，NDK r27b，Gradle 9.8.2
- [SDL2](https://github.com/libsdl-org/SDL) 2.32.10、[FreeType](https://freetype.org/) 2.15.0
  工作区副本位于 `third_party/`（不入库）
- 目标设备：Android arm64-v8a，需要 OpenGL ES 3.0；`minSdk 21`，`targetSdk 36`
- 当前真机验证：Android 14（HONOR JDY-AN00）与 Android 16（OnePlus Ace 3 PJE110）；
  未把 Android 5 兼容性宣称为已验证

作者工具链位于 `C:\th08-toolchain`，环境脚本为 [`tools/env.ps1`](tools/env.ps1)；
其他机器需按 [构建与工程结构](docs/03-工程结构与构建.md) 调整工具路径。

### 字体与本地数据

所有 Android 构建都要求本地存在 `game-data/th15/msgothic.ttc`，缺少时 Gradle 会拒绝构建；
APK 始终内置该字体。原版 `th15.dat`、`thbgm.dat` 及字体均不入库，需使用者合法自备。

```powershell
Set-ExecutionPolicy -Scope Process Bypass -Force
. .\tools\env.ps1

# 公开包：输出 dist\th15-0.2.4-android-apk.apk（没有额外后缀）
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -VersionName 0.2.4
```

公开 Release 包内置字体和项目已跟踪的汉化差异资源，不内置原版 `th15.dat` / `thbgm.dat`，
也不含第三方美化素材。仓库本身不跟踪该素材，如果在本地自行放入，构建会按素材存在情况
一并打包；这种本地添加素材的产物不要当作公开包分发。

仅作者自用的完整数据测试包使用 `-BundleData`，文件名带 `-full` 后缀：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -BundleData -VersionName 0.2.4
# dist\th15-0.2.4-android-apk-full.apk
```

`-full` 包内含原版基底、BGM 与字体，**仅限个人自用，不得上传或公开分发**。
脚本使用临时 `subst` ASCII 盘符绕过 Windows GNU make 的中文路径问题，并在 `finally` 清除；
构建后调用 apksigner 与 16 KB 对齐校验，在 `dist/` 写 `.sha256` 和产物。

## 安装公开包

公开 Release 包内含字体 `msgothic.ttc`、简体中文差异包和应用代码，
**不含原版 `th15.dat`、`thbgm.dat` 或第三方美化素材**。

当前启动器没有文件选择器；请自备合法持有的日文原版 1.00b `th15.dat` 与 `thbgm.dat`，
通过 adb 放入应用私有目录：

```bash
adb push th15.dat thbgm.dat /sdcard/Android/data/com.zun.th15/files/th15/
adb shell am start -n com.zun.th15/.LauncherActivity
```

启动页显示「已找到 th15.dat」后点「开始游戏」。首次选择简体中文会释放内置差异包并烘焙字体。
公开包未含美化归档，所以「启用第三方美化包」开关是禁用状态。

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

## 已知问题 / Todo

- 整关通关、全部符卡/道具组合、所有触屏手势、长时间稳定性尚未完整回归
- BGM/音效、后台恢复的完整流程和主观听感尚未完成验收
- 简体中文有 7 张阶段标题图回退日文；其余汉化文字和纹理已经做编码、尺寸和格式验证
- 公开启动器暂时没有系统文件选择器，需要 adb 放入 `th15.dat` / `thbgm.dat`
- English 数据未提供，暂不支持；不伪造语言包
- 美化包只验证了提供的最终版归档；更换素材包需要重新核对格式与授权
- Android 5（minSdk 21）只完成构建配置，未在该系统版本真机验证
- 仅提供 arm64-v8a；不包含 x86_64 或 armeabi-v7a 构建

## 许可证 / License

本仓库新增的 Android 平台与移植代码以 [MIT License](LICENSE) 发布。
上游游戏重写及平台层的许可证与第三方声明见 `th15-port/upstream/`。

`th15-port/portable/sdl/third_party/` 中的 miniaudio、stb 等组件保留各自上游许可证。
原版游戏数据（`th15.dat`、`thbgm.dat`、`msgothic.ttc`）及原版图标、简体中文汉化资源
不属于 MIT 许可范围，其著作权归上海爱丽丝幻乐团 / ZUN 与各自原作者所有，不得公开分发。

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
