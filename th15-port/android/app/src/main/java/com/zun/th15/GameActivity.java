package com.zun.th15;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.libsdl.app.SDLActivity;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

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
    private HardwareKeys hardwareKeys;
    private final Set<Integer> hardwareHeld = new HashSet<>();
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private AlertDialog portMenuDialog;
    private boolean portMenuActive;
    private int captureAction;
    private View capturePanel;
    private int swallowedHardwareKey;
    private boolean hardwareEscDown;
    private boolean hardwareEscLongFired;
    private final Runnable hardwareEscLongPress = () -> {
        if (!hardwareEscDown || hardwareEscLongFired || portMenuActive) return;
        hardwareEscLongFired = true;
        openPortMenu();
    };

    private static native void nativeTapEsc();
    private static native void nativeSetBeautification(boolean enabled);
    private static native void nativeSetLanguage(int language);
    private static native void nativeSetHandedness(int leftHanded);
    private static native void nativeSetCheatMove(boolean on);
    private static native void nativeSetHardwareActions(int mask);
    private static native void nativeSetPortMenuActive(boolean active);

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

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // The native thread reads this while starting, so publish it before
        // SDL creates the surface and enters SDL_main.
        appliedBeautification = LaunchSettings.isBeautificationEnabled(this);
        pushBeautification();
        pushHandedness();
        pushCheatMove();
        hardwareKeys = new HardwareKeys(this);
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
        if (hardwareKeys != null) hardwareKeys.reload();
        placeOverlay();
        requestDisplayRefreshRate();
    }

    @Override
    public void onBackPressed() {
        if (captureAction != 0) {
            cancelCapture();
            return;
        }
        if (portMenuActive) {
            if (portMenuDialog != null) portMenuDialog.cancel();
            else closePortMenu();
            return;
        }
        tapEsc();
    }

    @Override
    protected void onPause() {
        closePortMenu();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacks(hardwareEscLongPress);
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus) clearHardwareState();
    }

    /**
     * Physical keys are captured before SDL sees them. Mapped volume/keyboard/
     * gamepad buttons become native game action bits and are consumed here;
     * unmapped keys (including normal volume control) keep their system path.
     * A physical Esc short press still taps Esc, while holding it 600 ms opens
     * the same port menu as the on-screen Esc button (TH08's threshold).
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        final int code = event.getKeyCode();
        final int action = event.getAction();
        if (captureAction != 0) {
            if (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                if (HardwareKeys.isBindable(code)) {
                    final int wanted = captureAction;
                    hardwareKeys.bind(code, wanted);
                    swallowedHardwareKey = code;
                    finishCapture();
                } else if (code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_BACK) {
                    swallowedHardwareKey = code;
                    cancelCapture();
                }
            }
            return true;
        }
        if (swallowedHardwareKey == code) {
            if (action == KeyEvent.ACTION_UP) swallowedHardwareKey = 0;
            return true;
        }
        // The same Esc press that held long enough to open the menu must not
        // close that menu when the finger/key is finally released.
        if (code == KeyEvent.KEYCODE_ESCAPE && hardwareEscLongFired) {
            if (action == KeyEvent.ACTION_UP) {
                hardwareEscDown = false;
                hardwareEscLongFired = false;
            }
            return true;
        }
        if (portMenuActive) {
            if (code == KeyEvent.KEYCODE_ESCAPE) {
                if (action == KeyEvent.ACTION_UP) {
                    if (portMenuDialog != null) portMenuDialog.cancel();
                    else closePortMenu();
                }
                return true;
            }
            if (hardwareKeys != null && hardwareKeys.actionFor(code) != 0) return true;
            return super.dispatchKeyEvent(event);
        }
        if (code == KeyEvent.KEYCODE_ESCAPE) {
            if (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0 && hardwareEscDown) {
                return true;
            }
            if (action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                hardwareEscDown = true;
                hardwareEscLongFired = false;
                uiHandler.postDelayed(hardwareEscLongPress, 600);
            } else if (action == KeyEvent.ACTION_UP && hardwareEscDown) {
                uiHandler.removeCallbacks(hardwareEscLongPress);
                hardwareEscDown = false;
                if (!hardwareEscLongFired) tapEsc();
                hardwareEscLongFired = false;
            }
            return true;
        }
        if (hardwareKeys != null) {
            final int mapped = hardwareKeys.actionFor(code);
            if (mapped != 0) {
                if (action == KeyEvent.ACTION_DOWN) hardwareHeld.add(code);
                else if (action == KeyEvent.ACTION_UP) hardwareHeld.remove(code);
                pushHardwareMask();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private UiText menuText() {
        return UiText.forCode(LaunchSettings.uiLanguage(this));
    }

    private void setPortMenuActive(boolean active) {
        if (portMenuActive == active) return;
        portMenuActive = active;
        if (active) {
            clearHardwareState();
        } else {
            uiHandler.removeCallbacks(hardwareEscLongPress);
            hardwareEscDown = false;
            hardwareEscLongFired = false;
            clearHardwareState();
        }
        try {
            nativeSetPortMenuActive(active);
        } catch (Throwable ignored) {
        }
    }

    private void installPortDialog(AlertDialog dialog) {
        portMenuDialog = dialog;
        dialog.setOnDismissListener(d -> {
            if (portMenuDialog != d) return;
            portMenuDialog = null;
            if (captureAction == 0 && capturePanel == null) setPortMenuActive(false);
        });
        dialog.show();
    }

    /** TH08-style suspended overlay: native host stops stepping while Java owns this menu. */
    private void openPortMenu() {
        if (portMenuActive || isFinishing()) return;
        setPortMenuActive(true);
        showPortMainMenu();
    }

    private void showPortMainMenu() {
        final UiText t = menuText();
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(t.portMenuTitle)
                .setItems(new String[]{t.resumeGame, t.hardwareMenu}, (d, which) -> {
                    if (which == 0) closePortMenu();
                    else if (which == 1) showHardwareBindingsDialog();
                })
                .setNegativeButton(t.resumeGame, (d, which) -> closePortMenu())
                .create();
        installPortDialog(dialog);
    }

    private void showHardwareBindingsDialog() {
        final UiText t = menuText();
        final String[] items = new String[HardwareKeys.ACTION_MASKS.length];
        for (int i = 0; i < items.length; i++) {
            int keyCode = hardwareKeys.keyForAction(HardwareKeys.ACTION_MASKS[i]);
            String keyName = keyCode == 0 ? t.unboundKey : HardwareKeys.keyName(keyCode);
            items[i] = t.hardwareActions[i] + ": " + keyName;
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(t.hardwareTitle)
                .setMessage(t.hardwareHelp)
                .setItems(items, (d, which) -> {
                    if (which < 0 || which >= HardwareKeys.ACTION_MASKS.length) return;
                    beginCapture(HardwareKeys.ACTION_MASKS[which]);
                })
                .setNeutralButton(t.clearBindings, (d, which) -> {
                    hardwareKeys.clear();
                    clearHardwareState();
                    showHardwareBindingsDialog();
                })
                .setNegativeButton(t.resumeGame, (d, which) -> closePortMenu())
                .create();
        installPortDialog(dialog);
    }

    private void beginCapture(int actionMask) {
        if (portMenuDialog != null) {
            AlertDialog old = portMenuDialog;
            portMenuDialog = null;
            old.dismiss();
        }
        captureAction = actionMask;
        final UiText t = menuText();
        int index = 0;
        while (index < HardwareKeys.ACTION_MASKS.length
                && HardwareKeys.ACTION_MASKS[index] != actionMask) index++;
        String actionName = index < t.hardwareActions.length
                ? t.hardwareActions[index] : Integer.toString(actionMask);
        showCapturePanel(String.format(Locale.ROOT, t.capturePrompt, actionName));
    }

    private void showCapturePanel(String prompt) {
        removeCapturePanel();
        final UiText t = menuText();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(24), dp(20), dp(24), dp(16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xF20D111C);
        background.setCornerRadius(dp(12));
        background.setStroke(dp(1), 0xFF8AB4F8);
        panel.setBackground(background);
        TextView label = new TextView(this);
        label.setText(prompt);
        label.setTextSize(18f);
        label.setTextColor(0xFFFFF6D9);
        label.setGravity(Gravity.CENTER);
        label.setPadding(dp(8), 0, dp(8), dp(10));
        panel.addView(label);
        Button cancel = new Button(this);
        cancel.setText(t.cancel);
        cancel.setAllCaps(false);
        cancel.setOnClickListener(v -> cancelCapture());
        panel.addView(cancel);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.CENTER_IN_PARENT);
        params.setMargins(dp(24), dp(24), dp(24), dp(24));
        mLayout.addView(panel, params);
        panel.bringToFront();
        panel.setFocusable(true);
        panel.setFocusableInTouchMode(true);
        panel.requestFocus();
        capturePanel = panel;
    }

    private void removeCapturePanel() {
        if (capturePanel == null) return;
        ViewGroup parent = (ViewGroup) capturePanel.getParent();
        if (parent != null) parent.removeView(capturePanel);
        capturePanel = null;
    }

    private void finishCapture() {
        captureAction = 0;
        removeCapturePanel();
        showHardwareBindingsDialog();
    }

    private void cancelCapture() {
        captureAction = 0;
        removeCapturePanel();
        showHardwareBindingsDialog();
    }

    private void closePortMenu() {
        uiHandler.removeCallbacks(hardwareEscLongPress);
        hardwareEscDown = false;
        hardwareEscLongFired = false;
        captureAction = 0;
        removeCapturePanel();
        AlertDialog dialog = portMenuDialog;
        portMenuDialog = null;
        if (dialog != null) {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }
        setPortMenuActive(false);
    }

    private void clearHardwareState() {
        hardwareHeld.clear();
        try {
            nativeSetHardwareActions(0);
        } catch (Throwable ignored) {
        }
    }

    private void pushHardwareMask() {
        try {
            nativeSetHardwareActions(hardwareKeys == null ? 0 : hardwareKeys.maskForHeld(hardwareHeld));
        } catch (Throwable ignored) {
        }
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
        Button escRound = roundEscButton();
        bindEscButton(esc);
        bindEscButton(escRound);
        overlay.addView(esc);
        overlay.addView(escRound);

        mLayout.addView(overlay, overlayParams());
        overlay.bringToFront();
        pushHandedness();
        pushCheatMove();
    }

    /** Short tap sends Esc; long press opens the paused port menu. */
    private void bindEscButton(Button button) {
        button.setOnClickListener(v -> tapEsc());
        button.setOnLongClickListener(v -> {
            if (!portMenuActive && captureAction == 0) openPortMenu();
            return true;
        });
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
