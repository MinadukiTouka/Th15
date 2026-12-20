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
