# English 差异包槽位（素材缺失）

用户提到 TH15 压缩包含中/日/英三版，但 2026-12-19 实际核对压缩包内全部
26 个条目后：

- `(TH15) Touhou Kanjuden ~ Legacy of Lunatic Kingdom/` 是日文原版 1.00b；
- `[th15]东方绀珠传/` 是同一日文基底 + 喵玉汉化组的 `th15c.exe` / `th15.sdb`；
- 没有英文 `th15.dat`、英文可执行文件、`th15_en.dat` 或其他英文资源归档；
- 顶层的 `story_e/extra_story+characters.txt` 只是英文附加文档，不是游戏内文本。

所以这里**没有** `th15_en.zip`、没有占位假译文，也不把日文包改名成英文包。
用户已确认当前只做日文与中文、英文等日后版本补齐；语言对话框当前只列真实可用的
日本語 / 简体中文，不会显示一个不可选的 English。

将来收到真正的英文版后：

1. 核对英文版的版本与文件来源，按日文基底逐文件比较；
2. 把相同文件剔除，将不同的文件做成 `localization/assets/i18n/th15_en.zip`；
3. 在 `PatchInstaller.expectedDigest("en")` 写入审核后的 SHA-256；
4. 将英文文本/纹理映射到相同的 overlay 接口，构建后验证三语切换和回退。

`app/build.gradle.kts` 已根据 `localization/assets/i18n/th15_en.zip` 是否存在
生成 `BuildConfig.I18N_EN_AVAILABLE`；在包出现且审核前该项为 `false`。
