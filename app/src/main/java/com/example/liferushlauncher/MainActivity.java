package com.example.liferushlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int REQUEST_GAME_FOLDER = 1001;
    private static final int REQUEST_LOGO = 1002;
    private static final int REQUEST_BACKGROUND = 1003;
    private static final long MAX_CUSTOM_IMAGE_BYTES = 25L * 1024L * 1024L;

    private EditText nickname;
    private TextView serverButton;
    private FrameLayout root;
    private ImageView backgroundImage;
    private ImageView logoImage;
    private Server selectedServer;
    private List<Server> servers = new ArrayList<>();
    private TextView dataStatus;
    private TextView dataChooseButton;
    private TextView downloadButton;
    private boolean packageDownloadRunning;
    private TextView enterGameButton;
    private ProgressBar dataProgress;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), strokeColor);
        return d;
    }

    private TextView makeText(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF151719);

        backgroundImage = new ImageView(this);
        backgroundImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(backgroundImage, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout nickBox = new LinearLayout(this);
        nickBox.setOrientation(LinearLayout.VERTICAL);
        nickBox.setPadding(dp(14), dp(8), dp(14), dp(8));
        nickBox.setBackground(shape(0xDD303336, 12, 0x55777777));

        TextView caption = makeText("ИГРОВОЙ НИК", 10);
        caption.setGravity(Gravity.LEFT);
        caption.setTextColor(0xFFBBBBBB);
        nickBox.addView(caption);

        nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextColor(Color.WHITE);
        nickname.setHintTextColor(0xFF999999);
        nickname.setHint("Введите ник");
        nickname.setTextSize(15);
        nickname.setPadding(0, 0, 0, 0);
        nickname.setBackgroundColor(Color.TRANSPARENT);
        nickBox.addView(nickname, new LinearLayout.LayoutParams(-1, dp(36)));

        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(
                dp(230), dp(76), Gravity.TOP | Gravity.LEFT);
        np.setMargins(dp(24), dp(42), 0, 0);
        root.addView(nickBox, np);

        LinearLayout socials = new LinearLayout(this);
        socials.setOrientation(LinearLayout.HORIZONTAL);
        socials.setGravity(Gravity.CENTER);
        String[] names = {"VK", "TG", "DC"};
        for (String name : names) {
            TextView social = makeText(name, 14);
            social.setTypeface(null, Typeface.BOLD);
            social.setBackground(shape(0xFF34383B, 10, 0x66777777));
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(48), dp(48));
            sp.rightMargin = dp(10);
            socials.addView(social, sp);
        }
        FrameLayout.LayoutParams socialParams = new FrameLayout.LayoutParams(
                -2, -2, Gravity.LEFT | Gravity.BOTTOM);
        socialParams.setMargins(dp(24), 0, 0, dp(24));
        root.addView(socials, socialParams);

        LinearLayout logo = new LinearLayout(this);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.setGravity(Gravity.CENTER);

        logoImage = new ImageView(this);
        logoImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logoImage.setAdjustViewBounds(true);
        logoImage.setMaxHeight(dp(88));
        logo.addView(logoImage, new LinearLayout.LayoutParams(dp(220), dp(88)));

        TextView subtitle = makeText("ТВОЯ ИГРА. ТВОИ ПРАВИЛА.", 11);
        subtitle.setTextColor(0xFFDDDDDD);
        logo.addView(subtitle);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
        lp.leftMargin = dp(100);
        lp.rightMargin = dp(245);
        root.addView(logo, lp);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER);

        serverButton = makeText("ЗАГРУЗКА СЕРВЕРОВ...", 14);
        serverButton.setTypeface(null, Typeface.BOLD);
        serverButton.setBackground(shape(0xDD45494D, 16, 0x66FFFFFF));
        serverButton.setElevation(dp(4));
        controls.addView(serverButton, new LinearLayout.LayoutParams(dp(230), dp(52)));
        serverButton.setOnClickListener(v -> showServers());

        TextView play = makeText("▶  ИГРАТЬ", 19);
        play.setTypeface(null, Typeface.BOLD);
        GradientDrawable glass = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xAAFFFFFF, 0x663DDBA0, 0xCC168B60});
        glass.setCornerRadius(dp(35));
        glass.setStroke(dp(2), 0xCCFFFFFF);
        play.setBackground(glass);
        play.setElevation(dp(9));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(dp(230), dp(66));
        pp.topMargin = dp(13);
        controls.addView(play, pp);
        play.setOnClickListener(v -> showDataScreen());

        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(
                -2, -2, Gravity.RIGHT | Gravity.BOTTOM);
        cp.setMargins(0, 0, dp(26), dp(24));
        root.addView(controls, cp);

        setContentView(root);
        applySavedAppearance();
        updateGameDataStatus();
        loadServerList();
    }

    private void chooseGameFolder() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_GAME_FOLDER);
    }

    private void launchGame() {
        String nick = nickname.getText().toString().trim();
        if (nick.isEmpty()) {
            nickname.setError("Введите ник");
            return;
        }
        if (selectedServer == null) {
            Toast.makeText(this, "Сервер не выбран", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!GameDataInstaller.isInstalled(this)) {
            showDataScreen();
            return;
        }

        try {
            Intent gameIntent = new Intent();
            gameIntent.setClassName(this, "com.samp.mobile.game.SAMP");
            gameIntent.putExtra("nickname", nick);
            gameIntent.putExtra("server_address", selectedServer.getAddress());
            gameIntent.putExtra("server_name", selectedServer.getName());
            startActivity(gameIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть игровой клиент: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void updateGameDataStatus() {
        // Game-data status is shown on the second screen, not on the launcher home.
    }

    private void showDataScreen() {
        // Plain dark screen: deliberately no wallpaper or image background.
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(0xFF101416);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(28), dp(28), dp(28), dp(28));

        TextView heading = makeText("ОБНОВЛЕНИЕ ИГРЫ", 23);
        heading.setTypeface(null, Typeface.BOLD);
        content.addView(heading);

        TextView explanation = makeText(
                "Проверь наличие обновлений на CDN. Лаунчер проверит размер пакета и SHA-256, затем распакует и проверит игровые файлы.",
                15);
        explanation.setTextColor(0xFFD8DEDF);
        explanation.setPadding(0, dp(18), 0, dp(22));
        content.addView(explanation, new LinearLayout.LayoutParams(dp(520), -2));

        dataStatus = makeText(GameDataInstaller.isInstalled(this)
                ? "Игровые файлы уже установлены."
                : (BuildConfig.GAME_MANIFEST_URL.isEmpty()
                    ? "CDN пока не подключён: нет HTTPS-адреса manifest.json."
                    : "Проверить наличие обновления на CDN?"), 14);
        dataStatus.setTextColor(0xFFB8C6C1);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(dp(520), -2);
        statusParams.topMargin = dp(8);
        content.addView(dataStatus, statusParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
        actionsParams.topMargin = dp(34);
        content.addView(actions, actionsParams);

        TextView close = makeText("НЕТ, ЗАКРЫТЬ", 15);
        close.setTypeface(null, Typeface.BOLD);
        close.setBackground(shape(0xFF202629, 10, 0xFF8A9295));
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(220), dp(58));
        closeParams.rightMargin = dp(18);
        actions.addView(close, closeParams);
        close.setOnClickListener(v -> setContentView(root));

        TextView confirm = makeText("ДА, ЗАГРУЗИТЬ", 15);
        confirm.setTypeface(null, Typeface.BOLD);
        confirm.setBackground(shape(0xFFB9472E, 10, 0xFFE6E6E6));
        actions.addView(confirm, new LinearLayout.LayoutParams(dp(220), dp(58)));
        confirm.setOnClickListener(v -> downloadGamePackage());

        TextView importFiles = makeText("ИМПОРТИРОВАТЬ ИЗ ПАПКИ", 12);
        importFiles.setTextColor(0xFFBFC8CA);
        LinearLayout.LayoutParams importParams = new LinearLayout.LayoutParams(dp(260), dp(42));
        importParams.topMargin = dp(18);
        content.addView(importFiles, importParams);
        importFiles.setOnClickListener(v -> chooseGameFolder());

        if (GameDataInstaller.isInstalled(this)) {
            TextView launch = makeText("ЗАПУСТИТЬ ИГРУ  ▶", 15);
            launch.setTypeface(null, Typeface.BOLD);
            launch.setBackground(shape(0xFF168B60, 10, 0xCCFFFFFF));
            LinearLayout.LayoutParams launchParams = new LinearLayout.LayoutParams(dp(260), dp(52));
            launchParams.topMargin = dp(12);
            content.addView(launch, launchParams);
            launch.setOnClickListener(v -> launchGame());
        }

        screen.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(screen);
    }

    private void showDownloadProgressScreen() {
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(0xFF101416);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(32), dp(24), dp(32), dp(24));

        TextView brand = makeText("KRANIN STUDIO", 38);
        brand.setTypeface(null, Typeface.BOLD);
        brand.setTextColor(0xFFE9E9E9);
        content.addView(brand);

        TextView subtitle = makeText("Загрузка файлов игры...", 17);
        subtitle.setTextColor(0xFFD8DEDF);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(24);
        content.addView(subtitle, subtitleParams);

        dataStatus = makeText("Подключение к CDN...", 14);
        dataStatus.setTextColor(0xFFBFC8CA);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(10);
        content.addView(dataStatus, statusParams);

        dataProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        dataProgress.setMax(100);
        dataProgress.setProgress(0);
        dataProgress.setIndeterminate(false);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(-1, dp(10));
        progressParams.topMargin = dp(18);
        content.addView(dataProgress, progressParams);

        TextView note = makeText("Не закрывай лаунчер до завершения загрузки и проверки файлов.", 12);
        note.setTextColor(0xFF8D999D);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(14);
        content.addView(note, noteParams);

        screen.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(screen);
    }

    private void showDownloadFinishedScreen(boolean success, String message) {
        FrameLayout screen = new FrameLayout(this);
        screen.setBackgroundColor(0xFF101416);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(28), dp(24), dp(28), dp(24));

        TextView heading = makeText(success ? "ЗАГРУЗКА ЗАВЕРШЕНА" : "ОШИБКА ЗАГРУЗКИ", 22);
        heading.setTypeface(null, Typeface.BOLD);
        content.addView(heading);

        TextView status = makeText(message, 14);
        status.setTextColor(0xFFD0D8DA);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(dp(500), -2);
        statusParams.topMargin = dp(18);
        content.addView(status, statusParams);

        if (success || GameDataInstaller.isInstalled(this)) {
            TextView launch = makeText("ЗАПУСТИТЬ ИГРУ  ▶", 15);
            launch.setTypeface(null, Typeface.BOLD);
            launch.setBackground(shape(0xFF168B60, 10, 0xCCFFFFFF));
            LinearLayout.LayoutParams launchParams = new LinearLayout.LayoutParams(dp(260), dp(56));
            launchParams.topMargin = dp(28);
            content.addView(launch, launchParams);
            launch.setOnClickListener(v -> launchGame());
        }

        TextView back = makeText("НАЗАД", 13);
        back.setTextColor(0xFFD0D8DA);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(220), dp(44));
        backParams.topMargin = dp(12);
        content.addView(back, backParams);
        back.setOnClickListener(v -> showDataScreen());

        screen.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(screen);
    }

    private void downloadGamePackage() {
        String manifestUrl = BuildConfig.GAME_MANIFEST_URL;
        if (manifestUrl == null || manifestUrl.trim().isEmpty()) {
            dataStatus.setText("CDN пока не подключён: нет публичного HTTPS-адреса manifest.json.");
            new AlertDialog.Builder(this)
                    .setTitle("CDN НЕ НАСТРОЕН")
                    .setMessage("Для загрузки нужен рабочий HTTPS-адрес manifest.json и опубликованный пакет игровых файлов. Сейчас адрес не задан, поэтому загрузка не начнётся.")
                    .setPositiveButton("ОК", null)
                    .show();
            return;
        }
        if (packageDownloadRunning) return;
        packageDownloadRunning = true;
        showDownloadProgressScreen();
        GamePackageDownloader.download(this, manifestUrl, new GamePackageDownloader.Callback() {
            @Override
            public void onProgress(int percent, String message) {
                if (isFinishing() || isDestroyed()) return;
                if (dataProgress != null) dataProgress.setProgress(percent);
                if (dataStatus != null) dataStatus.setText(message);
            }

            @Override
            public void onFinished(boolean success, String message) {
                packageDownloadRunning = false;
                if (isFinishing() || isDestroyed()) return;
                showDownloadFinishedScreen(success, message);
            }
        });
    }

    private void showAppearanceOptions() {
        String[] options = {"Изменить логотип", "Изменить фон", "Сбросить оформление"};
        new AlertDialog.Builder(this)
                .setTitle("ОФОРМЛЕНИЕ ЛАУНЧЕРА")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) chooseCustomImage(REQUEST_LOGO);
                    else if (which == 1) chooseCustomImage(REQUEST_BACKGROUND);
                    else resetAppearance();
                })
                .setNegativeButton("ЗАКРЫТЬ", null)
                .show();
    }

    private void chooseCustomImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, requestCode);
    }

    private void resetAppearance() {
        new File(getFilesDir(), "launcher_logo.img").delete();
        new File(getFilesDir(), "launcher_background.img").delete();
        applySavedAppearance();
        Toast.makeText(this, "Стандартное оформление восстановлено", Toast.LENGTH_SHORT).show();
    }

    private void saveCustomImage(Uri uri, String fileName, boolean isLogo) {
        File target = new File(getFilesDir(), fileName);
        try (InputStream input = getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(target)) {
            if (input == null) throw new IllegalStateException("Не удалось открыть изображение");
            byte[] buffer = new byte[16 * 1024];
            int count;
            long total = 0;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > MAX_CUSTOM_IMAGE_BYTES) {
                    throw new IllegalStateException("Изображение слишком большое (лимит 25 МБ)");
                }
                output.write(buffer, 0, count);
            }
            output.flush();
            applySavedAppearance();
            Toast.makeText(this, isLogo ? "Логотип обновлён" : "Фон обновлён",
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            target.delete();
            Toast.makeText(this, "Не удалось сохранить изображение: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private Bitmap decodeScaledImage(File file) {
        if (!file.isFile()) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        int sample = 1;
        while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
    }

    private void applySavedAppearance() {
        if (backgroundImage == null || logoImage == null) return;
        Bitmap background = decodeScaledImage(
                new File(getFilesDir(), "launcher_background.img"));
        if (background != null) {
            backgroundImage.setImageBitmap(background);
            backgroundImage.setVisibility(View.VISIBLE);
        } else {
            backgroundImage.setImageDrawable(null);
        }
        Bitmap logo = decodeScaledImage(new File(getFilesDir(), "launcher_logo.img"));
        if (logo != null) {
            logoImage.setImageBitmap(logo);
            logoImage.setVisibility(View.VISIBLE);
        } else {
            logoImage.setImageDrawable(null);
            logoImage.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();

        if (requestCode == REQUEST_GAME_FOLDER) {
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {
                // The selected tree is copied immediately; persisted access is optional.
            }
            if (dataStatus != null) dataStatus.setText("Копирование файлов… не закрывай экран");
            if (dataProgress != null) dataProgress.setVisibility(View.VISIBLE);
            if (dataChooseButton != null) {
                dataChooseButton.setText("КОПИРОВАНИЕ…");
                dataChooseButton.setEnabled(false);
            }
            GameDataInstaller.importFolder(this, uri, (installed, message) -> {
                if (dataProgress != null) dataProgress.setVisibility(View.GONE);
                if (dataChooseButton != null) {
                    dataChooseButton.setEnabled(true);
                    dataChooseButton.setText(installed ? "ФАЙЛЫ УСТАНОВЛЕНЫ ✓" : "ПОВТОРИТЬ ВЫБОР ПАПКИ");
                }
                if (dataStatus != null) dataStatus.setText(message);
                if (enterGameButton != null) {
                    enterGameButton.setEnabled(installed);
                    enterGameButton.setAlpha(installed ? 1f : 0.45f);
                }
                new AlertDialog.Builder(this)
                        .setTitle(installed ? "УСТАНОВКА ЗАВЕРШЕНА" : "НЕ УДАЛОСЬ ПРОВЕРИТЬ ФАЙЛЫ")
                        .setMessage(message)
                        .setPositiveButton("ОК", null)
                        .show();
            });
        } else if (requestCode == REQUEST_LOGO) {
            saveCustomImage(uri, "launcher_logo.img", true);
        } else if (requestCode == REQUEST_BACKGROUND) {
            saveCustomImage(uri, "launcher_background.img", false);
        }
    }

    private void loadServerList() {
        serverButton.setText("ЗАГРУЗКА СЕРВЕРОВ...");
        ServerRepository.loadServers(loadedServers -> {
            if (isFinishing() || isDestroyed()) return;
            if (loadedServers.isEmpty()) {
                serverButton.setText("СЕРВЕРЫ НЕ ЗАГРУЖЕНЫ");
                Toast.makeText(this, "Не удалось загрузить список серверов",
                        Toast.LENGTH_LONG).show();
                return;
            }
            servers = loadedServers;
            selectedServer = servers.get(0);
            serverButton.setText(selectedServer.getName() + "  ▼");
        });
    }

    private void showServers() {
        if (servers.isEmpty()) {
            Toast.makeText(this, "Список серверов пока пуст", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] items = new String[servers.size()];
        for (int i = 0; i < servers.size(); i++) {
            Server s = servers.get(i);
            items[i] = s.getName() + "\n" + s.getAddress();
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("ВЫБОР СЕРВЕРА")
                .setItems(items, (d, which) -> {
                    selectedServer = servers.get(which);
                    serverButton.setText(selectedServer.getName() + "  ▼");
                })
                .setNegativeButton("ЗАКРЫТЬ", null)
                .create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(shape(0xFF303438, 18, 0x66FFFFFF));
        }
    }
}
