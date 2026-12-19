# 游戏数据目录（原版数据不入库）

日文原版 **1.00b** 素材由用户提供，放在本目录供项目构建读取；
除本说明外的原版文件与字体均被 `.gitignore` 忽略，不应提交或公开分发：

- `th15.dat`：必需；
- `thbgm.dat`：可选，缺省时游戏逻辑可走静音路径；
- `msgothic.ttc`：**所有 Android 构建都必须内置**（用户长期规则）；缺失时 Gradle
  直接拒绝构建，不再依赖系统字体作为缺字回退。

真机默认放置位置（应用专用外部目录，无需存储权限）：

```text
/sdcard/Android/data/com.zun.th15/files/th15/
    th15.dat
    thbgm.dat
    msgothic.ttc
```

也可用 `adb push th15.dat /sdcard/Android/data/com.zun.th15/files/th15/`。

本工作区目前已有 `th15.dat`（77,453,661 B）、`thbgm.dat`（490,441,728 B）和
`msgothic.ttc`（8,990,160 B）。`scripts\build-apk.ps1` 即使不带 `-BundleData`
也内置字体，只是不含数据/BGM；带 `-BundleData` 则强制要求三件套齐全，产物名带
`-full`，含原版数据与音乐，仅用于用户个人手机测试，不得公开发布或镜像。
