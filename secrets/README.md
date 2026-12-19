# 本地签名

`debug.keystore` 由 `tools/make-debug-keystore.ps1` 首次构建时在本目录生成，
口令为公开的调试口令 `android`，只用于本地 `/debug` 安装，不属于发布凭据。

正式发布应另建受密码保护的 keystore 与 `keystore.properties`（`storeFile`、
`storePassword`、`keyAlias`、`keyPassword`），再以 `-Pth15.keystore=<绝对路径>`
传给 Gradle。本目录内容不入库；这里不创建、也不冒用相邻项目的发布密钥。
