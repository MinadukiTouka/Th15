# TH15 原版程序图标

- 来源：`E:\水無月桐花\游戏\東方project\(TH15) Touhou Kanjuden ~ Legacy of Lunatic Kingdom.zip`
  日文根目录 `(TH15) Touhou Kanjuden ~ Legacy of Lunatic Kingdom/th15.exe`
  （SHA-256 `67a642357c8777089f468aab9c7a0ae346ebdb62849d842a7b7b18d1e6910364`）；
  中文根与日文根的 `th15.exe` 完全相同。
- 仅把 exe 当数据读取，没有运行它。PE 资源为 `RT_GROUP_ICON / IDI_ICON3`，
  其中一个 `RT_ICON`（id 1，语言 1041），唯一帧 **32×32**。
- `th15-icon-original.ico` 是脚本 `tools/extract_pe_icons.py` 从资源重建的 ICO；
  `th15-icon-original-32.png` 是它的无损像素预览。
- Android 启动图标由 `tools/install_android_icon.py` 以 Pillow Lanczos 放大到各密度
  `mipmap-*/ic_launcher.png`，完整保留原版图案，没有重画；原图只有 32px，
  在高密度屏上会偏软，这是源素材分辨率所限。
- 原版美术版权归原作者；这里仅用于用户要求的个人移植应用图标，不表示官方授权。
