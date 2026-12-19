# 本地构建产物

`scripts\build-apk.ps1` 会把 APK 和 `.sha256` 写到此处。

默认包名 `th15-<version>-android-apk.apk`，不含原版 `.dat`、音乐或字体。
`-BundleData` 产生的 `-full.apk` 仅供本地开发验证，不发布、不镜像。

APK 与散列默认被 `.gitignore` 忽略，但会保留在工作区内。
