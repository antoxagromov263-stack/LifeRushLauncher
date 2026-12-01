package com.example.liferushlauncher;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Downloads a small selection of Kenney CC0 art for the setup screen only.
 * These files are visual assets, not GTA:SA game data. */
public final class CC0AssetInstaller {
    private static final String REVISION = "3694c6879e487c108f55677be7dd2ca75b07cc3b";
    private static final String BASE =
            "https://raw.githubusercontent.com/shorepine/kenney/" + REVISION + "/";
    private static final String[] PATHS = {
            "2d/Background%20Elements%20Remastered/Backgrounds/backgroundColorForest.png",
            "2d/Background%20Elements%20Remastered/Retina/house1.png",
            "2d/Background%20Elements%20Remastered/Retina/treePalm.png",
            "2d/Background%20Elements%20Remastered/Retina/cloud1.png"
    };
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onFinished(boolean success, File background, String message);
    }

    private CC0AssetInstaller() {}

    public static File getBackground(Context context) {
        return new File(new File(context.getFilesDir(), "cc0-assets"), "backgroundColorForest.png");
    }

    public static void ensureInstalled(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            File directory = new File(app.getFilesDir(), "cc0-assets");
            boolean success = true;
            String message = "CC0 assets already available.";
            try {
                if (!directory.exists() && !directory.mkdirs()) {
                    throw new IllegalStateException("Cannot create asset directory");
                }
                String[] names = {"backgroundColorForest.png", "house1.png", "treePalm.png", "cloud1.png"};
                for (int i = 0; i < PATHS.length; i++) {
                    File target = new File(directory, names[i]);
                    if (target.isFile() && target.length() > 1000) continue;
                    HttpURLConnection connection = (HttpURLConnection) new URL(BASE + PATHS[i]).openConnection();
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(30000);
                    connection.setInstanceFollowRedirects(true);
                    connection.setRequestProperty("User-Agent", "LifeRushLauncher/1.0");
                    try {
                        int status = connection.getResponseCode();
                        if (status != HttpURLConnection.HTTP_OK) {
                            throw new IllegalStateException("Asset server returned HTTP " + status);
                        }
                        File temp = new File(directory, names[i] + ".part");
                        try (InputStream input = connection.getInputStream();
                             FileOutputStream output = new FileOutputStream(temp)) {
                            byte[] buffer = new byte[16 * 1024];
                            int count;
                            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                            output.getFD().sync();
                        }
                        if (temp.length() < 1000 || !temp.renameTo(target)) {
                            temp.delete();
                            throw new IllegalStateException("Downloaded asset is incomplete");
                        }
                    } finally {
                        connection.disconnect();
                    }
                }
                message = "Downloaded 4 CC0 visual assets from Kenney.";
            } catch (Exception e) {
                success = false;
                message = "CC0 visual assets download failed: " + e.getMessage();
            }
            final boolean result = success;
            final String details = message;
            MAIN.post(() -> callback.onFinished(result, getBackground(app), details));
        });
    }
}
