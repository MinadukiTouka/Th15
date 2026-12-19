# 简体中文差异包（TH15 1.00b）

数据来源：用户提供的
`E:\水無月桐花\游戏\東方project\(TH15) Touhou Kanjuden ~ Legacy of Lunatic Kingdom.zip`
中 `[th15]东方绀珠传/th15.sdb`。嵌入的 `Staff与汉化说明.txt` 署名：

- **喵玉汉化组 & THB学园（TBSGroup）**，2015-12-23，基于东方绀珠传日文原版；
- 负责人：囧仙；翻译、校对、改图、数据录入等完整名单见原始说明文件。
- SDB SHA-256：`048bdd1686bab1ac6bf666627f18e5b68eafee7c06b0053017740246cc22ac6d`。

`th15-port` 上游与汉化组无隶属关系；这里只把读者已持有的汉化覆盖数据适配为
Android 内置差异包，不声称获得翻译/美术的独占或开源授权。

| 文件 | 内容 |
| --- | --- |
| `manifest.json` | 104 项逐文件路径、长度、SHA-256，以及包 SHA；由生成脚本写出 |
| `../assets/i18n/th15_zh.zip` | 实际内置包，14,900,741 字节，SHA-256 `2d58cdf5…cc2340f` |
| `../../tools/build_i18n_pack.py` | 从 SDB 确定性生成包、字体映射表和名称字典 |
| `../../th15-port/android-host/generated/gbk_table.inc` | GBK 原始字节对 → Unicode 的 65536 项映射 |
| `../../th15-port/android-host/generated/zh_chars.inc` | 包内文字及编码回退实际需要的 1,604 个字形（含 ASCII/回退符） |
| `../../th15-port/android-host/generated/zh_spellmap.inc` | 134 个唯一键的 CP932→GBK 名称/错误/旧字面量表（原汉化译文优先） |

SDB 的 104 行全量保留：36 个 MSG、65 个 PNG、3 个 TXT；压缩前后与 SDB BLOB
逐字节核对为零差异。中文文本采用 GBK；`spellCard.txt` / `nonstd.txt` 原本是
UTF-8 JSON，生成器只取其键值的字符集与查找关系，原始文件也在包内保留。

复现：

```powershell
python tools\build_i18n_pack.py .build-tmp\th15-input\cn\th15.sdb `
  --pack localization\assets\i18n\th15_zh.zip `
  --manifest localization\zh\manifest.json `
  --generated-dir th15-port\android-host\generated
```

`th15.sdb` 由用户压缩包只读提取到工作区 `.build-tmp/`（忽略目录），不提交原始
zip、`th15.exe`、`th15c.exe` 或 SDB 本身。汉化包不是日文基底；APK 内没有
`th15.dat`、音乐或原版字体。
