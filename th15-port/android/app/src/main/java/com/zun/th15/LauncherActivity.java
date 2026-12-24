package com.zun.th15;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * TH15 Android launcher.
 *
 * The first-pass launcher deliberately stays dependency-free (framework views
 * only), like the TH10 port. It checks the user's own files, shows where they
 * belong and selects the optional third-party art archive by 封獣ぬえちゃん.
 * The original archive is the default; enabling the switch releases and uses
 * the supplied pack after verifying its checksum.
 */
public class LauncherActivity extends Activity {
    /** Optional local-development assets produced by -BundleData. */
    private static final String[] BUNDLED = {"th15.dat", "thbgm.dat", "msgothic.ttc"};
    private static final int REQUEST_IMPORT_DATA = 4101;
    /** Constant label: findable even when the selected UI language is unreadable. */
    private static final String LANGUAGE_ENTRY = "\uD83C\uDF10 Language";
    private static final String SITE_URL = "https://minadukitouka.github.io/touka-touhou-droid/";
    /** Launcher UI languages in dialog order; each name is in its own script. */
    private static final String[] UI_LANG_IDS = {"auto", "zh", "ja", "en", "ru", "es", "pt"};
    private static final String[] UI_LANG_NAMES = {"中文", "日本語", "English", "Русский", "Español", "Português"};

    private UiText t;
    private TextView status;
    private TextView detail;
    private TextView progress;
    private Button play;
    private Button importData;
    private boolean importing;
    private Button handed;
    private Button cheat;
    private Button powerSaver;
    private Button uiLanguage;
    private Button gameLanguage;
    private Switch beautify;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        t = UiText.forCode(LaunchSettings.uiLanguage(this));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(24), dp(22), dp(24));
        root.setBackgroundColor(0xFF0D111C);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("東方紺珠伝");
        title.setTextSize(28f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFFFF6D9);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(t.appSubtitle);
        subtitle.setTextSize(13f);
        subtitle.setTextColor(0xFFAAB6CC);
        subtitle.setPadding(0, dp(4), 0, dp(18));
        root.addView(subtitle);

        // Same place and constant wording as TH10: the first control after the
        // title is always the UI language switch.
        uiLanguage = button(LANGUAGE_ENTRY);
        uiLanguage.setOnClickListener(v -> showUiLanguageDialog());
        root.addView(uiLanguage);

        root.addView(card(status = text(18f, 0xFFF3F4F7)));
        root.addView(card(detail = text(13f, 0xFFAAB6CC)));
        progress = text(13f, 0xFF8AB4F8);
        progress.setPadding(dp(4), 0, dp(4), dp(8));
        root.addView(progress);
        root.addView(verticalGap(12));

        play = button(t.play);
        play.setOnClickListener(v -> onPlay());
        root.addView(play);

        importData = button(t.importData);
        importData.setOnClickListener(v -> pickGameData());
        root.addView(importData);

        Button again = button(t.recheck);
        again.setOnClickListener(v -> refresh());
        root.addView(again);

        handed = button("");
        handed.setOnClickListener(v -> {
            LaunchSettings.setLeftHanded(this, !LaunchSettings.isLeftHanded(this));
            refresh();
        });
        root.addView(handed);

        cheat = button("");
        cheat.setOnClickListener(v -> {
            LaunchSettings.setCheatMove(this, !LaunchSettings.isCheatMove(this));
            refresh();
        });
        root.addView(cheat);

        powerSaver = button("");
        powerSaver.setOnClickListener(v -> {
            LaunchSettings.setPowerSaverEnabled(this, !LaunchSettings.isPowerSaverEnabled(this));
            refresh();
        });
        root.addView(powerSaver);

        gameLanguage = button("");
        gameLanguage.setOnClickListener(v -> showGameLanguageDialog());
        root.addView(gameLanguage);

        root.addView(verticalGap(16));

        beautify = new Switch(this);
        String packLabel = t.beautify;
        SpannableString packCredit = new SpannableString(packLabel);
        int creditStart = packLabel.indexOf("bilibili@");
        if (creditStart >= 0) {
            packCredit.setSpan(new StyleSpan(Typeface.ITALIC), creditStart, packLabel.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            // Keep the whole credit on the same line even on the 1080px Ace 3.
            packCredit.setSpan(new RelativeSizeSpan(0.72f), creditStart, packLabel.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            packCredit.setSpan(new ForegroundColorSpan(0xFFB8C7DA), creditStart, packLabel.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        beautify.setText(packCredit);
        beautify.setTextSize(16f);
        beautify.setTextColor(0xFFFFF6D9);
        beautify.setPadding(dp(4), dp(8), dp(4), dp(8));
        beautify.setChecked(LaunchSettings.isBeautificationEnabled(this));
        beautify.setEnabled(LaunchSettings.isBeautificationAvailable());
        beautify.setOnCheckedChangeListener((button, checked) -> {
            LaunchSettings.setBeautificationEnabled(this, checked);
            refresh();
        });
        root.addView(beautify);

        String site = t.siteLabel + ": " + SITE_URL;
        SpannableString footerText = new SpannableString(site);
        int urlStart = site.indexOf("https://");
        footerText.setSpan(new UnderlineSpan(), urlStart, site.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView footer = text(11.5f, 0xFF7AA2FF);
        footer.setText(footerText);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, dp(10));
        footer.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SITE_URL)));
            } catch (Exception ignored) {
            }
        });
        root.addView(footer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(scroll);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private File dataDir() {
        File base = getExternalFilesDir(null);
        if (base == null) base = getFilesDir();
        return new File(base, "th15");
    }

    private void refresh() {
        if (importing) return;
        File dir = dataDir();
        File archive = new File(dir, "th15.dat");
        File bgm = new File(dir, "thbgm.dat");

        List<String> pending = missingBundled();
        // Only th15.dat controls whether a public install is playable. A
        // bundled font may still be waiting for first-start extraction, but it
        // must not make a successfully imported th15.dat look missing/disable
        // the Play button. onPlay() extracts pending bundled files before
        // starting the native activity.
        if (archive.isFile()) {
            status.setText(t.statusFound);
            status.setTextColor(0xFFB8E6B0);
            play.setEnabled(true);
            play.setAlpha(1f);
        } else if (isBundled("th15.dat")) {
            status.setText(t.statusBundled);
            status.setTextColor(0xFFFFD58A);
            play.setEnabled(true);
            play.setAlpha(1f);
        } else {
            status.setText(t.statusMissing);
            status.setTextColor(0xFFFFB18A);
            play.setEnabled(false);
            play.setAlpha(0.45f);
        }

        detail.setText(t.dataDirLabel + dir.getAbsolutePath()
                + "\n" + t.bgmLabel + (bgm.isFile() ? t.bgmPresent : t.bgmMissing));
        handed.setText(labelForHandedness());
        cheat.setText(labelForCheatMove());
        powerSaver.setText(labelForPowerSaver());
        gameLanguage.setText(t.inGameCard + ": " + t.inGameOptions[gameLanguageIndex()]);
        if (!pending.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (String name : pending) {
                if (names.length() > 0) names.append(", ");
                names.append(name);
            }
            detail.append("\n" + t.pendingLabel + names);
            progress.setText(t.bundledHint);
        } else if (archive.isFile()) {
            progress.setText("");
        }

        beautify.setEnabled(LaunchSettings.isBeautificationAvailable());
        beautify.setAlpha(LaunchSettings.isBeautificationAvailable() ? 1f : 0.5f);
        importData.setEnabled(true);
    }

    private void onPlay() {
        if (importing) return;
        List<String> pending = missingBundled();
        if (!pending.isEmpty()) {
            extractThenPlay(pending);
            return;
        }
        prepareBeautificationAndPlay();
    }

    /** One entry point for importing the original data through DocumentsUI. */
    private void pickGameData() {
        if (importing) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(Intent.createChooser(intent, t.chooserTitle), REQUEST_IMPORT_DATA);
        } catch (ActivityNotFoundException e) {
            progress.setText(t.noFilePicker);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_IMPORT_DATA || resultCode != RESULT_OK || data == null) return;
        List<Uri> uris = new ArrayList<>();
        ClipData clip = data.getClipData();
        if (clip != null) {
            for (int i = 0; i < clip.getItemCount(); i++) {
                Uri uri = clip.getItemAt(i).getUri();
                if (uri != null) uris.add(uri);
            }
        } else if (data.getData() != null) {
            uris.add(data.getData());
        }
        if (uris.isEmpty()) {
            progress.setText(t.noFilesSelected);
            return;
        }
        importGameData(uris);
    }

    private void importGameData(final List<Uri> uris) {
        importing = true;
        play.setEnabled(false);
        importData.setEnabled(false);
        progress.setText(t.identifying);
        final Context app = getApplicationContext();
        final File dir = dataDir();
        new Thread(() -> {
            try {
                List<GameDataInstaller.Source> sources = new ArrayList<>();
                for (Uri uri : uris) {
                    GameDataInstaller.Source source = GameDataInstaller.identify(app, uri);
                    if (source == null) continue;
                    boolean duplicate = false;
                    for (GameDataInstaller.Source old : sources) if (old.name.equals(source.name)) duplicate = true;
                    if (!duplicate) sources.add(source);
                }
                if (sources.isEmpty()) throw new IOException(t.invalidSelection);
                final List<String> imported = new ArrayList<>();
                for (final GameDataInstaller.Source source : sources) {
                    runOnUiThread(() -> progress.setText(
                            String.format(Locale.ROOT, t.importingName, source.name)));
                    GameDataInstaller.importOne(app, dir, source, (name, percent) ->
                            runOnUiThread(() -> progress.setText(
                                    String.format(Locale.ROOT, t.importingPercent, name, percent))));
                    imported.add(source.name);
                }
                runOnUiThread(() -> {
                    importing = false;
                    refresh();
                    StringBuilder names = new StringBuilder();
                    for (String name : imported) {
                        if (names.length() > 0) names.append(", ");
                        names.append(name);
                    }
                    progress.setText(t.importedLabel + names);
                });
            } catch (final Exception e) {
                runOnUiThread(() -> {
                    importing = false;
                    refresh();
                    String reason = e.getMessage();
                    progress.setText(t.importFailedPrefix
                            + (reason == null || reason.isEmpty() ? e.getClass().getSimpleName() : reason));
                });
            }
        }, "th15-import-data").start();
    }

    /** First use of the real pack: extract, verify SHA-256, then continue startup. */
    private void prepareBeautificationAndPlay() {
        if (!LaunchSettings.isBeautificationEnabled(this)
                || BeautificationInstaller.isInstalled(dataDir())) {
            prepareLanguageAndPlay();
            return;
        }
        play.setEnabled(false);
        progress.setText(t.preparingBeautify);
        new Thread(() -> {
            try {
                BeautificationInstaller.installIfNeeded(getApplicationContext(), dataDir());
                runOnUiThread(() -> {
                    refresh();
                    prepareLanguageAndPlay();
                });
            } catch (final IOException e) {
                runOnUiThread(() -> {
                    progress.setText(t.beautifyFailedPrefix + e.getMessage());
                    play.setEnabled(true);
                });
            }
        }, "th15-beautify").start();
    }

    // ---------------------------------------------------------- launcher language

    private void showUiLanguageDialog() {
        final String pref = LaunchSettings.uiLanguagePreference(this);
        int checked = 0;
        for (int i = 0; i < UI_LANG_IDS.length; i++) {
            if (UI_LANG_IDS[i].equals(pref)) checked = i;
        }
        String[] entries = new String[UI_LANG_IDS.length];
        entries[0] = t.uiLanguageAuto;
        for (int i = 0; i < UI_LANG_NAMES.length; i++) entries[i + 1] = UI_LANG_NAMES[i];
        new AlertDialog.Builder(this)
                .setTitle(LANGUAGE_ENTRY)
                .setSingleChoiceItems(entries, checked, (dialog, which) -> {
                    if (which < 0 || which >= UI_LANG_IDS.length) return;
                    LaunchSettings.setUiLanguagePreference(this, UI_LANG_IDS[which]);
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton(t.cancel, null)
                .show();
    }

    // ---------------------------------------------------------- in-game language

    /** Only languages whose diff pack is actually available in this APK. */
    private List<String> availableLanguageIds() {
        List<String> ids = new ArrayList<>();
        ids.add(LaunchSettings.LANG_JA);
        if (LaunchSettings.isGameLanguageAvailable(LaunchSettings.LANG_EN)) ids.add(LaunchSettings.LANG_EN);
        if (LaunchSettings.isGameLanguageAvailable(LaunchSettings.LANG_ZH)) ids.add(LaunchSettings.LANG_ZH);
        return ids;
    }

    /** Native game language order: 0 Japanese, 1 English, 2 Simplified Chinese. */
    private static int languageTextIndex(String id) {
        if (LaunchSettings.LANG_EN.equals(id)) return 1;
        if (LaunchSettings.LANG_ZH.equals(id)) return 2;
        return 0;
    }

    private int gameLanguageIndex() {
        return languageTextIndex(LaunchSettings.gameLanguage(this));
    }

    private void showGameLanguageDialog() {
        final List<String> ids = availableLanguageIds();
        String[] entries = new String[ids.size()];
        for (int i = 0; i < entries.length; i++) {
            entries[i] = t.inGameOptions[languageTextIndex(ids.get(i))];
        }
        new AlertDialog.Builder(this)
                .setTitle(t.inGameTitle)
                .setSingleChoiceItems(entries, Math.max(0, ids.indexOf(LaunchSettings.gameLanguage(this))),
                        (dialog, which) -> {
                            if (which < 0 || which >= ids.size()) return;
                            LaunchSettings.setGameLanguage(this, ids.get(which));
                            dialog.dismiss();
                            refresh();
                        })
                .setNegativeButton(t.cancel, null)
                .show();
    }

    // Same behaviour as the TH10 launcher, with all wording from UiText.
    private String labelForHandedness() {
        boolean left = LaunchSettings.isLeftHanded(this);
        String side = left ? t.handedLeft : t.handedRight;
        String esc = left ? t.handedRight : t.handedLeft;
        return String.format(Locale.ROOT, t.handedCard, side, esc, side);
    }

    private String labelForCheatMove() {
        return String.format(Locale.ROOT, t.cheatCard,
                LaunchSettings.isCheatMove(this) ? t.cheatOn : t.cheatOff);
    }

    private String labelForPowerSaver() {
        return String.format(Locale.ROOT, t.powerCard,
                LaunchSettings.isPowerSaverEnabled(this) ? t.powerOn : t.powerOff);
    }

    /**
     * Verify/extract the selected built-in diff pack before starting the native
     * activity. Japanese needs no patch; a failed pack never starts silently
     * in the wrong language.
     */
    private void prepareLanguageAndPlay() {
        final String selected = LaunchSettings.gameLanguage(this);
        if (LaunchSettings.LANG_JA.equals(selected)) {
            startGame();
            return;
        }
        play.setEnabled(false);
        progress.setText(t.preparingLanguage);
        new Thread(() -> {
            try {
                PatchInstaller.installIfNeeded(getApplicationContext(), dataDir(), selected);
                runOnUiThread(() -> {
                    progress.setText(t.languageReady);
                    startGame();
                });
            } catch (final IOException e) {
                runOnUiThread(() -> {
                    progress.setText(t.languageFailedPrefix + e.getMessage());
                    play.setEnabled(true);
                });
            }
        }, "th15-i18n").start();
    }

    private void startGame() {
        if (!new File(dataDir(), "th15.dat").isFile()) {
            refresh();
            return;
        }
        progress.setText("");
        startActivity(new Intent(this, GameActivity.class));
    }

    private boolean isBundled(String name) {
        try (AssetFileDescriptor fd = getAssets().openFd(name)) {
            return fd != null;
        } catch (IOException e) {
            return false;
        }
    }

    private long bundledLength(String name) {
        try (AssetFileDescriptor fd = getAssets().openFd(name)) {
            return fd != null ? fd.getLength() : -1;
        } catch (IOException e) {
            return -1;
        }
    }

    /** Bundled files that are not unpacked yet, or have a different byte length. */
    private List<String> missingBundled() {
        File dir = dataDir();
        if (!dir.isDirectory()) dir.mkdirs();
        List<String> todo = new ArrayList<>();
        for (String name : BUNDLED) {
            if (!isBundled(name)) continue;
            File out = new File(dir, name);
            long length = bundledLength(name);
            // A partial/old extraction is rewritten. User-supplied files are
            // only replaced when a development build explicitly includes them.
            if (out.isFile() && length >= 0 && out.length() == length) continue;
            todo.add(name);
        }
        return todo;
    }

    private void extractThenPlay(final List<String> todo) {
        play.setEnabled(false);
        progress.setText(t.unpackingBundled);
        new Thread(() -> {
            try {
                for (String name : todo) unpack(name);
                runOnUiThread(() -> {
                    progress.setText(t.bundledReady);
                    refresh();
                    prepareBeautificationAndPlay();
                });
            } catch (final IOException e) {
                runOnUiThread(() -> {
                    progress.setText(t.unpackFailedPrefix + e.getMessage());
                    play.setEnabled(true);
                });
            }
        }, "th15-unpack").start();
    }

    private void unpack(final String name) throws IOException {
        File dir = dataDir();
        if (!dir.isDirectory() && !dir.mkdirs())
            throw new IOException(String.format(Locale.ROOT, t.cannotCreateFormat, dir));
        File out = new File(dir, name);
        File tmp = new File(dir, name + ".part");
        final long total = bundledLength(name);
        long done = 0;
        try (InputStream in = getAssets().open(name);
             FileOutputStream os = new FileOutputStream(tmp)) {
            byte[] buffer = new byte[1 << 20];
            int read;
            while ((read = in.read(buffer)) > 0) {
                os.write(buffer, 0, read);
                done += read;
                if (total > 0 && done % (16L << 20) < (1L << 20)) {
                    final int percent = (int) (done * 100 / total);
                    runOnUiThread(() -> progress.setText(
                            String.format(Locale.ROOT, t.unpackProgress, name, percent)));
                }
            }
            os.getFD().sync();
        }
        // Rename is the commit point: never leave a truncated file under the
        // final name. The target is only our app-private directory.
        if (!tmp.renameTo(out)) {
            if (out.exists() && !out.delete()) {
                tmp.delete();
                throw new IOException(String.format(Locale.ROOT, t.cannotReplaceFormat, name));
            }
            if (!tmp.renameTo(out)) {
                tmp.delete();
                throw new IOException(String.format(Locale.ROOT, t.cannotRenameFormat, name));
            }
        }
    }

    private TextView text(float size, int color) {
        TextView view = new TextView(this);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(0f, 1.15f);
        return view;
    }

    private ViewGroup card(TextView child) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFF151D30);
        background.setCornerRadius(dp(12));
        background.setStroke(dp(1), 0xFF273552);
        card.setBackground(background);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);
        card.addView(child);
        return card;
    }

    private LinearLayout verticalGap(int heightDp) {
        LinearLayout gap = new LinearLayout(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp)));
        return gap;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
