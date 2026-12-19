package com.zun.th15;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Launch-screen preferences handed to GameActivity. The beautification toggle
 * is persisted now; its native pack adapter is intentionally still pending
 * because the third-party pack has not been supplied yet.
 */
final class LaunchSettings {
    private static final String PREFS = "launcher";
    private static final String KEY_BEAUTIFICATION = "beautification_enabled";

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

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
