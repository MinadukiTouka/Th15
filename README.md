# 東方紺珠伝 ～ Legacy of Lunatic Kingdom · Android 移植

非官方、非盈利的个人技术移植工作区。游戏与原作著作权归上海爱丽丝幻乐团 / ZUN；
本工作区**不含原版游戏数据、音乐、字体或商业封面**。

## 现在有什么

- **上游选型已落地**：以 [saekaze/th15-switch](https://github.com/saekaze/th15-switch)
  的 `8865550470233157283e255abe674bb25ef4c380` 为工程基线，游戏核心是
  [Ritosa2333/th15](https://github.com/Ritosa2333/th15)（SteinsGateON 的 C++ 重写，
  MIT）的 `fe113b6f9cbcb676b15dfd95cfd5916c4d5de95e`。完整调研见
  [上游调研与技术路线](docs/02-上游调研与技术路线.md)。
- **正式源码已在工作区**：`th15-port/` 有完整游戏逻辑、SDL2/GLES3 渲染器、原生宿主，
  外加本项目新写的 Android 入口、JNI、Gradle/NDK 工程和 Java 启动器。
- **启动页已搭好**：检查 `th15.dat` / `thbgm.dat` / `msgothic.ttc`，无数据时不允许开始；
  已有“启用第三方美化包”可选开关，**默认关闭**。美化包尚未收到，所以它现在明确禁用，
  不会假装替换了素材。
- **工具链复用**：只使用 `C:\th08-toolchain` 的 JDK 17、Gradle 9.8.2、SDK 36、
  NDK r27b 等已有二进制；依赖源码、Gradle 缓存、临时文件、APK 全在工作区。
  详细边界见 [环境与已有项目勘察](docs/01-环境与已有项目勘察.md)。
- **首次构建已通过**：2026-12-19 在工作区完成 arm64-v8a 交叉编译与
  `assembleRelease`，产出 `dist/th15-0.1.0-android-apk.apk`（5,488,912 字节，
  SHA-256 `79c2b7bc…d0ca1ccc`，apksigner v1/v2 与 16 KB 对齐检查通过）；
  详情与尚未验证的项目见 [验证记录](docs/05-验证记录.md)。真机安装因检测到设备正在
  运行另一个游戏而主动避让，**未做真机运行验证**。

> 这只是移植的**骨架与首次编译验证**，不是“已经完整可玩的安卓版”。
> 真机上的游戏启动、触控、音频、字体烘焙、性能、存档/回放回归都还不能算完成；
> 美化包的实际内置与加载也必须等真实包和格式到达后再做。

## 目录

| 路径 | 内容 |
| --- | --- |
| [`th15-port/`](th15-port/) | 正式工程；`game/`、`src/`、`portable/` 来自 Switch 基线，`android/`、`android-host/` 为本项目新增 |
| [`third_party/`](third_party/README.md) | SDL2 2.32.10、FreeType 2.15.0 工作区副本（大目录未入库） |
| [`android/`](th15-port/android/app/build.gradle.kts) | Gradle 应用、包名、ABI、构建字段 |
| [`android-host/`](th15-port/android-host/AndroidMain.cpp) | Android `SDL_main`、触控→按键、前后台、JNI |
| [`beautification/`](beautification/README.md) | 美化包暂存与现状；目前只有说明，没有假包 |
| [`game-data/th15/`](game-data/th15/README.md) | 自备数据放置说明；没有原版文件 |
| [`tools/`](tools/env.ps1) | 环境变量与工作区本地调试密钥生成 |
| [`scripts/`](scripts/build-apk.ps1) | 构建、验签、发布到 `dist/` |
| [`docs/`](docs/) | 勘察、上游、架构、美化包约定、验证记录 |
| [`dist/`](dist/README.md) | 本次构建产物（本地） |
| [`PLAN.md`](PLAN.md) / [`DECISIONS.md`](DECISIONS.md) | 分阶段计划与技术决策 |

## 给手机放入自备数据

默认公开构建不含原版文件。把合法自备的日文 **1.00b** `th15.dat`（必需）、
`thbgm.dat`（可选）、`msgothic.ttc`（可选）放到：

```text
/sdcard/Android/data/com.zun.th15/files/th15/
```

或者用 adb：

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

首次需要网络把 AGP 依赖取到工作区 `.gradle-home`；之后可复用缓存。脚本使用
临时 `subst` ASCII 盘符绕过 Windows GNU make 的中文路径问题，并在 `finally`
清除。默认产物类似 `dist/th15-0.1.0-android-apk.apk` 和同名 `.sha256`。

更多：[工程结构与构建](docs/03-工程结构与构建.md)、
[美化包接入约定](docs/04-美化包接入约定.md)、
[首次验证记录](docs/05-验证记录.md)。

## 当前不做 / 不声称

- 不是 Winlator/模拟器，也不含原版 Windows 可执行文件；
- 尚未收到第三方美化包，不猜测其格式，不伪造素材；开关可见但当前不可开启；
- 尚未完成真机游戏流程验收；Switch 上游“完整可玩”的自述不等同于 Android 已验证；
- 不覆盖相邻工程、不借用其密钥、不把移植文件或缓存写到工作区外。
