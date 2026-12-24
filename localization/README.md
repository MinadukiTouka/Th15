# 内置语言差异包

方案与相邻 TH10 / TH095 一致：**日文基底 + 只含差异文件的附加语言包**。
运行时使用户自备的日文 `th15.dat` 为底，读取语言包覆盖，不修改原版归档，
也不会把日文基底打进公开 APK。

| 语言 | 包路径 | 状态 |
| --- | --- | --- |
| 日本語 | 无需包（1.00b 基底） | 默认 |
| 简体中文 | `assets/i18n/th15_zh.zip` | **已内置**，来自用户提供的喵玉汉化组 / THB学园汉化补丁 |
| English | `assets/i18n/th15_en.zip` | **v1.0.6 试验版已内置**：thcrap `lang_en` 文本 + 55 张兼容 PNG；限制见 `en/README.md` |

`assets/i18n/` 是 Android Gradle 的额外 assets 源目录。`zh/manifest.json`
记录生成包内 104 项的路径、原始长度和 SHA-256，以及包整体的 SHA-256。
`tools/build_i18n_pack.py` 是中文生成器；它只读用户压缩包提取出的 `th15.sdb`，
不会写回压缩包、相邻工程或 C 盘工具目录。英文试验包由
`tools/build_en_i18n_pack.py` 生成，`en/manifest.json` 记录 93 项、来源与排除的 12 张不兼容图/
1 张语义不完整菜单图。

## 运行时优先级

1. 日语：直接读 `th15.dat` 的原生资源。
2. 选了中文：启动器先把 APK 内置的 `th15_zh.zip` 做 SHA-256 校验，再原子释放到
   `<应用私有 files>/th15/patches/zh/`，写 `.complete` 标记。
3. 原生 `ApplicationState::read` 先查 `patches/zh/data/<资源>`；命中读差异文件，
   未命中回退日文基底。ANM 的嵌入纹理由宿主在预加载前按纹理名替换。
4. 失败不会静默落回日语：启动器显示准备失败，原生初始化也检查 `.complete`。

## 当前限制

- 用户提供的原始 zip 没有英文，已逐项核对。v1.0.2 的试验英文包来自用户同意使用的
  Touhou Patch Center `thcrap lang_en`（CC BY-SA 4.0），不是官方英文版；
  当前只覆盖文字与兼容 PNG，详见 `en/README.md`。
- 中文差异包 65 张 PNG 中，49 组（含启动图、标题画面、结局等）与嵌入纹理的
  名称/尺寸拆分兼容，会在运行时覆盖；7 张 `front/logo/st0[1-7]logo.png`
  的原 ANM 图集布局不是简单横向条带，目前安全跳过并保留日文基底图。
- `help_01..09.png` 由 `ApplicationState::read` 直接覆盖；36 个 `.msg` 的
  GBK 文本、`musiccmt.txt` 音乐评论及 `spellCard.txt`/`nonstd.txt` 加旧字面量回退的
  **134 个唯一键**名称映射已接入中文解码/字体/查找路径。
- 这是从原 Windows 汉化补丁提取的差异数据适配到 C++ 重写，并非原汉化启动器。
  中文美术的版权/翻译署名归原作者；原汉化包没有单独的开源许可文本，
  此包只按用户要求内置到其个人移植，公开发布前请确认再分发范围。
