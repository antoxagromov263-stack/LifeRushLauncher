package com.example.liferushlauncher;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(16, 17, 20);
    private static final int PANEL = Color.rgb(29, 31, 37);
    private static final int MUTED = Color.rgb(160, 164, 174);
    private static final int ACCENT = Color.rgb(255, 176, 0);

    private LinearLayout serverList;
    private TextView selectedName;
    private TextView selectedAddress;
    private TextView selectedDescription;
    private Button playButton;
    private List<Server> servers;
    private Server selectedServer;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences("launcher", MODE_PRIVATE);
        buildScreen();
        loadServers();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        scroll.addView(root);

        TextView eyebrow = text("ROLEPLAY • ANDROID LAUNCHER", 11, ACCENT, true);
        eyebrow.setLetterSpacing(0.12f);
        root.addView(eyebrow);

        TextView title = text("LIFE RUSH", 34, Color.WHITE, true);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        title.setPadding(0, dp(7), 0, 0);
        root.addView(title);

        TextView subtitle = text("ВЫБЕРИ СВОЙ СЕРВЕР", 13, MUTED, true);
        subtitle.setPadding(0, dp(4), 0, dp(22));
        root.addView(subtitle);

        TextView section = text("ДОСТУПНЫЕ СЕРВЕРЫ", 12, MUTED, true);
        section.setPadding(0, 0, 0, dp(10));
        root.addView(section);

        serverList = new LinearLayout(this);
        serverList.setOrientation(LinearLayout.VERTICAL);
        root.addView(serverList);

        LinearLayout selectedCard = panel();
        selectedCard.setOrientation(LinearLayout.VERTICAL);
        selectedCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, dp(18), 0, 0);
        root.addView(selectedCard, cardParams);

        TextView selectedLabel = text("ВЫБРАННЫЙ СЕРВЕР", 11, ACCENT, true);
        selectedCard.addView(selectedLabel);

        selectedName = text("Загрузка серверов…", 19, Color.WHITE, true);
        selectedName.setPadding(0, dp(9), 0, dp(3));
        selectedCard.addView(selectedName);

        selectedAddress = text("", 14, MUTED, false);
        selectedCard.addView(selectedAddress);

        selectedDescription = text("", 13, MUTED, false);
        selectedDescription.setPadding(0, dp(7), 0, 0);
        selectedCard.addView(selectedDescription);

        playButton = new Button(this);
        playButton.setText("ИГРАТЬ");
        playButton.setTextColor(Color.BLACK);
        playButton.setTextSize(15);
        playButton.setTypeface(null, Typeface.BOLD);
        playButton.setAllCaps(false);
        playButton.setBackground(background(ACCENT, 14));
        LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        playParams.setMargins(0, dp(16), 0, 0);
        root.addView(playButton, playParams);
        playButton.setOnClickListener(v -> launchGame());

        TextView footer = text("Список серверов загружается из assets/servers.json",
            11, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, 0);
        root.addView(footer);

        setContentView(scroll);
    }

    private void loadServers() {
        try {
            servers = ServerRepository.load(this);
            serverList.removeAllViews();
            if (servers.isEmpty()) {
                selectedName.setText("Нет серверов");
                playButton.setEnabled(false);
                return;
            }

            String savedId = preferences.getString("selected_server", "");
            for (Server server : servers) {
                addServerRow(server);
                if (server.id.equals(savedId)) selectedServer = server;
            }
            if (selectedServer == null) selectedServer = servers.get(0);
            updateSelected();
        } catch (Exception e) {
            selectedName.setText("Ошибка servers.json");
            selectedDescription.setText(e.getMessage() == null ? "Проверь файл конфигурации" : e.getMessage());
            playButton.setEnabled(false);
        }
    }

    private void addServerRow(Server server) {
        LinearLayout row = panel();
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(15), dp(13), dp(15), dp(13));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(9));
        serverList.addView(row, params);

        TextView name = text(server.name, 16, Color.WHITE, true);
        row.addView(name);
        TextView address = text(server.getAddress(), 12, MUTED, false);
        address.setPadding(0, dp(4), 0, 0);
        row.addView(address);
        TextView description = text(server.description, 12, MUTED, false);
        description.setPadding(0, dp(5), 0, 0);
        row.addView(description);

        row.setOnClickListener(v -> {
            selectedServer = server;
            preferences.edit().putString("selected_server", server.id).apply();
            updateSelected();
        });
    }

    private void updateSelected() {
        if (selectedServer == null) return;
        selectedName.setText(selectedServer.name);
        selectedAddress.setText(selectedServer.getAddress());
        selectedDescription.setText(selectedServer.description);
        playButton.setEnabled(true);
    }

    private void launchGame() {
        if (selectedServer == null) return;

        String address = selectedServer.getAddress();
        ClipboardManager clipboard =
            (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Game server", address));

        String packageName = selectedServer.clientPackage;
        if (packageName == null || packageName.trim().isEmpty()
                || packageName.equals("com.example.gameclient")) {
            Toast.makeText(this,
                "Адрес " + address + " скопирован. Укажи package name своего клиента в servers.json.",
                Toast.LENGTH_LONG).show();
            return;
        }

        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launchIntent == null) {
            Toast.makeText(this,
                "Игровой клиент не найден. Адрес сервера скопирован: " + address,
                Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Адрес скопирован: " + address, Toast.LENGTH_SHORT).show();
        try {
            startActivity(launchIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть игровой клиент", Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout panel() {
        LinearLayout layout = new LinearLayout(this);
        layout.setBackground(background(PANEL, 14));
        return layout;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, Typeface.BOLD);
        return view;
    }

    private GradientDrawable background(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
