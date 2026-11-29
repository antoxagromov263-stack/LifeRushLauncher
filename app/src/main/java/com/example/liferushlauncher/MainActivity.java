package com.example.liferushlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import android.view.View;
import java.util.List;

public class MainActivity extends Activity {

    private EditText nickname;
    private TextView serverButton;
    private Server selectedServer;
    private List<Server> servers;

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, 0x557FFFFFFF);
        return d;
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private TextView button(String value, int color) {
        TextView t = text(value, 16);
        t.setTypeface(null, Typeface.BOLD);
        t.setBackground(bg(color, 18));
        t.setPadding(18, 12, 18, 12);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        servers = ServerRepository.getServers();
        if (!servers.isEmpty()) selectedServer = servers.get(0);

        FrameLayout root = new FrameLayout(this);
        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{0xFF101827, 0xFF29394D, 0xFF111827}
        );
        root.setBackground(background);

        // Ник сверху слева
        LinearLayout nickBox = new LinearLayout(this);
        nickBox.setOrientation(1);
        nickBox.setPadding(14, 8, 14, 8);
        nickBox.setBackground(bg(0x66465365, 16));

        TextView caption = text("ИГРОВОЙ НИК", 10);
        caption.setGravity(Gravity.LEFT);
        nickBox.addView(caption);

        nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextColor(Color.WHITE);
        nickname.setHintTextColor(0xFFAAAAAA);
        nickname.setHint("Введите ник");
        nickname.setTextSize(15);
        nickname.setBackgroundColor(Color.TRANSPARENT);
        nickBox.addView(nickname);

        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(
            220, 75, Gravity.TOP | Gravity.LEFT);
        np.setMargins(22, 18, 0, 0);
        root.addView(nickBox, np);

        // Социальные иконки слева
        LinearLayout socials = new LinearLayout(this);
        socials.setOrientation(1);

        String[] names = {"VK", "TG", "DC"};

        for (String name : names) {
            TextView social = button(name, 0xAA46566B);
            LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(55, 48);
            sp.bottomMargin = 12;
            socials.addView(social, sp);
            social.setOnClickListener(v ->
                Toast.makeText(this, name, Toast.LENGTH_SHORT).show());
        }

        FrameLayout.LayoutParams socialParams =
            new FrameLayout.LayoutParams(65, -2,
                Gravity.LEFT | Gravity.CENTER_VERTICAL);
        socialParams.leftMargin = 22;
        root.addView(socials, socialParams);

        // Название по центру
        LinearLayout logo = new LinearLayout(this);
        logo.setOrientation(1);
        logo.setGravity(Gravity.CENTER);

        TextView title = text("LIFE RUSH", 38);
        title.setTypeface(null, Typeface.BOLD);
        logo.addView(title);

        TextView subtitle = text("ТВОЯ ИГРА. ТВОИ ПРАВИЛА.", 12);
        logo.addView(subtitle);

        FrameLayout.LayoutParams lp =
            new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
        lp.leftMargin = 90;
        lp.rightMargin = 240;
        root.addView(logo, lp);

        // Выбор сервера и кнопка играть справа снизу
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(1);
        controls.setGravity(Gravity.CENTER);

        serverButton = button(
            selectedServer == null ? "ВЫБРАТЬ СЕРВЕР ▼"
                : selectedServer.getName() + " ▼",
            0xAA596779
        );

        controls.addView(serverButton,
            new LinearLayout.LayoutParams(230, 52));

        serverButton.setOnClickListener(v -> showServers());

        TextView play = button("▶  ИГРАТЬ", 0xFF27A96B);
        play.setTextSize(19);

        LinearLayout.LayoutParams pp =
            new LinearLayout.LayoutParams(230, 60);
        pp.topMargin = 12;
        controls.addView(play, pp);

        play.setOnClickListener(v -> {
            String nick = nickname.getText().toString().trim();

            if (nick.isEmpty()) {
                nickname.setError("Введите ник");
                return;
            }

            if (selectedServer == null) {
                Toast.makeText(this, "Выберите сервер",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this,
                "Выбран сервер: " + selectedServer.getName(),
                Toast.LENGTH_LONG).show();
        });

        FrameLayout.LayoutParams cp =
            new FrameLayout.LayoutParams(-2, -2,
                Gravity.RIGHT | Gravity.BOTTOM);
        cp.setMargins(0, 0, 26, 22);
        root.addView(controls, cp);

        setContentView(root);
    }

    private void showServers() {
        String[] items = new String[servers.size()];

        for (int i = 0; i < servers.size(); i++) {
            Server s = servers.get(i);
            items[i] = s.getName() + "  —  " + s.getAddress();
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("ВЫБОР СЕРВЕРА")
            .setItems(items, (d, which) -> {
                selectedServer = servers.get(which);
                serverButton.setText(selectedServer.getName() + " ▼");
            })
            .setNegativeButton("ЗАКРЫТЬ", null)
            .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                bg(0xEE293442, 20));
        }
    }
    }
