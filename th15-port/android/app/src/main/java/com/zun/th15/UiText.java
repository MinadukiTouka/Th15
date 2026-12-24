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
    final String powerOn, powerOff, powerCard;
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
        powerOn = b.powerOn;
        powerOff = b.powerOff;
        powerCard = b.powerCard;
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
    }

    private static final class Builder {
        String appSubtitle, uiLanguageTitle, uiLanguageAuto, cancel;
        String play, importData, recheck;
        String handedLeft, handedRight, handedCard;
        String cheatOn, cheatOff, cheatCard;
        String powerOn, powerOff, powerCard;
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
        Builder power(String on, String off, String card) {
            powerOn = on; powerOff = off; powerCard = card; return this;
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
            .power("开启（30 fps 显示）", "关闭（60 fps 原速）", "省电显示：%s")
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
            .build();

    static final UiText EN = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  Android port · original 1.00b")
            .ui("Launcher language", "Follow system", "Cancel")
            .actions("Start game", "Import game data", "Check game data again")
            .handed("left", "right", "Touch handedness: %s (Esc %s / Bomb %s)")
            .cheat("on (no speed limit)", "off (original speed)", "Cheat movement: %s")
            .power("on (30 fps display)", "off (60 fps, original speed)", "Power saving display: %s")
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
            .build();

    static final UiText JA = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  Android 移植 · オリジナル 1.00b")
            .ui("ランチャー言語", "システムに従う", "キャンセル")
            .actions("ゲーム開始", "ゲームデータをインポート", "ゲームデータを再確認")
            .handed("左", "右", "タッチの利き手：%s（Esc %s / ボム %s）")
            .cheat("オン（速度制限なし）", "オフ（原作どおり）", "チート移動：%s")
            .power("オン（30 fps 表示）", "オフ（60 fps・原作相当）", "省電力表示：%s")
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
            .build();

    static final UiText RU = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  порт для Android · оригинал 1.00b")
            .ui("Язык лаунчера", "Как в системе", "Отмена")
            .actions("Начать игру", "Импортировать данные игры", "Проверить данные снова")
            .handed("левая", "правая", "Ведущая рука: %s (Esc %s / бомба %s)")
            .cheat("вкл. (без ограничения скорости)", "выкл. (как в оригинале)", "Чит-движение: %s")
            .power("вкл. (вывод 30 кадр./с)", "выкл. (60 кадр./с, как в оригинале)",
                    "Экономия энергии: %s")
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
            .build();

    static final UiText ES = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  port para Android · original 1.00b")
            .ui("Idioma del lanzador", "Según el sistema", "Cancelar")
            .actions("Iniciar juego", "Importar datos del juego", "Comprobar datos de nuevo")
            .handed("izquierda", "derecha", "Mano táctil: %s (Esc %s / bomba %s)")
            .cheat("activado (sin límite de velocidad)", "desactivado (velocidad original)",
                    "Movimiento trampa: %s")
            .power("activado (visualización a 30 fps)", "desactivado (60 fps, velocidad original)",
                    "Ahorro de energía: %s")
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
            .build();

    static final UiText PT = new Builder()
            .app("～ Legacy of Lunatic Kingdom  ·  port para Android · original 1.00b")
            .ui("Idioma do iniciador", "Seguir o sistema", "Cancelar")
            .actions("Iniciar jogo", "Importar dados do jogo", "Verificar dados novamente")
            .handed("esquerda", "direita", "Mão do toque: %s (Esc %s / bomba %s)")
            .cheat("ligado (sem limite de velocidade)", "desligado (velocidade original)",
                    "Movimento trapaça: %s")
            .power("ligado (exibição a 30 fps)", "desligado (60 fps, velocidade original)",
                    "Economia de energia: %s")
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
            .build();
}
