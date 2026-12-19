package com.zun.th15;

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
import android.widget.RelativeLayout;
import android.widget.Toast;

import org.libsdl.app.SDLActivity;

/**
 * SDL2 game surface with one tiny touch overlay. SDLActivity loads libmain.so
 * and calls its SDL_main on the SDL thread; the game itself owns the 640x480
 * GLES3 renderer and all game logic.
 *
 * The overlay is deliberately only an Escape/menu button for this first pass.
 * Touch shooting/focus/bomb is handled in android-host/AndroidMain.cpp.
 */
public class GameActivity extends SDLActivity {
    private Button menuButton;
    private int appliedLanguage = -1;

    private static native void nativeTapEsc();
    private static native void nativeSetBeautification(boolean enabled);
    private static native void nativeSetLanguage(int language);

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

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // The native thread reads this while starting, so publish it before
        // SDL creates the surface and enters SDL_main.
        pushBeautification();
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
        if (appliedLanguage >= 0 && wanted != appliedLanguage) {
            runOnUiThread(this::finish);
            return;
        }
        pushBeautification();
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
            finish();
        });
    }

    /** Called from native libmain.so after the game loop returns. */
    public void requestFinish() {
        runOnUiThread(this::finish);
    }

    private void addOverlay() {
        if (mLayout == null) return;
        menuButton = new Button(this);
        menuButton.setText("\u2261");
        menuButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        menuButton.setTextColor(0xDDFFFFFF);
        menuButton.setBackgroundColor(0x00000000);
        menuButton.setAlpha(0.5f);
        menuButton.setPadding(dp(10), 0, dp(10), 0);
        menuButton.setMinWidth(0);
        menuButton.setMinimumWidth(0);
        menuButton.setMinHeight(0);
        menuButton.setMinimumHeight(0);
        menuButton.setGravity(Gravity.CENTER);
        menuButton.setOnClickListener(v -> tapEsc());

        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(dp(44), dp(40));
        lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        mLayout.addView(menuButton, lp);
        menuButton.bringToFront();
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
