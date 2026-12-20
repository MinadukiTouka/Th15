# 東方紺珠伝 ～ Legacy of Lunatic Kingdom · Android 移植

把《東方紺珠伝 ～ Legacy of Lunatic Kingdom.》（东方 Project 第 15 作，TH15 / 原版 1.00b）
移植到 Android 的非官方个人项目。不是模拟器，不包含原版 Windows 可执行文件。

- 上游引擎：[Ritosa2333/th15](https://github.com/Ritosa2333/th15) 的 C++ Clean-room 重写（MIT）。
- 直接基线：[saekaze/th15-switch](https://github.com/saekaze/th15-switch)（Switch 原生移植，提供 SDL/GLES 平台层与游戏核心）。
- 本仓库新增 **Android 后端**：SDL2 + OpenGL ES 3 + AAudio/OpenSL、触屏操作、中文差异包、
  系统字体烘焙、原生启动器与 Gradle 打包。
- 作者：MinadukiTouka　·　包名：`com.zun.th15`　·　官网：<https://minadukitouka.github.io/touka-touhou-droid/>
- 源码：<https://github.com/MinadukiTouka/Th15>　·　许可：[MIT](LICENSE)（上游及第三方声明见 `th15-port/upstream/`）

> 本仓库**不包含**原版 `th15.dat`、`thbgm.dat`、`msgothic.ttc`、APK、签名密钥或美化包原始素材。
> 从干净源码 checkout 构建的公开包只带字体与汉化差异补丁；本地额外放入作者素材时才会
> 内置可选美化归档。使用者须自备合法持有的原版游戏数据。
> 内置完整数据的 `-full` 包仅作者自用测试，**不得公开分发**。

## 当前状态（0.2.4 / versionCode 204）

- [x] 原生 Android 入口：SDL2 窗口、GLES3 渲染、AAudio/OpenSL 输出、前后台与存档
- [x] 触控操作沿用 TH10：拖动移动并射击、双指低速、惯用手侧黑边 Bomb、`≡`/圆形 `Esc`
- [x] 启动器：原版图标、数据自检、语言下拉、惯用手、作弊移动、第三方美化开关
- [x] **日文原版 + 简体中文**：内置汉化差异包与 CP932→GBK 名称字典，中文用系统 Noto SC
      烘焙所需 1,604 个字形，字体缓存按语言隔离
- [x] **低端机渲染优化**：移植 TH10 的整帧 arena + 绘制命令队列，消除逐批
      `glBufferSubData`；荣耀 JDY-AN00（Mali-G57）实测中位 **60.3 fps**（146 个每秒样本）
- [x] **第三方美化包真实接入**：封獣ぬえちゃん（bilibili）提供的最终版 `th15.dat` 可选加载；
      ON/OFF 实测分别使用美化/原版归档
- [x] 真机验证：HONOR JDY-AN00（Android 14）与 OnePlus Ace 3 PJE110（Android 16）
- [ ] 全关卡/全部符卡/长时间稳定性与所有输入组合的完整回归仍在继续
- [ ] English 暂缓：未获得英文游戏数据，不在启动页显示不可用选项

> 以上是本项目已经实现和实际跑到的范围，不把上游“完整可玩”的自述当作 Android 全流程验收。

## 功能与操作

### 触屏

- **移动 / 射击**：单指按住并拖动；松手后有 180 ms 射击宽限
- **低速 / 瞄准**：第二根手指按住，Focus
- **Bomb**：点击惯用手一侧的黑边；不使用双击 Bomb
- **惯用手**：启动页切换。右手模式 `Esc` 左上、`Bomb` 右侧；左手模式相反
- **Esc / 返回**：细 `≡` 与圆形 `Esc` 浮层、系统返回键均映射 Esc/Cancel
- **作弊移动**：启动器开关；开启后取消触屏拖动速度上限（默认关闭）
- 游戏固定 60 Hz 逻辑，启动后请求面板 60 Hz 模式

### 启动界面

- 标题下方是 TH095 式「🌐 语言」下拉：`日本語` / `简体中文`
- 数据、BGM 状态自检；所选集成了完整数据时点「开始游戏」会先流式释放到应用私有目录
- 「启用第三方美化包 bilibili@封獣ぬえちゃん」开关默认关闭：
  - **OFF**：读取原版 `<data>/th15.dat`
  - **ON**：首次释放并校验美化归档 `<data>/beautification/th15.dat`，随后走美化画面
  - 不改存档/回放格式；中文差异包可叠加；切换后不会热换已加载的游戏任务
- 页面底部为可点击的官网链接：<https://minadukitouka.github.io/touka-touhou-droid/>

### 简体中文

- 内置 `assets/i18n/th15_zh.zip` 差异包（104 个覆盖项），来自指定的汉化资源；
  只在选择简体中文时释放到 `<data>/patches/zh/`，并校验 SHA-256
- MSG/TXT 使用 GBK，字体从 Android 系统 `NotoSansCJK-Regular.ttc` 的 SC face 烘焙；
  日文基底仍为 CP932 + `msgothic.ttc`
- 名称/部分符卡提示在显示前查 CP932→GBK 字典；7 张阶段标题图因图集布局不同保留日文
- 中文首次字体烘焙约 0.3–1.3 秒，之后命中缓存约 0.8–0.9 秒完成初始化
- 中文化基于第三方的喵玉汉化组 / THB学园资源，文本/翻译权利归原权利人

### 第三方美化包

- 作者：**封獣ぬえちゃん**；转载说明原文随 APK 及仓库
  [`beautification/AUTHOR-README.txt`](beautification/AUTHOR-README.txt) 附带
- 美化最终版使用作者完整的 TH15 格式 `th15.dat`，与原版解密逐条比较：205 项中 181 项
  完全相同、24 项为 front/sig/title、自机/敌机美术及少量 msg 的替换
- 原始归档与预览图因体积/授权**不提交到 Git**。本地构建时把作者的 `th15.dat` 放到
  `beautification/assets/th15.dat`，把转载说明放到 `beautification/AUTHOR-README.txt`；
  素材存在时 Gradle 自动打包并打开开关，缺素材则开关禁用，不会伪造素材
- APK 内归档流式释放时校验 SHA-256 并原子提交；美化不修改判定或存档结构

### 渲染与性能

TH15 的原 `Renderer` 在每个批次立即 `glBufferSubData`，在低端 Mali GPU 上提交开销很高。
0.2.2 起参照 TH10 1.1.0：

- 绘制命令携带 State 快照进入帧内 arena，帧末 `glBufferData` 一次上传并顺序回放
- 动态纹理/HUD 更新前会安全 drain；保留 TH15 的 renderScale、脏区、实例化与混合
- `glBufferSubData` 0 次/帧；每帧约 5 次分段 `glBufferData`（不是宣称只有 1 次）
- 荣耀 JDY-AN00 上标题演示 146 个每秒样本：中位 60.3 fps，143/146 ≥59 fps，
  step 中位约 1.57 ms/帧；三个低样本期间有 adb 启动/截屏操作
- 运行日志 `<data>/th15-android.log`：每秒一行 `perf:`，记录 fps、GL draw/上传、step 时间等

## 构建

环境：Windows、JDK 17、Android SDK 36、NDK r27b、Gradle 9.8.2。
作者本机工具链在 `C:\th08-toolchain`（见 [`tools/env.ps1`](tools/env.ps1)），
`third_party/` 的 SDL2 / FreeType 工作区副本不入库，获取方式见
[`third_party/README.md`](third_party/README.md)。不使用任何相邻工程的密钥。

```powershell
Set-ExecutionPolicy -Scope Process Bypass -Force
. .\tools\env.ps1

# 公开 slim 包：只强制内置字体，需要另行提供游戏数据
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -VersionName 0.2.4

# 仅自用的 full 包：需 game-data/th15/{th15.dat,thbgm.dat,msgothic.ttc}
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -BundleData -VersionName 0.2.4
```

- `scripts/build-apk.ps1` 用内置 debug keystore 配置签名，构建后调用 apksigner 与
  16 KB 对齐校验并写 `.sha256`；产物在 `dist/`（不进 Git）
- 推手机必须使用 `-BundleData` 生成的 **full** 包。完整数据只供本机测试，不分发
- `scripts\build-apk.ps1` 默认版本 `0.2.4` / versionCode `204`，可通过参数覆盖
- 构建缓存全在工作区 `.gradle-home/`；脚本用临时 `subst` ASCII 盘符绕过中文路径
  （Windows GNU make/SDL/Make 路径限制），在 `finally` 清除别名

APK 内置内容：

| 构建 | 字体 | 原版 th15.dat | thbgm.dat | 中文差异包 | 美化归档 |
| --- | --- | --- | --- | --- | --- |
| 公开 slim | `msgothic.ttc` | 否 | 否 | `th15_zh.zip` | 本地有素材时 |
| 自用 full | `msgothic.ttc` | 是 | 是 | `th15_zh.zip` | 本地有素材时 |

> `game-data/th15/`、`beautification/assets/`、`secrets/`、`dist/`、`.build-tmp/`、
> `.gradle-home/` 均被忽略，不在 Git 历史中。原版数据、中文差异包和美化美术的
> 权利归各自原作者，本仓库只保留为个人非商业移植所需的代码与可重建说明。

## 目录

| 路径 | 内容 |
| --- | --- |
| [`th15-port/`](th15-port/) | 上游游戏核心、`game/`、`portable/` 与 Android 宿主 |
| [`th15-port/android-host/`](th15-port/android-host/) | SDL_main、触摸、JNI、性能诊断、资源本地化入口 |
| [`th15-port/android/app/`](th15-port/android/app/) | Gradle/NDK 工程、Java 启动器/GameActivity、图标与资源 |
| [`th15-port/src/`](th15-port/src/) | 平台层、字体烘焙、图形/音频设备；相对上游的少量改动见 docs |
| [`th15-port/game/Archive.cpp`](th15-port/game/Archive.cpp) | TH15 归档解密/LZSS；美化包接入不改格式 |
| [`th15-port/portable/sdl/Renderer.cpp`](th15-port/portable/sdl/Renderer.cpp) | GLES3 渲染器：整帧 arena + 延迟绘制命令 |
| [`localization/`](localization/) | 内置中文差异包与生成的 GBK/字形表（zip 14.9 MB） |
| [`artwork/`](artwork/) | 从原版 th15.exe 提取的 32×32 图标及安装脚本说明 |
| [`beautification/`](beautification/) | 美化包接入说明、作者转载文本；归档本体不提交 |
| [`tools/`](tools/) | 环境、图标提取、汉化资源构建/编码核对脚本 |
| [`scripts/`](scripts/) | APK 构建、签名、对齐与校验 |
| [`docs/`](docs/) | 上游调研、工程结构、逐步验证记录、性能/中文/美化专题与截图 |
| `game-data/`、`dist/`、`secrets/` | 自备数据、本机构建产物、签名密钥（均不提交） |

## 已验证设备与记录

| 设备 | 系统 | 结果 |
| --- | --- | --- |
| HONOR JDY-AN00（Mali-G57） | Android 14 / SDK 34 | 原版日文/简体中文启动、中文标题演示；146 秒性能日志中位 60.3 fps；字体缓存二次命中 |
| OnePlus Ace 3 PJE110 | Android 16 / SDK 36 | 0.2.4 full 首次安装；中文+美化 ON 与 OFF 原版都能进入标题演示，日志确认 `beautified`/`original` 两条路径 |

- 总验证记录：[`docs/05-验证记录.md`](docs/05-验证记录.md)
- 架构与构建：[`docs/03-工程结构与构建.md`](docs/03-工程结构与构建.md)
- 图标/中文差异包：[`docs/06-原版图标与三语差异包.md`](docs/06-原版图标与三语差异包.md)、
  [`docs/07-中文编码核对.md`](docs/07-中文编码核对.md)
- 性能：[`docs/08-低端机性能优化.md`](docs/08-低端机性能优化.md)
- 中文启动与语言栏：[`docs/09-中文启动闪退与语言栏.md`](docs/09-中文启动闪退与语言栏.md)
- 美化包接入与署名：[`docs/10-美化包接入与启动页署名.md`](docs/10-美化包接入与启动页署名.md)
- 截图证据：[`docs/screenshots/`](docs/screenshots/)（含中文运行、低端机性能、最终启动页与美化效果）
- 关键决策与开放问题：[`DECISIONS.md`](DECISIONS.md)、[`PLAN.md`](PLAN.md)

## 已知边界

- 当前已实测启动页、字体烘焙、标题模式选择/标题演示、中文与美化开关；没有代替玩家
  完成整关全流程和所有符卡/输入组合的回归，长期稳定性仍需测试
- 中文有 7 张阶段标题图保留日文（原版图集布局与汉化 PNG 不兼容，安全回退）
- English 暂缓，仅当真实英文差异包加入后才会出现选项；不伪造英语包
- 第三方美化包作者只提供最终游戏归档与预览素材；仓库不自行改图，缺少原始素材时
  构建会关闭美化开关
- 尚不声称支持 x86_64、32 位 ARM 或非 Android 平台；当前目标/验证为 arm64-v8a

## 法律声明

本项目为非官方、非盈利的技术研究项目，与上海爱丽丝幻乐团及 ZUN 无任何关联。
《東方紺珠伝 ～ Legacy of Lunatic Kingdom.》及其角色、图像、音乐、文本的著作权归
上海爱丽丝幻乐团 / ZUN 及各自原作者所有。

- 本项目不包含原版 Windows 程序；仓库中的原版图标和简体中文差异包仅用于个人
  非商业移植测试，权利归原权利人。
- 公开构建不含 `th15.dat` / `thbgm.dat` 基底；使用者必须合法持有原作。
- 带完整数据的本地 full 包仅供作者个人测试，不公开分发。
- 上游游戏重写及平台层按其 LICENSE/NOTICE（MIT、CC0 等，见 `th15-port/upstream/`）；
  本仓库新增的 Android 平台代码以 [MIT](LICENSE) 发布。
- 美化包版权归 **封獣ぬえちゃん** 与说明中列出的各位画师所有；作者转载文本随包附带，
  仓库不把美化素材作为开源代码发布。
