# 本地构建产物

`scripts\build-apk.ps1` 会把 APK 和 `.sha256` 写到此处。

默认包名 `th15-<version>-android-apk.apk`，不含原版 `.dat`/音乐，但**仍内置
`msgothic.ttc`**（所有包都强制带字体）。`-BundleData` 产生的 `-full.apk`
含 `th15.dat` + `thbgm.dat` + `msgothic.ttc`，仅供用户个人手机测试，不发布、不镜像。
**推给用户手机的 APK 一律必须是 `-full.apk`。**

APK 与散列默认被 `.gitignore` 忽略，但会保留在工作区内。
