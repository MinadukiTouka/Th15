package com.zun.th15;

import android.app.Activity;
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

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

    private TextView status;
    private TextView detail;
    private TextView progress;
    private Button play;
    private Button importData;
    private boolean importing;
    private Spinner languageSpinner;
    private boolean languageInitializing;
    private Button handed;
    private Button cheat;
    private Switch beautify;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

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
        subtitle.setText("～ Legacy of Lunatic Kingdom  ·  Android 移植 · 原版 1.00b");
        subtitle.setTextSize(13f);
        subtitle.setTextColor(0xFFAAB6CC);
        subtitle.setPadding(0, dp(4), 0, dp(18));
        root.addView(subtitle);

        LinearLayout.LayoutParams languageParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        languageParams.topMargin = dp(2);
        languageParams.bottomMargin = dp(12);
        root.addView(buildLanguageBar(), languageParams);

        root.addView(card(status = text(18f, 0xFFF3F4F7)));
        root.addView(card(detail = text(13f, 0xFFAAB6CC)));
        progress = text(13f, 0xFF8AB4F8);
        progress.setPadding(dp(4), 0, dp(4), dp(8));
        root.addView(progress);
        root.addView(verticalGap(12));

        play = button("开始游戏");
        play.setOnClickListener(v -> onPlay());
        root.addView(play);

        importData = button("导入游戏数据");
        importData.setOnClickListener(v -> pickGameData());
        root.addView(importData);

        Button again = button("重新检查游戏数据");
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

        root.addView(verticalGap(16));

        beautify = new Switch(this);
        String packLabel = "启用第三方美化包 bilibili@封獣ぬえちゃん";
        SpannableString packCredit = new SpannableString(packLabel);
        int creditStart = packLabel.indexOf("bilibili@");
        packCredit.setSpan(new StyleSpan(Typeface.ITALIC), creditStart, packLabel.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        // Keep the whole credit on the same line even on the 1080px Ace 3.
        packCredit.setSpan(new RelativeSizeSpan(0.72f), creditStart, packLabel.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        packCredit.setSpan(new ForegroundColorSpan(0xFFB8C7DA), creditStart, packLabel.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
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

        String site = "官网：https://minadukitouka.github.io/touka-touhou-droid/";
        SpannableString footerText = new SpannableString(site);
        int urlStart = site.indexOf("https://");
        footerText.setSpan(new UnderlineSpan(), urlStart, site.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView footer = text(11.5f, 0xFF7AA2FF);
        footer.setText(footerText);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, dp(10));
        footer.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(site.substring(urlStart))));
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
            status.setText("已找到 th15.dat");
            status.setTextColor(0xFFB8E6B0);
            play.setEnabled(true);
            play.setAlpha(1f);
        } else if (isBundled("th15.dat")) {
            status.setText("APK 内置数据待释放");
            status.setTextColor(0xFFFFD58A);
            play.setEnabled(true);
            play.setAlpha(1f);
        } else {
            status.setText("缺少 th15.dat（原版 1.00b）");
            status.setTextColor(0xFFFFB18A);
            play.setEnabled(false);
            play.setAlpha(0.45f);
        }

        detail.setText("数据目录：" + dir.getAbsolutePath()
                + "\nthbgm.dat：" + (bgm.isFile() ? "有（可播放 BGM）" : "未放（游戏无声运行）"));
        syncLanguageSpinner();
        handed.setText(labelForHandedness());
        cheat.setText(labelForCheatMove());
        if (!pending.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (String name : pending) {
                if (names.length() > 0) names.append("、");
                names.append(name);
            }
            detail.append("\n待释放：" + names);
            progress.setText("点「开始游戏」会先把 APK 内置数据释放到应用目录。");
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
            startActivityForResult(Intent.createChooser(intent, "选择 th15.dat 和 thbgm.dat"), REQUEST_IMPORT_DATA);
        } catch (ActivityNotFoundException e) {
            progress.setText("系统没有可用的文件选择器");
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
            progress.setText("没有选择游戏数据文件");
            return;
        }
        importGameData(uris);
    }

    private void importGameData(final List<Uri> uris) {
        importing = true;
        play.setEnabled(false);
        importData.setEnabled(false);
        progress.setText("正在识别所选游戏数据…");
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
                if (sources.isEmpty()) throw new IOException("请选择 th15.dat 和/或 thbgm.dat");
                final List<String> imported = new ArrayList<>();
                for (final GameDataInstaller.Source source : sources) {
                    runOnUiThread(() -> progress.setText("正在导入 " + source.name + "…"));
                    GameDataInstaller.importOne(app, dir, source, (name, percent) ->
                            runOnUiThread(() -> progress.setText("正在导入 " + name + "：" + percent + "%")));
                    imported.add(source.name);
                }
                runOnUiThread(() -> {
                    importing = false;
                    refresh();
                    StringBuilder names = new StringBuilder();
                    for (String name : imported) {
                        if (names.length() > 0) names.append("、");
                        names.append(name);
                    }
                    progress.setText("已导入：" + names);
                });
            } catch (final Exception e) {
                runOnUiThread(() -> {
                    importing = false;
                    refresh();
                    String reason = e.getMessage();
                    progress.setText("导入失败：" + (reason == null || reason.isEmpty() ? e.getClass().getSimpleName() : reason));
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
        progress.setText("正在释放内置美化包…");
        new Thread(() -> {
            try {
                BeautificationInstaller.installIfNeeded(getApplicationContext(), dataDir());
                runOnUiThread(() -> {
                    refresh();
                    prepareLanguageAndPlay();
                });
            } catch (final IOException e) {
                runOnUiThread(() -> {
                    progress.setText("美化包准备失败：" + e.getMessage());
                    play.setEnabled(true);
                });
            }
        }, "th15-beautify").start();
    }

    /** TH095-style language bar: globe hint + plain native language names. */
    private List<String> availableLanguageIds() {
        List<String> ids = new ArrayList<>();
        ids.add(LaunchSettings.LANG_JA);
        if (LaunchSettings.isGameLanguageAvailable(LaunchSettings.LANG_ZH)) ids.add(LaunchSettings.LANG_ZH);
        if (LaunchSettings.isGameLanguageAvailable(LaunchSettings.LANG_EN)) ids.add(LaunchSettings.LANG_EN);
        return ids;
    }

    private String languageName(String id) {
        if (LaunchSettings.LANG_ZH.equals(id)) return "简体中文";
        if (LaunchSettings.LANG_EN.equals(id)) return "English";
        return "日本語";
    }

    private View buildLanguageBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFF151D30);
        background.setCornerRadius(dp(12));
        background.setStroke(dp(1), 0xFF273552);
        bar.setBackground(background);
        bar.setPadding(dp(12), dp(4), dp(12), 0);

        TextView hint = text(15f, 0xFFEEEEEE);
        hint.setText("🌐 语言");
        hint.setPadding(0, 0, dp(8), 0);
        bar.addView(hint);

        final List<String> ids = availableLanguageIds();
        String[] labels = new String[ids.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = languageName(ids.get(i));
        languageSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, labels) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(0xFFEEEEEE);
                view.setTextSize(14f);
                return view;
            }
            @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                view.setTextColor(0xFFEEEEEE);
                view.setTextSize(14f);
                view.setPadding(dp(16), dp(10), dp(16), dp(10));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(adapter);
        languageSpinner.setPadding(0, 0, 0, 0);
        languageInitializing = true;
        languageSpinner.setSelection(Math.max(0, ids.indexOf(LaunchSettings.gameLanguage(this))));
        languageInitializing = false;
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (languageInitializing) return;
                LaunchSettings.setGameLanguage(LauncherActivity.this, ids.get(position));
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        bar.addView(languageSpinner, new LinearLayout.LayoutParams(0, dp(48), 1f));
        return bar;
    }

    private void syncLanguageSpinner() {
        if (languageSpinner == null) return;
        List<String> ids = availableLanguageIds();
        int index = Math.max(0, ids.indexOf(LaunchSettings.gameLanguage(this)));
        boolean previous = languageInitializing;
        languageInitializing = true;
        languageSpinner.setSelection(index, false);
        languageInitializing = previous;
    }

    // Same wording and behaviour as the TH10 launcher.
    private String labelForHandedness() {
        boolean left = LaunchSettings.isLeftHanded(this);
        String side = left ? "左手" : "右手";
        String esc = left ? "右手" : "左手";
        return String.format("触屏惯用手：%s（Esc %s / Bomb %s）", side, esc, side);
    }

    private String labelForCheatMove() {
        return "作弊移动：" + (LaunchSettings.isCheatMove(this)
                ? "开启（自机不限速）" : "关闭（原版速度）");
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
        progress.setText("正在准备内置语言差异包…");
        new Thread(() -> {
            try {
                PatchInstaller.installIfNeeded(getApplicationContext(), dataDir(), selected);
                runOnUiThread(() -> {
                    progress.setText("语言差异包已就绪");
                    startGame();
                });
            } catch (final IOException e) {
                runOnUiThread(() -> {
                    progress.setText("语言差异包准备失败：" + e.getMessage());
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
        progress.setText("正在释放内置数据…");
        new Thread(() -> {
            try {
                for (String name : todo) unpack(name);
                runOnUiThread(() -> {
                    progress.setText("内置数据已释放");
                    refresh();
                    prepareBeautificationAndPlay();
                });
            } catch (final IOException e) {
                runOnUiThread(() -> {
                    progress.setText("释放失败：" + e.getMessage());
                    play.setEnabled(true);
                });
            }
        }, "th15-unpack").start();
    }

    private void unpack(final String name) throws IOException {
        File dir = dataDir();
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("无法创建 " + dir);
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
                    runOnUiThread(() -> progress.setText("释放 " + name + "：" + percent + "%"));
                }
            }
            os.getFD().sync();
        }
        // Rename is the commit point: never leave a truncated file under the
        // final name. The target is only our app-private directory.
        if (!tmp.renameTo(out)) {
            if (out.exists() && !out.delete()) {
                tmp.delete();
                throw new IOException("无法替换 " + name);
            }
            if (!tmp.renameTo(out)) {
                tmp.delete();
                throw new IOException("无法重命名 " + name);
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
