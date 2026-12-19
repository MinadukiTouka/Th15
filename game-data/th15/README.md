# 游戏数据目录（不自带原版文件）

默认公开构建**不打包**原版游戏数据。请合法自备 TH15 日文原版 **1.00b**：

- `th15.dat`：必需；
- `thbgm.dat`：可选，缺省时游戏逻辑可走静音路径；
- `msgothic.ttc`：可选；缺失时 Android 字体烘焙尝试系统 CJK 字体，
  字形可能与 Windows 原版不同。

真机默认放置位置（应用专用外部目录，无需存储权限）：

```text
/sdcard/Android/data/com.zun.th15/files/th15/
    th15.dat
    thbgm.dat
    msgothic.ttc
```

也可用 `adb push th15.dat /sdcard/Android/data/com.zun.th15/files/th15/`。

仅本地测试可把文件放到本目录，再用 `scripts\build-apk.ps1 -BundleData`：
产物名带 `-full`，含原版数据的 APK 不得公开分发。本目录除本说明外默认被
`.gitignore` 忽略。
