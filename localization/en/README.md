# English 试验差异包（v1.0.2）

来源：[Touhou Patch Center](https://www.thpatch.net/) 的 thcrap `lang_en` 英语语言包，
通过官方补丁服务器 `https://srv.thpatch.net/lang_en/` 读取（2026-12-23 快照）。
这是正在验证的**试验版**，不是完整英文移植；启动器仍使用原有 `🌐 语言` 下拉，新增 `English`。

## 已包含

| 内容 | 数量 | 说明 |
| --- | ---: | --- |
| `th15/*.msg.jdiff` 转成的 `data/*.msg` | 36 | 覆盖全部故事/结局消息文件，替换 1355 个对话组 |
| 英文符卡名映射 | 60 | `tools/build_en_i18n_pack.py` 生成 `en_spellmap.inc` |
| 英文音乐标题/评论 | 17 曲 | `data/musiccmt.txt`，标题来自 `lang_en/themes.js`，评论来自 `musiccmt.js` |
| 兼容 PNG | 56 | 46 张嵌入纹理尺寸/横向切片兼容 + 9 张 help + 1 张独立版本图 |
| 许可/署名说明 | 1 | `NOTICE.txt`（随差异包分发，运行时忽略） |

打包器：`tools/build_en_i18n_pack.py`。它是确定性的，输入为原版 1.00b MSG、已审核的
thcrap 文本/脚本表与 PNG；清单 `manifest.json` 列出每项路径、长度、SHA-256 及源快照哈希。
包内没有原版 `th15.dat`/日文 MSG 全文，只包含差异资源。

## 试验版明确限制

- **16 行 ruby 注音标记被省略，正文行保留**。thcrap 在 Windows 原版里用 binhack + GDI
  度量动态填 ruby 的宽度/偏移；当前引擎需要预先写入数值，本试验不伪造这些数值。
- thcrap 在 319 行里使用的富文本标签（`<r$…>`、`<i$…>`、`<c$…>` 等）只保留可见文字，
  去掉颜色/粗体/斜体/居中/制表位等样式。具体按 thcrap `layout_process` 语义：
  `ts` 制表位定义不显示，其余取参数 1。没有把标签原样写进游戏。
- 15 行含当前 CP932 字体路径不支持的符号：窄空格→空格、长破折号→`-`、`ō`→`o`；
  弯引号等能由 CP932 表示的保留。符卡名 `Saké` 在英文模式写成 `Sake`。
- 12 张 PNG 明确排除（几何尺寸/图集布局不兼容当前覆盖器，保留日文基底图）：
  `ascii/loading.png`、`ascii/pause_title.png`、`face/enemy7/face07n2.png`、
  `face/pl02/face_pl02hp.png`、`front/logo/st01logo.png`–`st07logo.png`、
  `title/title_logo.png`。
- 70 张减这 12 张后是 58 张，其中另外 2 张 `help_08.v1.00a.png`、`help_09.v1.00a.png`
  是旧版 `1.00a` 的备用名字，1.00b 不引用，因此实际打包 56 张。
- 英文模式下 `title/title_logo.png` 尺寸不兼容而保留日文图；7 张阶段 logo、2 张头像、
  2 张 ascii 文字图同样保留日文/原版。其余英文 UI PNG 可见。
- 美化 ON 时，英文兼容 PNG 的 `front/front00.png` 与 `loading/sig1280.png` 继续被保护，
  不覆盖作者美术；其他重合的英文图属于上面已排除的 12 张，所以当前没有新增冲突。
- **尚未验证**：当前无在线 Android 设备，尚未实际进入英文模式截图/跑完整流程；
  字体宽度、换行、气泡与菜单可能过长或裁切。此包只用于先看英文文字能否正常显示。

## 许可与署名

- thcrap 程序本身是 Unlicense；语言数据来自 Touhou Patch Center，其 FAQ 说明提交的
  原文/译文按 **Creative Commons Attribution-ShareAlike 4.0 International** 发布。
- 英文译文是 CC BY-SA 4.0 衍生数据：署名 Touhou Patch Center `lang_en` 贡献者，
  附许可链接、注明转换修改，英文译文同样按 CC BY-SA 4.0 共享。
- 许可全文：`localization/en/LICENSE-CC-BY-SA-4.0.txt`；包内 `NOTICE.txt` 也说明署名、
  来源、修改内容。原文游戏内容权利仍归 ZUN / 上海爱丽丝幻乐团。
