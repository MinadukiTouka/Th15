# 第三方源码依赖（仅工作区内）

这些是不可直接手写的上游库源码；本项目的副本在 `third_party/`，构建不会
回写到相邻 TH10 工程或 C 盘工具目录。两者均从相邻 TH10 的已获取依赖快照
复制而来，版本与它固定的下载版本一致（SHA-256 的原始 zip 不在本项目重复保存）。

| 目录 | 版本 | 用途 | 许可 |
| --- | --- | --- | --- |
| `SDL2/` | 2.32.10 | Android 窗口、GLES3 上下文、触摸 / 按键事件、队列音频 | zlib，见 `SDL2/LICENSE.txt` |
| `freetype/` | 2.15.0 | 首次启动从 `msgothic.ttc`（或系统 CJK 字体）烘焙 T15G 字形表 | FreeType License / GPLv2 双许可，见 `freetype/LICENSE.TXT`；本项目按 FreeType License 使用 |

原生库会编进 APK，因此不是“开发期工具”；源码留在工作区，`-BundleData` 的
full 个人包也只从工作区 `game-data/th15/` 带入用户数据，不会把原版数据带进公共 slim 包。SDL2 自带 Java glue 从
`SDL2/android-project/app/src/main/java` 编入，FreeType 用 amalgamation
源文件由 NDK 编译（与 TH10 的做法一致）。

其他内嵌第三方头文件（`miniaudio.h`、`stb_image.h`、`stb_vorbis.h`）随
`th15-port/portable/sdl/third_party/` 基线保留各自 LICENSE / 文件头声明。
