# 第三方美化包接入（bilibili@封獣ぬえちゃん）

> **授权状态（2026-12-20，用户确认）**：作者已授权随公开包、公开 Release 分发，条件为保留
> 作者署名与转载说明（类似 MIT 署名）。因此不以“尚未确认再分发许可”为不公开的理由。
> 项目先前的 v0.2.4 公开 APK 因误按未授权处理而没有内置素材；v1.0.0 公开包已经实际内置
> `assets/beautification/th15.dat` 与 `AUTHOR-README.txt`，启动器开关可用。
> 原始 ZIP 与大体积归档仍仅为控制仓库体积而本地保存，并非因为不能公开。

## 已收到的真实素材

用户从一加 Ace 3 的 MTP 目录提供：

`内部共享存储空间/极空间/下载/file18028207179Z02101B3DD0PH/程序包/th15美化最终版/[th15] Legacy of Lunatic Kingdom.zip`

- ZIP：95,389,676 字节，SHA-256
  `89f32de7f0a7bb2fdfe887fccc55b0b1890eda963a64e91748c339e845b3fae2`
- ZIP 内有效游戏归档 `th15.dat`：80,977,315 字节，SHA-256
  `88630e1149788eda691a7392c33101befbb59188b7c4f743602eb5bd2b446c50`
- ZIP 还含 `美化包使用素材/{front,sig,title}.png`（供预览/原始素材，游戏不直接加载）与
  `desktop.ini`（含作者本机路径，已忽略，不打包）。
- 作者说明原文已保留为 [`AUTHOR-README.txt`](AUTHOR-README.txt)：Made by 封獣ぬえちゃん；
  loading 贴图/主界面/front 的作者鸣谢与 B站、Q群信息；要求转载附带该文本。
  该文本也内置到 APK 的 `assets/beautification/AUTHOR-README.txt`，随包附带。

原始 ZIP 与解包缓存只在被 Git 忽略的 `.build-tmp/beautification-input/`。
实际参与构建的原始归档副本位于 `beautification/assets/th15.dat`（为仓库体积而未入库）；
这是作者提供的 `th15.dat` 的**逐字节副本**，没有改图、重新压缩或伪造内容。
作者公开分发授权已确认；构建公开包时应附带本目录 `AUTHOR-README.txt` 全文与署名。

## 真实内容与兼容性

用项目自己的 `Archive`/`LZSS`/`ResourceCrypt` 解码后与原版逐条比较：
两边都是 205 项，同名同序；**181 项完全相同，24 项不同**：

- `front.anm`、`sig.anm`、`title.anm`；
- `pl00.anm`、`pl01.anm`、`pl02.anm`、`pl03.anm`；
- `st01enm.anm` … `st07enm*.anm`（各关敌机/演出美术）；
- `st04a~d.msg`、`st07a~d.msg` 的少量文本。

其余原版脚本、系统文件、音乐表等未变。这里的 `th15.dat` 是纯资源替换，不引入 DLL 注入、
不改变判定/存档格式。可选美化只影响启动时打开哪个归档：

- OFF：`<data>/th15.dat`（内置原版）——与以前完全相同的读取路径。
- ON：`<data>/beautification/th15.dat`（从 APK 释放并校验）。
  字体、`thbgm.dat`、存档、回放与语言差异包仍使用各自原路径，**关闭时不会加载美化归档**。

中文和美化可同时开启：中文 `patches/zh` 仍优先覆盖翻译/纹理；对 `title.anm` 等已由
美化归档改动的图集，原有 `localize_anm_textures` 只在布局完全兼容时覆盖，否则保留
美化底图并继续显示中文文本。真机已验证 `language zh + beautification requested=1`。

## 代码与发包

| 位置 | 作用 |
| --- | --- |
| `LaunchSettings.java` | 持久化开关，默认关闭；只有真实包存在时 `BEAUTIFICATION_PACK_AVAILABLE=true` |
| `LauncherActivity.java` | 开关真实生效；启动前后台释放；失败会显示原因并允许重试 |
| `BeautificationInstaller.java` | 从 APK `assets/beautification/th15.dat` 释放到应用目录，1MB流式拷贝同时做 SHA-256，`.part` 原子提交并写 `.complete` 校验标记 |
| `GameActivity.java` | 创建前传开关；切换后回到旧游戏任务会自动关闭，重新按新选择加载，不热切正在运行的归档 |
| `android-host/AndroidMain.cpp` / `Platform.*` / `Application.cpp` | 原生选择美化归档，日志 `init: archive ... (beautified/original)` |
| `build.gradle.kts` | `BundleBeautificationAssets` 把本地真实归档与作者说明打进 APK；缺素材则开关不可用，绝不伪造 |

真机（一加 Ace 3 PJE110，Android 16）实测：

- 开启后首次启动自动释放 80,977,315 字节归档，设备上 SHA-256 与作者归档一致；
- `language zh`、`beautification requested=1` → `init: archive .../beautification/th15.dat (beautified)`
  → `game initialised in 0.6s`，进入中文标题演示且画面出现美化包的新 HUD/图；日志无 fatal；
- 关闭并重新启动 → `beautification requested=0` →
  `init: archive .../th15.dat (original)` → `game initialised in 0.6s`；再开启恢复；
- 记录见 `docs/10-美化包接入与启动页署名.md`、`docs/0.2.4-oneplus-beautified.log`、
  `docs/0.2.4-oneplus-original.log`。

仍未做：整关通关/所有符卡的美化图逐项截图核对；仅实测标题演示和启动加载。
