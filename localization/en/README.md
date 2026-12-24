# English 试验差异包（v1.0.10）

来源：[Touhou Patch Center](https://www.thpatch.net/) 的 thcrap `lang_en` 英语语言包，
通过官方补丁服务器 `https://srv.thpatch.net/lang_en/` 读取（2026-12-23 快照）。
这是正在验证的**试验版**，不是完整英文移植；启动器仍使用原有 `🌐 语言` 下拉，新增 `English`。

## 已包含

| 内容 | 数量 | 说明 |
| --- | ---: | --- |
| `th15/*.msg.jdiff` 转成的 `data/*.msg` | 36 | 覆盖全部故事/结局消息文件，替换 1355 个对话组 |
| 英文符卡名映射 | 60 | `tools/build_en_i18n_pack.py` 生成 `en_spellmap.inc` |
| 英文音乐标题/评论 | 17 曲 | `data/musiccmt.txt`，标题来自 `lang_en/themes.js`，评论来自 `musiccmt.js` |
| 兼容 PNG | 57 | 46 张原尺寸兼容 + 2 张适配图（pause_title、title_item00）+ 9 张 help |
| 许可/署名说明 | 1 | `NOTICE.txt`（随差异包分发，运行时忽略） |

打包器：`tools/build_en_i18n_pack.py`。它是确定性的，输入为原版 1.00b MSG、已审核的
thcrap 文本/脚本表与 PNG；清单 `manifest.json` 列出每项路径、长度、SHA-256 及源快照哈希。
包内没有原版 `th15.dat`/日文 MSG 全文；`title/title_item00.png` 例外说明见下方合成图集条目。

## 试验版明确限制

- **16 行 ruby 注音标记被省略，正文行保留**。thcrap 在 Windows 原版里用 binhack + GDI
  度量动态填 ruby 的宽度/偏移；当前引擎需要预先写入数值，本试验不伪造这些数值。
- thcrap 在 319 行里使用的富文本标签（`<r$…>`、`<i$…>`、`<c$…>` 等）只保留可见文字，
  去掉颜色/粗体/斜体/居中/制表位等样式。具体按 thcrap `layout_process` 语义：
  `ts` 制表位定义不显示，其余取参数 1。没有把标签原样写进游戏。
- 15 行含当前 CP932 字体路径不支持的符号：窄空格→空格、长破折号→`-`、`ō`→`o`；
  弯引号等能由 CP932 表示的保留。符卡名 `Saké` 在英文模式写成 `Sake`。
- 11 张 PNG 明确排除（几何尺寸/图集布局不兼容当前覆盖器，保留原版图）：
  `ascii/loading.png`、`face/enemy7/face07n2.png`、`face/pl02/face_pl02hp.png`、
  `front/logo/st01logo.png`–`st07logo.png`、`title/title_logo.png`。
- `title/title_item00.png` 是合成图集：以原版 ANM 解出的图为底，只覆盖 thcrap 英文已翻译的
  右侧两个矩形，保留原版英文主菜单、Slow/Pause 与数字；右侧显示 Shot/Bomb、
  `Resume from last save?`、`Yes/No`、`Save data available`。
- `ascii/pause_title.png`（英文192×256）水平居中贴入原版256×256透明槽（偏移32,0），
  不拉伸，显示 Pause/Game Over/Severely Wounded/Mission Incomplete 等英文标题。
- 70 张 = 入包57 + 几何不兼容11 + 旧版 `1.00a` 备用名2（`help_08.v1.00a.png`、
  `help_09.v1.00a.png` 不被1.00b引用）。排除/适配详情见 `manifest.json` 的
  `pngExcludedIncompatible`、`pngAdapted`。
- 英文模式下 `title/title_logo.png` 尺寸不兼容而保留日文图；7张阶段logo、2张头像、
  `ascii/loading.png` 共11张保留原版。其余英文 UI PNG 可用。
- 美化 ON 时，英文兼容 PNG 的 `front/front00.png` 与 `loading/sig1280.png` 继续被保护，
  不覆盖作者美术；其他重合的英文图属于上面已排除的 12 张，所以当前没有新增冲突。
- 英文音乐评论文件必须以 `@bgm/th15_XX` 行开头（此前转换遗漏 `@` 造成启动时
  `Empty music comment catalog`）；空评论行用全角空格填充，因为原生读取器会把连续换行合并，
  导致固定 8 行记录错位报 `Invalid music comment line`。生成器现在内置这两项回读检查。
- 未解锁曲目的警告文字是原生 `TitleMusicRoom.cpp` 硬编码，不在 `musiccmt.txt`。
  English 模式现使用 thcrap `lang_en/stringdefs.js` 已有的五句
  `th10 Music Room spoiler 1..5` 英文译文；原生成器读取并校验这五句，写入 manifest 的
  `musicWarningEnglish`，原生使用去掉 `<c$...$>` 标记后的文字和原版的全角缩进。
- v1.0.9：English 模式符卡名映射激活（修复悬空else）；真机续关提示为英文。
- v1.0.10：对话原行可容纳时保留，不把两行合并；仅超宽行按单词折行，预算74个CP932字节。
  实际32px对话字体的advance=16px/单字节，运行时用真实字节数×16计算宽度，English气泡锚点右移350px。
- 已在 OnePlus Ace 3 真机用公开包验证 English 可进入、标题菜单可见、English+授权美化
  可同时启动；不表示完整通关、所有英文文字排版都已验证。

## 许可与署名

- thcrap 程序本身是 Unlicense；语言数据来自 Touhou Patch Center，其 FAQ 说明提交的
  原文/译文按 **Creative Commons Attribution-ShareAlike 4.0 International** 发布。
- 英文译文是 CC BY-SA 4.0 衍生数据：署名 Touhou Patch Center `lang_en` 贡献者，
  附许可链接、注明转换修改，英文译文同样按 CC BY-SA 4.0 共享。
- 许可全文：`localization/en/LICENSE-CC-BY-SA-4.0.txt`；包内 `NOTICE.txt` 也说明署名、
  来源、修改内容。原文游戏内容权利仍归 ZUN / 上海爱丽丝幻乐团。
