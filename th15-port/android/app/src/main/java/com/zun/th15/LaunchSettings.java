package com.zun.th15;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Locale;

/**
 * Launch-screen preferences handed to GameActivity. The beautification toggle
 * is persisted and selects between the original and supplied art archives.
 */
final class LaunchSettings {
    private static final String PREFS = "launcher";
    private static final String KEY_BEAUTIFICATION = "beautification_enabled";
    private static final String KEY_GAME_LANGUAGE = "game_language";
    private static final String KEY_LEFT_HANDED = "left_handed";
    private static final String KEY_CHEAT_MOVE = "cheat_move";
    private static final String KEY_POWER_SAVER = "power_saver";
    private static final String KEY_UI_LANGUAGE = "ui_language";
    static final String LANG_JA = "ja";
    static final String LANG_EN = "en";
    static final String LANG_ZH = "zh";

    private LaunchSettings() {}

    static boolean isBeautificationAvailable() {
        return BuildConfig.BEAUTIFICATION_PACK_AVAILABLE;
    }

    static boolean isBeautificationEnabled(Context context) {
        if (!isBeautificationAvailable()) return false;
        return prefs(context).getBoolean(KEY_BEAUTIFICATION, false);
    }

    static void setBeautificationEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BEAUTIFICATION, enabled && isBeautificationAvailable()).apply();
    }

    static boolean isGameLanguageAvailable(String id) {
        if (LANG_JA.equals(id)) return true;
        if (LANG_ZH.equals(id)) return BuildConfig.I18N_ZH_AVAILABLE;
        if (LANG_EN.equals(id)) return BuildConfig.I18N_EN_AVAILABLE;
        return false;
    }

    static String gameLanguage(Context context) {
        String id = prefs(context).getString(KEY_GAME_LANGUAGE, LANG_JA);
        return isGameLanguageAvailable(id) ? id : LANG_JA;
    }

    static void setGameLanguage(Context context, String id) {
        if (isGameLanguageAvailable(id)) {
            prefs(context).edit().putString(KEY_GAME_LANGUAGE, id).apply();
        }
    }

    /** Native order: 0 Japanese, 1 English, 2 Simplified Chinese. */
    static int gameLanguageIndex(Context context) {
        String id = gameLanguage(context);
        if (LANG_EN.equals(id)) return 1;
        if (LANG_ZH.equals(id)) return 2;
        return 0;
    }

    /** TH10-compatible touch handedness: right-handed by default. */
    static boolean isLeftHanded(Context context) {
        return prefs(context).getBoolean(KEY_LEFT_HANDED, false);
    }

    static void setLeftHanded(Context context, boolean left) {
        prefs(context).edit().putBoolean(KEY_LEFT_HANDED, left).apply();
    }

    /** TH10's optional uncapped touch movement; off means original speed limits. */
    static boolean isCheatMove(Context context) {
        return prefs(context).getBoolean(KEY_CHEAT_MOVE, false);
    }

    static void setCheatMove(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_CHEAT_MOVE, on).apply();
    }

    /**
     * Optional Android power saving: keep 60 Hz simulation/audio and present
     * every other frame (about 30 fps). Off by default so gameplay speed and
     * the original 60 fps presentation are unchanged unless the player opts in.
     */
    static boolean isPowerSaverEnabled(Context context) {
        return prefs(context).getBoolean(KEY_POWER_SAVER, false);
    }

    static void setPowerSaverEnabled(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_POWER_SAVER, on).apply();
    }

    /** Launcher UI language choice: "auto", or zh/ja/en/ru/es/pt. */
    static String uiLanguagePreference(Context context) {
        return prefs(context).getString(KEY_UI_LANGUAGE, "auto");
    }

    static void setUiLanguagePreference(Context context, String id) {
        prefs(context).edit().putString(KEY_UI_LANGUAGE, id).apply();
    }

    /** Follow the system like TH10; unsupported system locales fall back to English. */
    static String uiLanguage(Context context) {
        String pref = uiLanguagePreference(context);
        if (!"auto".equals(pref)) return pref;
        switch (Locale.getDefault().getLanguage()) {
            case "zh":
            case "ja":
            case "ru":
            case "es":
            case "pt":
            case "en":
                return Locale.getDefault().getLanguage();
            default:
                return "en";
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
