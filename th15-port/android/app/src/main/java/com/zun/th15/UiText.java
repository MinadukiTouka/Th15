package com.zun.th15;

/**
 * Launcher-only text, following the TH10 launcher's six-language layout
 * plus the independent "follow system" choice.
 * The in-game language is independent: this class never changes game text.
 * The language entry itself is always "🌐 Language" so it is findable even
 * when the current interface is unreadable to the player.
 */
final class UiText {
    final String appSubtitle, uiLanguageTitle, uiLanguageAuto, cancel;
    final String play, importData, recheck;
    final String handedLeft, handedRight, handedCard;
    final String cheatOn, cheatOff, cheatCard;
    final String beautify;
    final String inGameCard, inGameTitle;
    final String[] inGameOptions;
    final String statusFound, statusBundled, statusMissing;
    final String dataDirLabel, bgmLabel, bgmPresent, bgmMissing;
    final String pendingLabel, bundledHint;
    final String chooserTitle, noFilePicker, noFilesSelected, identifying, invalidSelection;
    final String importingName, importingPercent, importedLabel, importFailedPrefix;
    final String preparingBeautify, beautifyFailedPrefix;
    final String preparingLanguage, languageReady, languageFailedPrefix;
    final String unpackingBundled, bundledReady, unpackFailedPrefix, unpackProgress;
    final String cannotCreateFormat, cannotReplaceFormat, cannotRenameFormat;
    final String siteLabel;
    final String portMenuTitle, resumeGame, hardwareMenu, hardwareTitle, hardwareHelp;
    final String capturePrompt, unboundKey, clearBindings;
    final String[] hardwareActions;

    private UiText(Builder b) {
        appSubtitle = b.appSubtitle;
        uiLanguageTitle = b.uiLanguageTitle;
        uiLanguageAuto = b.uiLanguageAuto;
        cancel = b.cancel;
        play = b.play;
        importData = b.importData;
        recheck = b.recheck;
        handedLeft = b.handedLeft;
        handedRight = b.handedRight;
        handedCard = b.handedCard;
        cheatOn = b.cheatOn;
        cheatOff = b.cheatOff;
        cheatCard = b.cheatCard;
        beautify = b.beautify;
        inGameCard = b.inGameCard;
        inGameTitle = b.inGameTitle;
        inGameOptions = b.inGameOptions;
        statusFound = b.statusFound;
        statusBundled = b.statusBundled;
        statusMissing = b.statusMissing;
        dataDirLabel = b.dataDirLabel;
        bgmLabel = b.bgmLabel;
        bgmPresent = b.bgmPresent;
        bgmMissing = b.bgmMissing;
        pendingLabel = b.pendingLabel;
        bundledHint = b.bundledHint;
        chooserTitle = b.chooserTitle;
        noFilePicker = b.noFilePicker;
        noFilesSelected = b.noFilesSelected;
        identifying = b.identifying;
        invalidSelection = b.invalidSelection;
        importingName = b.importingName;
        importingPercent = b.importingPercent;
        importedLabel = b.importedLabel;
        importFailedPrefix = b.importFailedPrefix;
        preparingBeautify = b.preparingBeautify;
        beautifyFailedPrefix = b.beautifyFailedPrefix;
        preparingLanguage = b.preparingLanguage;
        languageReady = b.languageReady;
        languageFailedPrefix = b.languageFailedPrefix;
        unpackingBundled = b.unpackingBundled;
        bundledReady = b.bundledReady;
        unpackFailedPrefix = b.unpackFailedPrefix;
        unpackProgress = b.unpackProgress;
        cannotCreateFormat = b.cannotCreateFormat;
        cannotReplaceFormat = b.cannotReplaceFormat;
        cannotRenameFormat = b.cannotRenameFormat;
        siteLabel = b.siteLabel;
        portMenuTitle = b.portMenuTitle;
        resumeGame = b.resumeGame;
        hardwareMenu = b.hardwareMenu;
        hardwareTitle = b.hardwareTitle;
        hardwareHelp = b.hardwareHelp;
        capturePrompt = b.capturePrompt;
        unboundKey = b.unboundKey;
        clearBindings = b.clearBindings;
        hardwareActions = b.hardwareActions;
    }

    private static final class Builder {
        String appSubtitle, uiLanguageTitle, uiLanguageAuto, cancel;
        String play, importData, recheck;
        String handedLeft, handedRight, handedCard;
        String cheatOn, cheatOff, cheatCard;
        String beautify;
        String inGameCard, inGameTitle;
        String[] inGameOptions;
        String statusFound, statusBundled, statusMissing;
        String dataDirLabel, bgmLabel, bgmPresent, bgmMissing;
        String pendingLabel, bundledHint;
        String chooserTitle, noFilePicker, noFilesSelected, identifying, invalidSelection;
        String importingName, importingPercent, importedLabel, importFailedPrefix;
        String preparingBeautify, beautifyFailedPrefix;
        String preparingLanguage, languageReady, languageFailedPrefix;
        String unpackingBundled, bundledReady, unpackFailedPrefix, unpackProgress;
        String cannotCreateFormat, cannotReplaceFormat, cannotRenameFormat;
        String siteLabel;
        String portMenuTitle, resumeGame, hardwareMenu, hardwareTitle, hardwareHelp;
        String capturePrompt, unboundKey, clearBindings;
        String[] hardwareActions;
        Builder app(String s) { appSubtitle = s; return this; }
        Builder ui(String title, String auto, String cancelText) {
            uiLanguageTitle = title; uiLanguageAuto = auto; cancel = cancelText; return this;
        }
        Builder actions(String playText, String importText, String recheckText) {
            play = playText; importData = importText; recheck = recheckText; return this;
        }
        Builder handed(String left, String right, String card) {
            handedLeft = left; handedRight = right; handedCard = card; return this;
        }
        Builder cheat(String on, String off, String card) {
            cheatOn = on; cheatOff = off; cheatCard = card; return this;
        }
        Builder beautify(String s) { beautify = s; return this; }
        Builder inGame(String card, String title, String... options) {
            inGameCard = card; inGameTitle = title; inGameOptions = options; return this;
        }
        Builder status(String found, String bundled, String missing) {
            statusFound = found; statusBundled = bundled; statusMissing = missing; return this;
        }
        Builder detail(String data, String bgm, String present, String missing) {
            dataDirLabel = data; bgmLabel = bgm; bgmPresent = present; bgmMissing = missing; return this;
        }
        Builder misc(String pending, String bundled) {
            pendingLabel = pending; bundledHint = bundled; return this;
        }
        Builder picker(String chooser, String noPicker, String noFiles, String scanning, String invalid) {
            chooserTitle = chooser; noFilePicker = noPicker; noFilesSelected = noFiles;
            identifying = scanning; invalidSelection = invalid; return this;
        }
        Builder importing(String name, String percent, String imported, String failed) {
            importingName = name; importingPercent = percent; importedLabel = imported;
            importFailedPrefix = failed; return this;
        }
        Builder packing(String preparingBeauty, String beautyFailed, String preparingLang,
                        String langReady, String langFailed) {
            preparingBeautify = preparingBeauty; beautifyFailedPrefix = beautyFailed;
            preparingLanguage = preparingLang; languageReady = langReady;
            languageFailedPrefix = langFailed; return this;
        }
        Builder unpacking(String running, String ready, String failed, String progress,
                          String cannotCreate, String cannotReplace, String cannotRename) {
            unpackingBundled = running; bundledReady = ready; unpackFailedPrefix = failed;
            unpackProgress = progress; cannotCreateFormat = cannotCreate;
            cannotReplaceFormat = cannotReplace; cannotRenameFormat = cannotRename; return this;
        }
        Builder site(String s) { siteLabel = s; return this; }
        Builder portMenu(String title, String resume, String menu, String hardwareTitleText,
                         String help, String capture, String unbound, String clear,
                         String... actions) {
            portMenuTitle = title; resumeGame = resume; hardwareMenu = menu;
            hardwareTitle = hardwareTitleText; hardwareHelp = help;
            capturePrompt = capture; unboundKey = unbound; clearBindings = clear;
            hardwareActions = actions; return this;
        }
        UiText build() { return new UiText(this); }
    }

    static UiText forCode(String code) {
        switch (code) {
            case "ja": return JA;
            case "en": return EN;
            case "ru": return RU;
            case "es": return ES;
            case "pt": return PT;
            default: return ZH;
        }
    }

    static final UiText ZH = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  Android 移植 · 原版 1.00b")
            .ui("界面语言", "跟随系统", "取消")
            .actions("开始游戏", "导入游戏数据", "重新检查游戏数据")
            .handed("左手", "右手", "触屏惯用手：%s（Esc %s / Bomb %s）")
            .cheat("开启（自机不限速）", "关闭（原版速度）", "作弊移动：%s")
            .beautify("启用第三方美化包 bilibili@封獣ぬえちゃん")
            .inGame("游戏内语言", "游戏内语言",
                    "日本語（原版）", "English（社区英文包）", "简体中文（汉化版）")
            .status("已找到 th15.dat", "APK 内置数据待释放", "缺少 th15.dat（原版 1.00b）")
            .detail("数据目录：", "thbgm.dat：", "有（可播放 BGM）", "未放（游戏无声运行）")
            .misc("待释放：", "点「开始游戏」会先把 APK 内置数据释放到应用目录。")
            .picker("选择 th15.dat 和 thbgm.dat", "系统没有可用的文件选择器",
                    "没有选择游戏数据文件", "正在识别所选游戏数据…",
                    "请选择 th15.dat 和/或 thbgm.dat")
            .importing("正在导入 %s…", "正在导入 %s：%d%%", "已导入：", "导入失败：")
            .packing("正在释放内置美化包…", "美化包准备失败：",
                    "正在准备内置语言差异包…", "语言差异包已就绪", "语言差异包准备失败：")
            .unpacking("正在释放内置数据…", "内置数据已释放", "释放失败：",
                    "释放 %s：%d%%", "无法创建 %s", "无法替换 %s", "无法重命名 %s")
            .site("官网")
            .portMenu("移植菜单", "继续游戏", "实体按键映射…", "实体按键映射",
                    "选择一个动作，然后按下要绑定的实体按键。映射保存在本机，重启游戏后仍有效。",
                    "请按下要绑定到「%s」的实体按键", "未绑定", "清除全部映射",
                    "射击", "Bomb（灵击）", "低速（Focus）", "暂停／返回",
                    "上", "下", "左", "右", "确认（Enter）", "跳过对话（Ctrl）")
            .build();

    static final UiText EN = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  Android port · original 1.00b")
            .ui("Launcher language", "Follow system", "Cancel")
            .actions("Start game", "Import game data", "Check game data again")
            .handed("left", "right", "Touch handedness: %s (Esc %s / Bomb %s)")
            .cheat("on (no speed limit)", "off (original speed)", "Cheat movement: %s")
            .beautify("Enable third-party beautification pack bilibili@封獣ぬえちゃん")
            .inGame("In-game language", "In-game language",
                    "Japanese (original)", "English (community patch)", "Simplified Chinese (fan patch)")
            .status("th15.dat found", "APK bundled data awaiting extraction",
                    "Missing th15.dat (original 1.00b)")
            .detail("Data folder: ", "thbgm.dat: ", "present (BGM available)",
                    "missing (the game runs without music)")
            .misc("Pending extraction: ",
                    "Tap Start game to extract the data bundled in this APK into the app folder first.")
            .picker("Choose th15.dat and thbgm.dat", "No usable file picker on this system",
                    "No game data files selected", "Identifying the selected game data…",
                    "Choose th15.dat and/or thbgm.dat")
            .importing("Importing %s…", "Importing %s: %d%%", "Imported: ", "Import failed: ")
            .packing("Preparing bundled beautification pack…", "Beautification pack preparation failed: ",
                    "Preparing bundled language diff pack…", "Language diff pack ready",
                    "Language diff pack preparation failed: ")
            .unpacking("Extracting bundled data…", "Bundled data extracted", "Extraction failed: ",
                    "Extracting %s: %d%%", "Unable to create %s", "Unable to replace %s",
                    "Unable to rename %s")
            .site("Official site")
            .portMenu("Port menu", "Resume game", "Hardware button mappings…", "Hardware button mappings",
                    "Choose an action, then press the physical button to assign to it. Mappings are saved on this device and persist across restarts.",
                    "Press the physical button to bind to “%s”", "Unbound", "Clear all mappings",
                    "Shot", "Bomb", "Focus", "Pause / Back",
                    "Up", "Down", "Left", "Right", "Confirm (Enter)", "Skip dialogue (Ctrl)")
            .build();

    static final UiText JA = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  Android 移植 · オリジナル 1.00b")
            .ui("ランチャー言語", "システムに従う", "キャンセル")
            .actions("ゲーム開始", "ゲームデータをインポート", "ゲームデータを再確認")
            .handed("左", "右", "タッチの利き手：%s（Esc %s / ボム %s）")
            .cheat("オン（速度制限なし）", "オフ（原作どおり）", "チート移動：%s")
            .beautify("サードパーティ美化パックを有効にする bilibili@封獣ぬえちゃん")
            .inGame("ゲーム内言語", "ゲーム内言語",
                    "日本語（オリジナル）", "English（コミュニティ英語版）",
                    "簡体字中国語（中国語化版）")
            .status("th15.dat を検出しました", "APK 内蔵データを展開待ち",
                    "th15.dat（オリジナル 1.00b）がありません")
            .detail("データフォルダ：", "thbgm.dat：", "あり（BGM 再生可）",
                    "なし（BGM なしで動作）")
            .misc("展開待ち：",
                    "「ゲーム開始」を押すと、APK 内蔵データを先にアプリ領域へ展開します。")
            .picker("th15.dat と thbgm.dat を選択", "利用できるファイル選択画面がありません",
                    "ゲームデータが選択されていません", "選択したゲームデータを確認中…",
                    "th15.dat と thbgm.dat のどちらかまたは両方を選択してください")
            .importing("%s をインポート中…", "%s をインポート中：%d%%",
                    "インポート完了：", "インポート失敗：")
            .packing("内蔵美化パックを展開中…", "美化パックの準備に失敗：",
                    "内蔵の言語差分パックを準備中…", "言語差分パックの準備完了",
                    "言語差分パックの準備に失敗：")
            .unpacking("内蔵データを展開中…", "内蔵データを展開しました", "展開に失敗：",
                    "%s を展開中：%d%%", "%s を作成できません", "%s を置き換えできません",
                    "%s の名前を変更できません")
            .site("公式サイト")
            .portMenu("移植版メニュー", "ゲームに戻る", "実機ボタンの割り当て…", "実機ボタンの割り当て",
                    "割り当てる操作を選び、その操作に設定したい実機ボタンを押してください。設定はこの端末に保存され、再起動後も有効です。",
                    "「%s」に割り当てる実機ボタンを押してください", "未設定", "すべての割り当てを解除",
                    "ショット", "ボム", "低速（フォーカス）", "ポーズ／戻る",
                    "上", "下", "左", "右", "決定（Enter）", "会話スキップ（Ctrl）")
            .build();

    static final UiText RU = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  порт для Android · оригинал 1.00b")
            .ui("Язык лаунчера", "Как в системе", "Отмена")
            .actions("Начать игру", "Импортировать данные игры", "Проверить данные снова")
            .handed("левая", "правая", "Ведущая рука: %s (Esc %s / бомба %s)")
            .cheat("вкл. (без ограничения скорости)", "выкл. (как в оригинале)", "Чит-движение: %s")
            .beautify("Включить сторонний набор оформления bilibili@封獣ぬえちゃん")
            .inGame("Язык игры", "Язык игры",
                    "日本語 (оригинал)", "English (перевод сообщества)",
                    "简体中文 (фанатский перевод)")
            .status("th15.dat найден", "Встроенные данные APK ожидают распаковки",
                    "Нет th15.dat (оригинал 1.00b)")
            .detail("Папка данных: ", "thbgm.dat: ", "есть (музыка доступна)",
                    "нет (игра без музыки)")
            .misc("Ожидают распаковки: ",
                    "Нажмите «Начать игру», чтобы сначала распаковать встроенные в APK "
                            + "данные в папку приложения.")
            .picker("Выберите th15.dat и thbgm.dat", "В системе нет файлового менеджера",
                    "Файлы данных игры не выбраны", "Определение выбранных данных игры…",
                    "Выберите th15.dat и/или thbgm.dat")
            .importing("Импорт %s…", "Импорт %s: %d%%", "Импортировано: ", "Ошибка импорта: ")
            .packing("Подготовка встроенного набора оформления…",
                    "Ошибка набора оформления: ", "Подготовка встроенного языкового пакета…",
                    "Языковой пакет готов", "Ошибка языкового пакета: ")
            .unpacking("Распаковка встроенных данных…", "Встроенные данные распакованы",
                    "Ошибка распаковки: ", "Распаковка %s: %d%%",
                    "Не удалось создать %s", "Не удалось заменить %s",
                    "Не удалось переименовать %s")
            .site("Официальный сайт")
            .portMenu("Меню порта", "Продолжить игру", "Назначение физических кнопок…",
                    "Назначение физических кнопок",
                    "Выберите действие, затем нажмите физическую кнопку для назначения. Назначения сохраняются на этом устройстве после перезапуска.",
                    "Нажмите физическую кнопку для действия «%s»", "Не назначено", "Сбросить все назначения",
                    "Выстрел", "Бомба", "Фокус", "Пауза / Назад",
                    "Вверх", "Вниз", "Влево", "Вправо", "Подтвердить (Enter)",
                    "Пропуск диалога (Ctrl)")
            .build();

    static final UiText ES = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  port para Android · original 1.00b")
            .ui("Idioma del lanzador", "Según el sistema", "Cancelar")
            .actions("Iniciar juego", "Importar datos del juego", "Comprobar datos de nuevo")
            .handed("izquierda", "derecha", "Mano táctil: %s (Esc %s / bomba %s)")
            .cheat("activado (sin límite de velocidad)", "desactivado (velocidad original)",
                    "Movimiento trampa: %s")
            .beautify("Activar el paquete de mejora de terceros bilibili@封獣ぬえちゃん")
            .inGame("Idioma del juego", "Idioma del juego",
                    "日本語 (original)", "English (traducción comunitaria)",
                    "简体中文 (parche de fans)")
            .status("th15.dat encontrado", "Datos incluidos en el APK pendientes de extracción",
                    "Falta th15.dat (original 1.00b)")
            .detail("Carpeta de datos: ", "thbgm.dat: ", "presente (música disponible)",
                    "ausente (el juego funciona sin música)")
            .misc("Pendiente de extraer: ",
                    "Pulsa Iniciar juego para extraer primero los datos incluidos en el APK "
                            + "a la carpeta de la aplicación.")
            .picker("Elige th15.dat y thbgm.dat", "No hay un selector de archivos utilizable",
                    "No se han seleccionado datos del juego", "Identificando los datos seleccionados…",
                    "Elige th15.dat y/o thbgm.dat")
            .importing("Importando %s…", "Importando %s: %d%%", "Importado: ", "Error al importar: ")
            .packing("Preparando el paquete de mejora incluido…",
                    "Error al preparar el paquete de mejora: ",
                    "Preparando el paquete de idioma incluido…", "Paquete de idioma listo",
                    "Error al preparar el paquete de idioma: ")
            .unpacking("Extrayendo los datos incluidos…", "Datos incluidos extraídos",
                    "Error al extraer: ", "Extrayendo %s: %d%%",
                    "No se puede crear %s", "No se puede reemplazar %s", "No se puede renombrar %s")
            .site("Sitio oficial")
            .portMenu("Menú del port", "Reanudar juego", "Asignar botones físicos…", "Botones físicos",
                    "Elige una acción y pulsa el botón físico que quieras asignar. Las asignaciones se guardan en este dispositivo y se conservan al reiniciar.",
                    "Pulsa el botón físico para asignar «%s»", "Sin asignar", "Borrar todas las asignaciones",
                    "Disparo", "Bomba", "Enfoque", "Pausa / Atrás",
                    "Arriba", "Abajo", "Izquierda", "Derecha", "Confirmar (Enter)",
                    "Saltar diálogo (Ctrl)")
            .build();

    static final UiText PT = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  port para Android · original 1.00b")
            .ui("Idioma do iniciador", "Seguir o sistema", "Cancelar")
            .actions("Iniciar jogo", "Importar dados do jogo", "Verificar dados novamente")
            .handed("esquerda", "direita", "Mão do toque: %s (Esc %s / bomba %s)")
            .cheat("ligado (sem limite de velocidade)", "desligado (velocidade original)",
                    "Movimento trapaça: %s")
            .beautify("Ativar o pacote de melhoria de terceiros bilibili@封獣ぬえちゃん")
            .inGame("Idioma do jogo", "Idioma do jogo",
                    "日本語 (original)", "English (tradução da comunidade)",
                    "简体中文 (tradução de fãs)")
            .status("th15.dat encontrado", "Dados incluídos no APK aguardando extração",
                    "Falta th15.dat (original 1.00b)")
            .detail("Pasta de dados: ", "thbgm.dat: ", "presente (música disponível)",
                    "ausente (o jogo funciona sem música)")
            .misc("Aguardando extração: ",
                    "Toque em Iniciar jogo para extrair primeiro os dados incluídos no APK "
                            + "para a pasta do aplicativo.")
            .picker("Escolha th15.dat e thbgm.dat", "Não há seletor de arquivos utilizável",
                    "Nenhum dado do jogo selecionado", "Identificando os dados selecionados…",
                    "Escolha th15.dat e/ou thbgm.dat")
            .importing("Importando %s…", "Importando %s: %d%%", "Importado: ",
                    "Falha ao importar: ")
            .packing("Preparando o pacote de melhoria incluído…",
                    "Falha ao preparar o pacote de melhoria: ",
                    "Preparando o pacote de idioma incluído…", "Pacote de idioma pronto",
                    "Falha ao preparar o pacote de idioma: ")
            .unpacking("Extraindo os dados incluídos…", "Dados incluídos extraídos",
                    "Falha ao extrair: ", "Extraindo %s: %d%%",
                    "Não foi possível criar %s", "Não foi possível substituir %s",
                    "Não foi possível renomear %s")
            .site("Site oficial")
            .portMenu("Menu do port", "Continuar jogo", "Mapear botões físicos…", "Botões físicos",
                    "Escolha uma ação e pressione o botão físico que deseja atribuir. Os mapeamentos ficam salvos neste aparelho e continuam após reiniciar.",
                    "Pressione o botão físico para atribuir a “%s”", "Sem atribuição",
                    "Limpar todos os mapeamentos",
                    "Tiro", "Bomba", "Foco", "Pausar / Voltar",
                    "Cima", "Baixo", "Esquerda", "Direita", "Confirmar (Enter)",
                    "Pular diálogo (Ctrl)")
            .build();
}
