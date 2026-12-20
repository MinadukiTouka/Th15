# 東方紺珠伝 ～ Legacy of Lunatic Kingdom · Android 移植

非官方、非盈利的个人技术移植工作区。游戏与原作著作权归上海爱丽丝幻乐团 / ZUN；
公开 slim 构建**不含原版游戏数据或音乐，但所有构建都强制内置 `msgothic.ttc`**。
**推到用户手机上的 APK 一律使用 `-BundleData` 的 `-full.apk`**（含日文基底、BGM、
字体与中文差异包，仅个人测试，禁止公开分发）。应用图标取自用户提供的 zip 中原版
`th15.exe` 的程序图标；简体中文差异包来自同一 zip 的喵玉汉化组 / THB学园汉化补丁。

## 现在有什么

- **上游选型已落地**：以 [saekaze/th15-switch](https://github.com/saekaze/th15-switch)
  的 `8865550470233157283e255abe674bb25ef4c380` 为工程基线，游戏核心是
  [Ritosa2333/th15](https://github.com/Ritosa2333/th15)（SteinsGateON 的 C++ 重写，
  MIT）的 `fe113b6f9cbcb676b15dfd95cfd5916c4d5de95e`。完整调研见
  [上游调研与技术路线](docs/02-上游调研与技术路线.md)。
- **正式源码已在工作区**：`th15-port/` 有完整游戏逻辑、SDL2/GLES3 渲染器、原生宿主，
  外加本项目新写的 Android 入口、JNI、Gradle/NDK 工程和 Java 启动器。
- **启动页已搭好**：检查 `th15.dat` / `thbgm.dat` / `msgothic.ttc`，无数据时不允许开始；
  “启用第三方美化包”是**真实可用的可选开关，默认关闭**，使用封獣ぬえちゃん提供的
  最终版归档；OFF 读原版、ON 读美化 `th15.dat`。开关后附斜体
  `bilibili@封獣ぬえちゃん`，占位说明已整段删除，最下方是蓝色下划线官网链接
  `官网：https://minadukitouka.github.io/touka-touhou-droid/`（可点击）。
  底部含 `adb push`/触屏草案的整块说明已按用户要求删除；
  应用显示名为 `東方紺珠伝 ~ Legacy of Lunatic Kingdom`。
- **触屏操作复用 TH10**：按住拖动即移动并射击（180ms 松手宽限）、第二指 Focus、
  点惯用手一侧黑边 Bomb；右手 Esc 浮层在左上、Bomb 在右侧，左手相反。
  浮层为 `≡` + 圆形 `Esc`，Back=Esc；启动页有「触屏惯用手」「作弊移动」选项
  （默认右手、作弊移动关闭）。不再使用双击 Bomb。
- **原版图标已接入**：`tools/extract_pe_icons.py` 只读提取 `th15.exe` 的
  `RT_GROUP_ICON / IDI_ICON3`，生成 `mipmap-mdpi..xxxhdpi` 五档 PNG 并替换自绘占位图。
  原资源唯一帧只有 32×32，所以高密度是 Lanczos 放大；来源与哈希见
  [原版图标与内置语言差异包](docs/06-原版图标与三语差异包.md)。
- **简体中文差异包已内置**：启动页语言栏参照 TH095，为「🌐 语言」加下拉 Spinner；
  当前只列 `日本語` / `简体中文`，不带括号后缀。
  选简体中文会校验 APK 内 `assets/i18n/th15_zh.zip`（14.9 MB，104 个覆盖文件）并释放到
  私有 `patches/zh/`，原生优先读差异、缺项回退日文基底；字体从系统 Noto SC 烘焙
  1,604 个编码字形（含 ASCII 与回退符）。English 素材不在所给 zip 中，用户确认本阶段只做中日、日后版本再补；
  代码槽位保留，但没有伪造英文包，也不在 UI 显示不可选的英文。
- **工具链复用**：只使用 `C:\th08-toolchain` 的 JDK 17、Gradle 9.8.2、SDK 36、
  NDK r27b 等已有二进制；依赖源码、Gradle 缓存、临时文件、APK 全在工作区。
  详细边界见 [环境与已有项目勘察](docs/01-环境与已有项目勘察.md)。
- **最新手机测试包是 full**：`dist/th15-0.2.4-android-apk-full.apk`
  （678,563,483 字节，SHA-256
  `0943bd41341429fd760ebf733b222548394bae9823093f2e0ef706ab44734acc`），
  内含 `th15.dat` 77,453,661 B、`thbgm.dat` 490,441,728 B、`msgothic.ttc` 8,990,160 B
  与 `th15_zh.zip`，以及真实美化归档 `assets/beautification/th15.dat`（80,977,315 B）
  和作者转载说明；各自 SHA-256 与来源一致。apksigner v1/v2、16 KB 对齐、
  包内差异包校验均通过。原 slim 文件是旧规则产物，**不要推到手机**；
  详情与尚未验证的项目见 [验证记录](docs/05-验证记录.md)。
- **低端机性能修复（0.2.2）**：参照 TH10 的 1.1.0 优化，把原本逐批次
  `glBufferSubData` 的顶点提交改为**整帧 arena + 绘制命令队列**，每帧一次分段
  `glBufferData`（TH15 动态纹理更新会拆成约5段，零逐批上传）。Honor JDY-AN00
  （Mali-G57）实测 146 个每秒样本，中位 **60.3 fps**，143/146 样本 ≥59 fps；
  详见[低端机性能优化](docs/08-低端机性能优化.md)。启动页 `msgothic.ttc` 状态提示已删除。
- **中文启动闪退修复（0.2.3）**：中文 `musiccmt.txt` 有一条 66 字节评论，超过旧
  `MusicComments::open` 的 `<66` 限制，导致初始化末尾失败退出。动态缓冲放宽到256后，
  JDY-AN00 实测中文首次1.3s进入标题、二次0.9s命中缓存；日文同样正常。
  另修复 `fontcache/<lang>` 父目录未创建导致每次重复烘焙；失败现在会弹错误原因。
  详见[中文启动闪退与语言栏](docs/09-中文启动闪退与语言栏.md)。
- **第三方美化包已真实接入（0.2.4）**：用户交付的 ZIP 内 `th15.dat` 为完整原版格式，
  解密逐项比较205项仅24项美术/少量msg不同。APK 同时内置原版与美化归档；ON 时首次
  流式释放到私有 `beautification/th15.dat` 并校验 SHA-256，native 日志
  `init: archive ... (beautified)`；OFF 仍走原版 `(original)`。中文+美化在 Ace 3 实测
  进入标题演示；素材/作者说明不提交进 Git（见 `beautification/README.md`），
  详细见[美化包接入与启动页署名](docs/10-美化包接入与启动页署名.md)。

> 这是带真实图标和中文差异包的**开发构建**，不是“已经完整可玩的安卓版”。
> 真机上的游戏启动、触控、音频、字体烘焙、性能、存档/回放回归都还不能算完成；
> **0.2.4** 已在 OnePlus Ace 3 (PJE110, Android 16) 实测简体中文+美化开启、关闭回退
> 原版均可启动；当前设备停在简体中文启动页（美化开启）。验证不等于全部关卡/手感已完成验收。

## 目录

| 路径 | 内容 |
| --- | --- |
| [`th15-port/`](th15-port/) | 正式工程；`game/`、`src/`、`portable/` 来自 Switch 基线，`android/`、`android-host/` 为本项目新增 |
| [`third_party/`](third_party/README.md) | SDL2 2.32.10、FreeType 2.15.0 工作区副本（大目录未入库） |
| [`android/`](th15-port/android/app/build.gradle.kts) | Gradle 应用、包名、ABI、构建字段 |
| [`android-host/`](th15-port/android-host/AndroidMain.cpp) | Android `SDL_main`、触控→按键、前后台、JNI |
| [`beautification/`](beautification/README.md) | 美化包暂存与现状；目前只有说明，没有假包 |
| [`artwork/`](artwork/README.md) | 从原版 exe 提取的 32×32 图标及源说明 |
| [`localization/`](localization/README.md) | 中文差异包归属/清单/英文暂缓说明；实际内置 zip 在 `localization/assets/i18n/` |
| [`game-data/th15/`](game-data/th15/README.md) | 自备数据放置说明；没有原版文件 |
| [`tools/`](tools/env.ps1) | 环境变量与工作区本地调试密钥生成 |
| [`scripts/`](scripts/build-apk.ps1) | 构建、验签、发布到 `dist/` |
| [`docs/`](docs/) | 勘察、上游、架构、美化包约定、验证记录 |
| [`dist/`](dist/README.md) | 本次构建产物（本地） |
| [`PLAN.md`](PLAN.md) / [`DECISIONS.md`](DECISIONS.md) | 分阶段计划与技术决策 |

## 给手机放入自备数据

公开 slim 构建不含原版 `.dat`/音乐，字体已内置。若手工使用 slim 构建，可把合法自备的
日文 **1.00b** `th15.dat`（必需）、`thbgm.dat`（可选）放到：

```text
/sdcard/Android/data/com.zun.th15/files/th15/
```

或者用 adb（仅开发时手工放 slim 数据；推给手机测试请直接装 full APK）：

```powershell
adb push th15.dat /sdcard/Android/data/com.zun.th15/files/th15/
```

应用只用自己的应用专用外部目录，不申请 `MANAGE_EXTERNAL_STORAGE`，也不需要
`Download` 全目录访问。存档、回放、自动存档、字体缓存与日志也写在该目录。

## 构建

```powershell
Set-Location "E:\水無月桐花\工程文件\东方绀珠传安卓移植"
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1
```

当前脚本默认版本 `0.2.4`。**推手机命令必须带 `-BundleData`**：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1 -BundleData -VersionName 0.2.4
```

它在 `game-data/th15/` 三件套齐全时产出 `dist/th15-0.2.4-android-apk-full.apk`；
缺任意一个文件 Gradle 会拒绝构建。不带 `-BundleData` 的产物仍自动内置字体，但不含
原版数据/音乐，不能作为手机测试包。首次需要网络把 AGP 依赖取到工作区 `.gradle-home`；之后可复用缓存。脚本使用
临时 `subst` ASCII 盘符绕过 Windows GNU make 的中文路径问题，并在 `finally`
清除。

更多：[工程结构与构建](docs/03-工程结构与构建.md)、
[美化包接入约定](docs/04-美化包接入约定.md)、
[验证记录](docs/05-验证记录.md)、
[原版图标与内置语言差异包](docs/06-原版图标与三语差异包.md)。
中文编码审计与修复见[中文编码核对](docs/07-中文编码核对.md)。

## 当前不做 / 不声称

- 不是 Winlator/模拟器，也不含原版 Windows 可执行文件；
- 美化只替换作者提供的归档；不自行改图、不加入未提供的素材，素材本体不入 Git；
- English 按用户确认暂缓：所给 zip 没有英文游戏数据，当前 UI 仅显示日文与简体中文，日后补齐；
- 中文差异包有 7 张阶段标题图因 ANM 图集布局不兼容暂回退日文；中文已在 Ace3/JDY-AN00 标题启动实测，整关流程仍待验收；
- 尚未完成真机游戏流程验收；Switch 上游“完整可玩”的自述不等同于 Android 已验证；
- 不覆盖相邻工程、不借用其密钥、不把移植文件或缓存写到工作区外。
