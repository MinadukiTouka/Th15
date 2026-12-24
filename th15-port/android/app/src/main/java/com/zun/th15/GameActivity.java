package com.zun.th15;

import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import org.libsdl.app.SDLActivity;

/**
 * SDL2 game surface with the same touch overlay as the TH10 Android port.
 * SDLActivity loads libmain.so and calls its SDL_main on the SDL thread; the
 * game itself owns the 640x480 GLES3 renderer and all game logic.
 *
 * "≡" and round "Esc" both send Escape/Back and sit in the dominant hand's
 * corner. Touch shoot/focus and the dominant-hand black-bar Bomb are handled
 * in android-host/AndroidMain.cpp, matching TH10's control scheme.
 */
public class GameActivity extends SDLActivity {
    private LinearLayout overlay;
    private int appliedLanguage = -1;
    private boolean appliedBeautification;

    private static native void nativeTapEsc();
    private static native void nativeSetBeautification(boolean enabled);
    private static native void nativeSetLanguage(int language);
    private static native void nativeSetHandedness(int leftHanded);
    private static native void nativeSetCheatMove(boolean on);
    private static native void nativeSetPowerSaver(boolean on);

    private static void tapEsc() {
        try {
            nativeTapEsc();
        } catch (Throwable ignored) {
        }
    }

    private void pushBeautification() {
        try {
            nativeSetBeautification(LaunchSettings.isBeautificationEnabled(this));
        } catch (Throwable ignored) {
        }
    }

    private void pushHandedness() {
        try {
            nativeSetHandedness(LaunchSettings.isLeftHanded(this) ? 1 : 0);
        } catch (Throwable ignored) {
        }
    }

    private void pushCheatMove() {
        try {
            nativeSetCheatMove(LaunchSettings.isCheatMove(this));
        } catch (Throwable ignored) {
        }
    }

    /** Live-switchable: unlike language/beautification this needs no restart. */
    private void pushPowerSaver() {
        try {
            nativeSetPowerSaver(LaunchSettings.isPowerSaverEnabled(this));
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // The native thread reads this while starting, so publish it before
        // SDL creates the surface and enters SDL_main.
        appliedBeautification = LaunchSettings.isBeautificationEnabled(this);
        pushBeautification();
        pushHandedness();
        pushCheatMove();
        pushPowerSaver();
        appliedLanguage = LaunchSettings.gameLanguageIndex(this);
        try {
            nativeSetLanguage(appliedLanguage);
        } catch (Throwable ignored) {
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        addOverlay();
        requestDisplayRefreshRate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Language-specific fonts and overlaid textures are built once for the
        // process. If the user changed language after an old game task survived
        // in the background, close it so the next Start boots fresh resources.
        int wanted = LaunchSettings.gameLanguageIndex(this);
        boolean wantedBeautification = LaunchSettings.isBeautificationEnabled(this);
        if ((appliedLanguage >= 0 && wanted != appliedLanguage)
                || wantedBeautification != appliedBeautification) {
            // The archive and language-specific texture overlays are loaded
            // once at native startup; never push a changed flag into that live
            // instance. Closing it lets the next Start boot the selected pack.
            runOnUiThread(this::finish);
            return;
        }
        pushBeautification();
        pushHandedness();
        pushCheatMove();
        pushPowerSaver();
        placeOverlay();
        requestDisplayRefreshRate();
    }

    @Override
    public void onBackPressed() {
        tapEsc();
    }

    /** Called from native libmain.so on the SDL thread. */
    public void showErrorAndFinish(final String message) {
        runOnUiThread(() -> {
            Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
            // Keep the activity up briefly so the error toast can actually be
            // read before Android closes the game surface.
            new Handler(Looper.getMainLooper()).postDelayed(this::finish, 2500);
        });
    }

    /** Called from native libmain.so after the game loop returns. */
    public void requestFinish() {
        runOnUiThread(this::finish);
    }

    private void addOverlay() {
        if (mLayout == null) return;
        overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.HORIZONTAL);

        // Same two controls as TH10: the thin ≡ and the round outlined "Esc".
        Button esc = overlayButton("\u2261");
        esc.setOnClickListener(v -> tapEsc());
        Button escRound = roundEscButton();
        escRound.setOnClickListener(v -> tapEsc());
        overlay.addView(esc);
        overlay.addView(escRound);

        mLayout.addView(overlay, overlayParams());
        overlay.bringToFront();
        pushHandedness();
        pushCheatMove();
    }

    /** Put the overlay in the top corner of the non-dominant hand (TH10 layout). */
    private void placeOverlay() {
        if (overlay == null) return;
        overlay.setLayoutParams(overlayParams());
        overlay.bringToFront();
    }

    private RelativeLayout.LayoutParams overlayParams() {
        int margin = dp(6);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        params.addRule(LaunchSettings.isLeftHanded(this)
                ? RelativeLayout.ALIGN_PARENT_RIGHT
                : RelativeLayout.ALIGN_PARENT_LEFT);
        params.setMargins(margin, margin, margin, margin);
        return params;
    }

    private Button overlayButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        b.setTextColor(0xCCFFFFFF);
        b.setBackgroundColor(0x00000000);
        b.setAlpha(0.55f);
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(40));
        lp.rightMargin = dp(2);
        b.setLayoutParams(lp);
        return b;
    }

    /** Round outlined button with the word "Esc" inside, same action as Escape. */
    private Button roundEscButton() {
        Button b = new Button(this);
        b.setText("Esc");
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        b.setTextColor(0xE6FFFFFF);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0x40000000);
        circle.setStroke(Math.max(1, dp(2)), 0xCCFFFFFF);
        b.setBackground(circle);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setGravity(Gravity.CENTER);
        int size = dp(56);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.leftMargin = dp(4);
        b.setLayoutParams(lp);
        return b;
    }

    /**
     * The game logic is a fixed 60 Hz clock. Ask the panel for a 60 Hz mode so
     * a 90/120 Hz display does not present frames in a 1-2-1 pattern. This is
     * copied from the proven TH10 Android host; failures are harmless.
     */
    private void requestDisplayRefreshRate() {
        if (Build.VERSION.SDK_INT < 23) return;
        try {
            android.view.Display display = getWindowManager().getDefaultDisplay();
            android.view.Display.Mode best = null;
            for (android.view.Display.Mode mode : display.getSupportedModes()) {
                if (Math.abs(mode.getRefreshRate() - 60f) <= 1f) {
                    if (best == null || mode.getModeId() < best.getModeId()) best = mode;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams params = getWindow().getAttributes();
                if (params.preferredDisplayModeId != best.getModeId()) {
                    params.preferredDisplayModeId = best.getModeId();
                    getWindow().setAttributes(params);
                }
            }
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT < 30) return;
        for (final long delay : new long[]{600, 2000}) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    Surface surface = (mSurface != null) ? mSurface.getHolder().getSurface() : null;
                    if (surface != null && surface.isValid()) {
                        if (Build.VERSION.SDK_INT >= 31) {
                            surface.setFrameRate(60f, Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
                                    Surface.CHANGE_FRAME_RATE_ALWAYS);
                        } else {
                            surface.setFrameRate(60f, Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }, delay);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
