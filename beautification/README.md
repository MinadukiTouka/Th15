# 第三方美化包暂存区

**当前状态：尚未收到美化包，本目录没有打包任何素材。**

启动界面的「启用第三方美化包」开关已经画在界面上并默认关闭，但
`BEAUTIFICATION_PACK_AVAILABLE` 暂为 `false`，所以现在开关是灰的；
原生层 `nativeSetBeautification()` 也只会记录请求，不会替换任何资源。
这是有意的：不能把占位图或未经提供的素材说成第三方美化包。

## 收到包后先核对

- 原始压缩包 / 目录及校验值、作者、版本、许可与再分发范围；
- 它面向的是原版 TH15 1.00b、某个汉化版，还是 Switch/Web 重写；
- 它是否依赖 Windows 的 `d3d9.dll` / DLL 注入（参考仓库
  `xfgryujk/TH15ModLoader` 就是这种模式），还是只替换贴图、字体、脚本或 `th15.dat`；
- 是否需要一个特定加载顺序、字体或分辨率，是否会改存档 / 回放格式；
- 关闭开关时能否保证走与原版重写完全一致的资源路径。

## 已预留的接入点

| 位置 | 作用 |
| --- | --- |
| `th15-port/android/app/src/main/java/com/zun/th15/LaunchSettings.java` | 持久化开关，总默认关闭；包不可用时强制返回关闭 |
| `LauncherActivity.java` | 启动页上的可选开关与状态说明 |
| `GameActivity.java` | 启动游戏前把开关传给 `nativeSetBeautification(boolean)` |
| `th15-port/android-host/AndroidMain.cpp` | JNI 接口和 `beautification_requested`；真正的资源覆盖 / 加载器尚未实现 |
| `th15-port/android/app/build.gradle.kts` | `BEAUTIFICATION_PACK_AVAILABLE` 功能闸门，当前固定 `false` |

待包格式确定后再内置到 APK，并补加载器、关闭时回退、素材清单校验和真机截图。
