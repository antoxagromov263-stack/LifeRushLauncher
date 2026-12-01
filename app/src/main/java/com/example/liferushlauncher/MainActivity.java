package com.example.liferushlauncher;

import android.app.Activity;
import android.content.Intent;
import com.samp.mobile.game.SAMP;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private EditText nickname;
    private TextView serverButton;
    private Server selectedServer;
    private List<Server> servers = new ArrayList<>();

    private int dp(float value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(
        int color, int radius, int strokeColor) {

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

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF151719);

        LinearLayout nickBox = new LinearLayout(this);
        nickBox.setOrientation(LinearLayout.VERTICAL);
        nickBox.setPadding(dp(14), dp(8), dp(14), dp(8));
        nickBox.setBackground(
            shape(0xFF303336, 12, 0x55777777)
        );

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

        nickBox.addView(nickname,
            new LinearLayout.LayoutParams(-1, dp(36))
        );

        FrameLayout.LayoutParams np =
            new FrameLayout.LayoutParams(
                dp(230), dp(76),
                Gravity.TOP | Gravity.LEFT
            );

        np.setMargins(dp(24), dp(42), 0, 0);
        root.addView(nickBox, np);

        LinearLayout socials = new LinearLayout(this);
        socials.setOrientation(LinearLayout.HORIZONTAL);
        socials.setGravity(Gravity.CENTER);

        String[] names = {"VK", "TG", "DC"};

        for (String name : names) {
            TextView social = makeText(name, 14);
            social.setTypeface(null, Typeface.BOLD);
            social.setBackground(
                shape(0xFF34383B, 10, 0x66777777)
            );

            LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(
                    dp(48), dp(48)
                );

            sp.rightMargin = dp(10);
            socials.addView(social, sp);
        }

        FrameLayout.LayoutParams socialParams =
            new FrameLayout.LayoutParams(
                -2, -2,
                Gravity.LEFT | Gravity.BOTTOM
            );

        socialParams.setMargins( dp(24), 0, 0, dp(24));
        root.addView(socials, socialParams);

        LinearLayout logo = new LinearLayout(this);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.setGravity(Gravity.CENTER);

        TextView title = makeText("LIFE RUSH", 38);
        title.setTypeface(null, Typeface.BOLD);
        logo.addView(title);

        TextView subtitle =
            makeText("ТВОЯ ИГРА. ТВОИ ПРАВИЛА.", 11);

        subtitle.setTextColor(0xFF999999);
        logo.addView(subtitle);

        FrameLayout.LayoutParams lp =
            new FrameLayout.LayoutParams(
                -1, -2, Gravity.CENTER
            );

        lp.leftMargin = dp(100);
        lp.rightMargin = dp(245);
        root.addView(logo, lp);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER);

        serverButton = makeText("ЗАГРУЗКА СЕРВЕРОВ...", 14);
        serverButton.setTypeface(null, Typeface.BOLD);
        serverButton.setBackground(
            shape(0xCC45494D, 16, 0x66FFFFFF)
        );
        serverButton.setElevation(dp(4));

        controls.addView(
            serverButton,
            new LinearLayout.LayoutParams(
                dp(230), dp(52)
            )
        );

        serverButton.setOnClickListener(v -> showServers());

        TextView play = makeText("▶  ИГРАТЬ", 19);
        play.setTypeface(null, Typeface.BOLD);

        GradientDrawable glass = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {
                0xAAFFFFFF,
                0x663DDBA0,
                0xCC168B60
            }
        );

        glass.setCornerRadius(dp(35));
        glass.setStroke(dp(2), 0xCCFFFFFF);

        play.setBackground(glass);
        play.setElevation(dp(9));

        LinearLayout.LayoutParams pp =
            new LinearLayout.LayoutParams(
                dp(230), dp(66)
            );

        pp.topMargin = dp(13);
        controls.addView(play, pp);

        play.setOnClickListener(v -> {
            String nick = nickname.getText()
                .toString().trim();

            if (nick.isEmpty()) {
                nickname.setError("Введите ник");
                return;
            }

            if (selectedServer == null) {
                Toast.makeText(
                    this,
                    "Сервер не выбран",
                    Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent gameIntent = new Intent(this, SAMP.class);
            gameIntent.putExtra("nickname", nick);
            gameIntent.putExtra("server_address", selectedServer.getAddress());
            gameIntent.putExtra("server_name", selectedServer.getName());
            startActivity(gameIntent);
        });

        FrameLayout.LayoutParams cp =
            new FrameLayout.LayoutParams(
                -2, -2,
                Gravity.RIGHT | Gravity.BOTTOM
            );

        cp.setMargins(0, 0, dp(26), dp(24));
        root.addView(controls, cp);

        setContentView(root);

        loadServerList();
    }

    private void loadServerList() {
        serverButton.setText("ЗАГРУЗКА СЕРВЕРОВ...");

        ServerRepository.loadServers(loadedServers -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }

            if (loadedServers.isEmpty()) {
                serverButton.setText("СЕРВЕРЫ НЕ ЗАГРУЖЕНЫ");
                Toast.makeText(
                    this,
                    "Не удалось загрузить список серверов",
                    Toast.LENGTH_LONG
                ).show();
                return;
            }

            servers = loadedServers;
            selectedServer = servers.get(0);

            serverButton.setText(
                selectedServer.getName() + "  ▼"
            );

            Toast.makeText(
                this,
                "Список серверов загружен",
                Toast.LENGTH_SHORT
            ).show();
        });
    }

    private void showServers() {
        if (servers.isEmpty()) {
            Toast.makeText(
                this,
                "Список серверов пока пуст",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String[] items = new String[servers.size()];

        for (int i = 0; i < servers.size(); i++) {
            Server s = servers.get(i);
            items[i] = s.getName() +
                "\n" + s.getAddress();
        }

        AlertDialog dialog =
            new AlertDialog.Builder(this)
                .setTitle("ВЫБОР СЕРВЕРА")
                .setItems(items, (d, which) -> {
                    selectedServer = servers.get(which);
                    serverButton.setText(
                        selectedServer.getName() + "  ▼"
                    );
                })
                .setNegativeButton("ЗАКРЫТЬ", null)
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                shape(0xFF303438, 18, 0x66FFFFFF)
            );
        }
    }
}
