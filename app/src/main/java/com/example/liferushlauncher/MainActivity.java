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
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        root = new FrameLayout(this);
        // Dark scenic fallback. A custom landscape image can be selected in Settings.
        android.graphics.drawable.GradientDrawable scene = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF101A2D, 0xFF263044, 0xFF49382B, 0xFF171B20});
        root.setBackground(scene);

        backgroundImage = new ImageView(this);
        backgroundImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(backgroundImage, new FrameLayout.LayoutParams(-1, -1));

        // Subtle dark overlay keeps labels readable over any selected wallpaper.
        View shade = new View(this);
        shade.setBackgroundColor(0x44000000);
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        TextView telegram = makeText("➤", 27);
        telegram.setBackgroundColor(Color.TRANSPARENT);
        FrameLayout.LayoutParams tg = new FrameLayout.LayoutParams(dp(54), dp(54), Gravity.TOP | Gravity.LEFT);
        tg.setMargins(dp(22), dp(16), 0, 0);
        root.addView(telegram, tg);
        telegram.setOnClickListener(v -> Toast.makeText(this, "Telegram проекта", Toast.LENGTH_SHORT).show());

        LinearLayout topActions = new LinearLayout(this);
        topActions.setOrientation(LinearLayout.HORIZONTAL);
        topActions.setGravity(Gravity.CENTER);
        String[] topIcons = {"☏", "⚙", "⇥"};
        for (int i = 0; i < topIcons.length; i++) {
            final int action = i;
            TextView icon = makeText(topIcons[i], 27);
            icon.setBackgroundColor(Color.TRANSPARENT);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(58), dp(54));
            ip.leftMargin = dp(12);
            topActions.addView(icon, ip);
            icon.setOnClickListener(v -> {
                if (action == 1) showAppearanceOptions();
                else if (action == 0) new AlertDialog.Builder(this).setMessage("Поддержка проекта").setPositiveButton("ОК", null).show();
                else new AlertDialog.Builder(this).setTitle("Выход").setMessage("Закрыть лаунчер?")
                        .setNegativeButton("ОТМЕНА", null)
                        .setPositiveButton("ВЫЙТИ", (d, w) -> finish()).show();
            });
        }
        FrameLayout.LayoutParams top = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT);
        top.setMargins(0, dp(14), dp(28), 0);
        root.addView(topActions, top);

        // Character selector on the left.
        LinearLayout characterPanel = new LinearLayout(this);
        characterPanel.setOrientation(LinearLayout.VERTICAL);
        characterPanel.setPadding(dp(14), dp(12), dp(14), dp(12));
        characterPanel.setBackground(shape(0x884A4A4A, 12, 0x66FFFFFF));
        TextView characterTitle = makeText("Выбор персонажа", 16);
        characterTitle.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        characterPanel.addView(characterTitle);

        nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setText("Testik_One");
        nickname.setTextColor(Color.WHITE);
        nickname.setHintTextColor(0xFFDDDDDD);
        nickname.setTextSize(17);
        nickname.setPadding(dp(12), 0, dp(12), 0);
        nickname.setBackground(shape(0x66777777, 10, 0x55FFFFFF));
        LinearLayout.LayoutParams nickParams = new LinearLayout.LayoutParams(-1, dp(52));
        nickParams.topMargin = dp(12);
        characterPanel.addView(nickname, nickParams);

        LinearLayout accountActions = new LinearLayout(this);
        accountActions.setOrientation(LinearLayout.HORIZONTAL);
        TextView create = makeText("+ Создать", 15);
        create.setTypeface(null, Typeface.BOLD);
        create.setBackground(shape(0xFF20A85A, 10, 0x552FFFFFF));
        TextView add = makeText("↗ Добавить аккаунт", 14);
        add.setTypeface(null, Typeface.BOLD);
        add.setBackground(shape(0xFF287BB8, 10, 0x55FFFFFF));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(52), 1);
        ap.rightMargin = dp(8);
        accountActions.addView(create, ap);
        accountActions.addView(add, new LinearLayout.LayoutParams(0, dp(52), 1));
        LinearLayout.LayoutParams accountParams = new LinearLayout.LayoutParams(-1, -2);
        accountParams.topMargin = dp(12);
        characterPanel.addView(accountActions, accountParams);
        create.setOnClickListener(v -> {
            nickname.setText("");
            nickname.requestFocus();
            Toast.makeText(this, "Введи ник нового персонажа", Toast.LENGTH_SHORT).show();
        });
        add.setOnClickListener(v -> Toast.makeText(this, "Добавление аккаунта", Toast.LENGTH_SHORT).show());

        FrameLayout.LayoutParams characterPos = new FrameLayout.LayoutParams(dp(360), -2,
                Gravity.LEFT | Gravity.CENTER_VERTICAL);
        characterPos.setMargins(dp(44), dp(10), 0, dp(30));
        root.addView(characterPanel, characterPos);

        // Center character placeholder; the game client supplies the real 3D character in-game.
        TextView avatar = makeText("♟", 150);
        avatar.setTextColor(0x99FFFFFF);
        avatar.setShadowLayer(dp(12), 0, dp(5), 0xAA000000);
        FrameLayout.LayoutParams avatarPos = new FrameLayout.LayoutParams(dp(220), dp(300),
                Gravity.CENTER);
        avatarPos.leftMargin = dp(40);
        root.addView(avatar, avatarPos);

        // Right-side character statistics.
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.VERTICAL);
        stats.setPadding(dp(12), dp(8), dp(12), dp(8));
        TextView level = makeText("▢ 10  УРОВЕНЬ", 22);
        level.setTypeface(null, Typeface.BOLD);
        level.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        stats.addView(level);
        TextView family = makeText("Семья", 17);
        family.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(42));
        fp.topMargin = dp(12);
        stats.addView(family, fp);
        TextView cashTitle = makeText("Наличные", 17);
        cashTitle.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(34));
        cp.topMargin = dp(8);
        stats.addView(cashTitle, cp);
        TextView cash = makeText("1 000 000 ₽", 21);
        cash.setTypeface(null, Typeface.BOLD);
        cash.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        stats.addView(cash);
        FrameLayout.LayoutParams statsPos = new FrameLayout.LayoutParams(dp(260), -2,
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        statsPos.setMargins(0, 0, dp(54), dp(12));
        root.addView(stats, statsPos);

        // Server selector bottom-left.
        LinearLayout serverPanel = new LinearLayout(this);
        serverPanel.setOrientation(LinearLayout.HORIZONTAL);
        serverPanel.setGravity(Gravity.CENTER_VERTICAL);
        serverPanel.setPadding(dp(12), dp(8), dp(18), dp(8));
        serverPanel.setBackground(shape(0x99303030, 10, 0x55FFFFFF));
        TextView swap = makeText("⇄", 26);
        serverPanel.addView(swap, new LinearLayout.LayoutParams(dp(48), dp(52)));
        LinearLayout serverText = new LinearLayout(this);
        serverText.setOrientation(LinearLayout.VERTICAL);
        TextView serverCaption = makeText("Сервер", 12);
        serverCaption.setGravity(Gravity.LEFT);
        serverButton = makeText("ЗАГРУЗКА СЕРВЕРОВ...", 17);
        serverButton.setTypeface(null, Typeface.BOLD);
        serverButton.setGravity(Gravity.LEFT);
        serverButton.setBackgroundColor(Color.TRANSPARENT);
        serverText.addView(serverCaption);
        serverText.addView(serverButton);
        serverPanel.addView(serverText);
        FrameLayout.LayoutParams serverPos = new FrameLayout.LayoutParams(dp(330), dp(78),
                Gravity.LEFT | Gravity.BOTTOM);
        serverPos.setMargins(dp(44), 0, 0, dp(42));
        root.addView(serverPanel, serverPos);
        serverPanel.setOnClickListener(v -> showServers());
        serverButton.setOnClickListener(v -> showServers());

        // Large red Play button, matching the reference composition.
        TextView play = makeText("ИГРАТЬ", 25);
        play.setTypeface(null, Typeface.BOLD);
        play.setBackground(shape(0xFFE92B12, 24, 0xFFFF9B83));
        play.setElevation(dp(8));
        FrameLayout.LayoutParams playPos = new FrameLayout.LayoutParams(dp(300), dp(112),
                Gravity.RIGHT | Gravity.BOTTOM);
        playPos.setMargins(0, 0, dp(72), dp(42));
        root.addView(play, playPos);
        play.setOnClickListener(v -> showDataScreen());

        setContentView(root);
        applySavedAppearance();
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
