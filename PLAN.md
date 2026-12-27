# TH15 Android 移植计划

## v1.2.0 硬件键映射 + 屏幕触屏按键 + 菜单键移植菜单（2026-12-27，GitHub Release已发布/Latest）

- [x] 查看TH08：触屏Esc按住≥600ms松手触发移植菜单、暂停dim菜单；touch.rs/touchedit.rs有触屏布局控件/拖动/大小/透明度/显隐/重置；手柄布局固定。
- [x] 入口最终按用户反馈：单按≡菜单键开菜单，物理Android MENU可开合；Esc/圆形Esc只发Esc，取消所有长按触发（实测长按不稳定）。
- [x] 菜单UI按TH08源码：portmenu.rs用egui0.37 `Visuals::dark()`默认（gray27不透明窗口/60描边/6pt圆角/18pt标题/13pt正文、内容宽gray50按钮）；不用AlertDialog、不是粉色主题。粉色只是TH08触屏圆钮色。
- [x] HardwareKeys：10动作实体键一对一映射、捕获/冲突替换/清除/持久化；未映射键走原路径。
- [x] 保留上述误读时做的硬件键映射为新功能；触屏按键按用户最新TH10定稿同步：总开关默认false且仅移植菜单能开，六控件Z/B/Shift/摇杆/Enter/跳过，默认显示前四个；摇杆30%死区/八向/无文字；独立触屏mask；拖动/缩放/透明度/显隐/重置编辑器；两路mask分别原子注入。
- [x] native atomic硬件动作并进held；菜单激活暂停step/audio并清计时，失焦/后台清held防卡键。
- [x] UiText六语言保留硬件键文案并加触屏按键菜单/编辑器文案；最终版javac独立检查exit0；默认版本保持1.2.0/10200。
- [x] 多次同版本迭代替换旧build。最新（TH10同步）公开包hash ed66dfa2…、full hash bf8b3693…，v1/v2签名通过，详见docs/26；docs24/25哈希仅历史。
- [x] 菜单已按TH08/egui-dark重写并上机一次(cf63…)。用户最新要求在TH10定稿基础上同步触屏控件并改选中框颜色；已复制六控件/摇杆/本地化标签，所有选中控件统一标题色#FFF6D9（不是只Z）。
- [x] 最终TH10同步版full bf8b3693…已于13:55:54 install -r上OnePlus保留数据；13:56只读截图用户测试中的编辑器选中B，六控件/摇杆可见，B边框实际像素RGB255,246,217=#FFF6D9；源码对所有选中统一该色。未推GitHub/Release。
- [x] 用户追加“同时启用两种操纵方案”：TouchButtons新增`touch_buttons_both_schemes`默认false；开启屏幕按键且该项关时原生`legacy_touch_enabled=false`屏蔽触摸事件/TouchController输出（固定Esc仍脉冲），手动开启才两套共存。JNI/Java/六语言说明完成；最终公开hash c8476b68…、full 36658f8c…，full于14:13:34 install -r上手机；实机截图默认关。
- [x] 追加Z自动射击规则：仅总开关开+两方案共存开+Z键visible时，Java下发`nativeSetTouchAutoFireEnabled(false)`；原生只将`gestures.controls`的shoot置false，保留移动/双指Focus/屏幕Z及键鼠硬件输入。Z显隐/重置/总开关/共存切换即时push；六语言说明更新。javac/clang/宿主TouchController测试通过（无自动射击时仍motion+Focus，Shot位false）。最新公开hash 44c8116e…、full 78259ad1…，构建后设备离线待安装。
- [x] 16:48:32最终full 78259ad1…已install -r上OnePlus保数据（用户要求只安装自测）；本轮未启动/代测。
- [x] GitHub发布：main+tag v1.2.0→a606da6；正式Release v1.2.0（Latest）只上传公开APK123,426,839B/sha44c8116e…与93B SHA256SUMS；full不上传。见docs/29。
- [x] 每面末尾内存回收源码：旧面previous析构后统一清resource_cache、死动画池/退休bank、渲染scratch、停止的旧BGM缓存，敌机/弹幕组缩容；Android mallopt(M_PURGE) 尽力归还堆页；未构建。

## v1.1.1 高刷新率固定60Hz修复（2026-12-27，公开包已构建）

- [x] 确认根因：旧累加器强制每vsync至少1 tick，面板未切60Hz时120Hz→120tick/s等。
- [x] 改有符号相位累加器允许0 tick；无tick不step/不绘制不swap，保留余量；单回调最多4。
- [x] 仿真59.94–360Hz及随机抖动长期60tick/s；TH10非负累加器在144Hz会72tick/s未采用。
- [x] 默认版本1.1.1/10101，构建公开包123,404,346B SHA-256 18a07e...；同步SHA256SUMS。
- [ ] 当前无adb设备；待装到高刷新率问题手机真机复验。未构建full、未推GitHub。

## v1.1.0 公开包已构建并装到荣耀 JDY-AN00（2026-12-24）

- [x] Gradle/NDK构建公开包 `dist/th15-1.1.0-android-apk.apk`，实际versionCode10100，v1+v2签名通过。
- [x] 首次安装后发现Launcher继承游戏横屏；Manifest锁Launcher竖屏，重建安装确认恢复。
- [x] 荣耀公有目录 `/sdcard/我的文件/th15.dat`、`thbgm.dat` 推送，设备SHA-256与本地一致。
- [x] 中文启动器/已导入数据可见；进入日文原版标题和实机，日志34样本中位60.3fps/无fatal。
- [x] 最终包（去掉测试报告工具）：123,404,354B，SHA-256 `a9f0eff9bfc22bfa8c6d534f1662315f6872b48ef61806582c7c443d8b3ad0d8`；真机中文+美化实机60.3fps、日志0条perf。
- [ ] 六套界面语言逐项切换/跟随系统/持久化、长文案和运行时优化同场景A/B仍待后续验证。

## v1.1.0 启动器六语言（另含跟随系统，源码已做；按要求不构建）

- [x] 参考 TH10：UiText 六套语言 + 常驻 🌐 Language + 跟随系统（共七选项）+ recreate 持久化；独立游戏内语言对话框。
- [x] 源码静态检查、文档/版本默认值1.1.0(11000)；未运行 Gradle/NDK、未生成APK、未装手机。
- [x] **用户否定可切换30fps与后台等待方案，已全部回滚**（设置/JNI/UiText/ApplicationState/AndroidMain）。
- [x] 重新调查后实现两个不改60fps画面的运行时候选：预分批三角形可合并；commit只清扫黑边。
- [x] 数学等价候选C：舞台可见性每实例3次4x4乘法改为预计算VPS+平移行线性组合（约336→24 FLOPs）。
- [ ] 下次构建后A/B验证gl_draws/state切换/清屏带宽与温度电量；若无可测收益则撤回，不夸大。
- [ ] 下次获准构建后：编译→六套界面语言与跟随系统真机切换→回归。

## v1.0.10 英文真实字宽修正（2026-12-24，本地公开包已上手机）

- [x] 截图确认v1.0.9把原本32+34字符两行误并为67字符；实际对话字体32px、advance16px/字节。
- [x] 折行保留已适配行，仅超宽行按CP932编码字节≤74重排；全部1355组仍两行内。
- [x] English state.width按text字节数×16，锚点右移350px，容纳最长74字节1184px文本+16px气泡。
- [x] v1.0.10/10010构建并安装OnePlus；待用户继续从同一对话手测画面确认。

## v1.0.9 英文符卡名/续关/折行（2026-12-24，真机续关提示已验证）

- [x] FontDevice 英文分支悬空 else 修正，60 个符卡名映射实际启用。
- [x] title_item00 合成回原版主菜单 + thcrap 英文续关/Yes/No/Save 提示；pause_title 居中适配。
- [x] 对话转换按词折到≤74列、每框≤2行；英文气泡宽度上限864（+16=880）。
- [x] v1.0.9 公开包安装 OnePlus：PlayerSelect 续关提示已英文、主菜单正常、60fps；符卡/长对话待用户继续手测。

## v1.0.7 English 未解锁音乐警告（2026-12-24，本地公开包真机已验证）

- [x] 核实 thcrap `lang_en/stringdefs.js` 已有 `th10 Music Room spoiler 1..5`，采用官方五句。
- [x] English 模式改用英文8行数组（保留全角缩进），其他语言不变；生成器读回校验并写 manifest。
- [x] 公开包v1.0.7安装到OnePlus，English+美化ON的Music Room No.4警告全部英文、60fps；未发布。

## v1.0.6 English 真机修复（2026-12-24，本地公开包已上手机，未发布）

- [x] 补回 musiccmt.txt 的 `@bgm/` 条目标记，避免 Empty music comment catalog。
- [x] 空评论用全角空格，增加同类 C++ 的解析模拟，避免 Invalid music comment line。
- [x] 排除 thcrap 语义不完整的 title_item00.png（不属于12张几何不兼容），回退原版英文主菜单图。
- [x] v1.0.6公开包安装手机验证English beauty ON/OFF标题菜单可见、约60fps；未推送/未Release。

## v1.0.3 导入修复（2026-12-24，本地公开包已上手机手测，未发布）

- [x] 修正 THBGM_SHA256 65位手抄错误为真实64位 SHA-256。
- [x] 公开包 refresh 不再因待释放 msgothic.ttc 误报缺少 th15.dat；保留开始前释放流程。
- [x] 构建公开包1.0.3并安装到 OnePlus；Alarms 放 th15.dat/thbgm.dat，两文件导入成功并进入游戏。
- [ ] 等手机确认后再提交/发布/回复 Issue；本轮不推远端、不发 Release、不评论。

## v1.0.2 English 试验包（2026-12-23，本地构建未发布）

- [x] 从 thcrap `lang_en` 转换 36 个 MSG：1355 个对话组，省略16行伪ruby，压平319行富文本标签。
- [x] 60 个英文符卡名、17 曲英文标题/评论；`en_spellmap.inc`、`musiccmt.txt`。
- [x] 56 张兼容 PNG 入包，排除12张尺寸/图集不兼容、2张仅1.00a的备用名。
- [x] 保持原语言下拉：加入英文包与 SHA-256 后自动出现 English；CC BY-SA4.0 许可与 NOTICE。
- [x] 公开与 full 构建、静态校验完成；无在线设备，未安装、未真机/截图验证。未发 Release/评论。

## v1.0.1（2026-12-23，已构建）

- [x] 导入兼容：旧 `identify` 只认显示名；现在同时用文档 SIZE / AssetFileDescriptor 长度识别，
  最终仍校验精确大小与 SHA-256。DLsite 官方 th15.dat 的 MD5 与本地原档一致，原白名单无需改。
- [x] 美化覆盖：美化 ON 时跳过中文差异包对 `loading/sig1280.png`、`front/front00.png` 的
  覆盖，恢复作者加载图和右侧面板。118 个已改像素纹理中仅这两张与中文 PNG 重叠。
- [x] 版本 `1.0.1` / versionCode `10001`；公开包与 full 构建、签名、静态校验完成。
- [ ] 真机：当时 adb 无连接设备，1.0.1 未安装、未真机重放导入或截图右侧美化。

## v1.0.0 正式版（用户已放行，已实施并构建）

> 2026-12-20 用户先要求记录 v1.0.0 改动、等确认再构建；随后确认“改，然后可以做 v1.0.0 了”。
> 已完成以下实施与构建，当前版本为 `1.0.0` / versionCode `10000`。

- [x] **启动器增加导入按钮**：使用 Android 系统文件选择器导入自备原版数据；不再以 adb 命令
  作为面向玩家的安装方法。一个“导入游戏数据”入口，支持一次多选/分开导入 `th15.dat` /
  `thbgm.dat`、流式 SHA-256 与大小校验、原子复制到应用私有数据目录、错误提示；
  `GameDataInstaller.java` + `LauncherActivity.onActivityResult`。
- [x] **公开包内置授权美化素材**：用户已向作者封獣ぬえちゃん取得公开分发授权，条件为保留
  `bilibili@封獣ぬえちゃん` 署名和转载说明（类似 MIT 署名）；`v1.0.0` 的公开包应包含
  美化归档且开关可用。`v1.0.0` 公开 APK 已实际包含 `assets/beautification/th15.dat`。
  历史 `v0.2.4` APK 未含该归档，不重新构建旧版。
- [x] 公开 README 与 Release 说明按新事实同步。
- [x] 版本：`1.0.0` 正式版，versionCode `10000`；历史遗留 bug 修复见下。
- [x] 修复灵梦 Bomb 检查点写入：`BombCheckpointFile.cpp` 的 Reimu 分支把 `tree(aura)`
  改为 `tree(aura_handle)`，使用检查点池克隆句柄；修复最终关击破时若 Bomb 生效会报
  `Checkpoint animation tree is unavailable` 并退回启动器的问题。
- [x] 静态核对公开包/full 内容、签名、对齐；full 安装 OnePlus；启动器新按钮可打开
  Android 系统文件选择器。公开包不含原版基底，按规则不安装到手机；未做完整导入/最终关实测。
- 术语固定：无额外后缀的叫**公开包**；仅自用 full 带 `-full`，不使用其他错误称呼。
- 测试口径：用户确认现有功能（含 BGM/音效、全关卡、长时间稳定性）已经通过测试；只需说明
  可能还有未探出的 bug，不把已测试项列成“尚待验证”。
- `msgothic.ttc` 总是内置进 APK，玩家无需准备；仅从源码重建时，未入库的字体文件需在构建机
  本地准备一次。公开说明不得写成“用户必须自备字体”。

> 2026-12-19 进度：M0 调研/骨架、M1 首次 APK 构建已完成；按用户后续要求已从 zip
> 接入原版程序图标并内置中文差异包（`0.2.0` 已构建/静态核对）。用户确认本阶段
> **只做日文与简体中文**，英文日后有版本再补；UI 仅列出当前可用语言。
> 中文运行态与真机测试暂缓，用户要求不要使用 adb；M4 美化包仍等用户提供。

## M0 · 调研与工作区骨架（本次）

- 只读盘点相邻工程和 C 盘工具；确认可复用的 Android 宿主模板。
- 固定并导入经过核验的 TH15 上游基线；确认许可证与来源。
- 搭好 `docs/ tools/ scripts/ th15-port/ third_party/ game-data/ beautification/ dist/ secrets/`。
- 启动页包含数据状态、开始按钮与待用的“启用第三方美化包”开关。
- 进行首次 arm64-v8a 交叉编译与 APK 打包；如实记录结果，不把编译通过说成真机可玩。

## M1 · 第一张 Android 安装包

- 解决首次编译/打包中的实际错误；保留失败与修复摘要。
- 验证 APK 包名、版本、ABI、签名、原生 `.so` 与 assets 不含原版数据。
- 在没有 `th15.dat` 时验证启动器可用；开关显示为“未安装、不可启用”。
- 若连接设备可用，仅安装本项目自己的 `com.zun.th15` 做无数据启动器冒烟，不覆盖其他包。

## M2 · 数据与核心运行

- 取得用户自备合法 TH15 1.00b 数据后，验证 `th15.dat`、可选 `thbgm.dat`、
  `msgothic.ttc` 的路径、读取、首次字体烘焙/缓存与启动画面。
- 用真机日志定位启动失败，优先保持 `game/` 数值逻辑不动。
- 暂不把“Switch 成功”写成“Android 通关”；要分别记录标题、进关、存档、回放。

## M3 · Android 交互与生命周期

- 校准触屏（操作方案已改为复用 TH10）：移动、按住射击、双指低速、
  惯用手侧黑边 Bomb、菜单点按/侧滑、左右手 Esc 浮层、Back、作弊移动开关。
- 校验前台/后台、锁屏恢复、音频暂停、手柄（如有）、90/120 Hz 屏幕。
- 检查内存、发热、掉帧、字体首次烘焙耗时。

## M4 · 第三方美化包（等用户提供）

- 先验包格式、来源、版本、许可、是否针对原版 Windows 或本重写。
- 按实际格式实现 APK 内置与原生加载；开关默认关闭，关闭必须走未美化路径。
- 校验存档/回放兼容，留下开启/关闭的启动页与游戏内截图。
- 在未收到并验证前，不伪造包、素材或“已启用”状态。

## M5 · 发布整理

- 决定并补齐新增 Android 代码的许可；复核 LoadingOverlay 等基线来源的许可。
- 公共 `-full` 数据隔离、发布前素材清单检查、版本号/签名、真机回归记录。
