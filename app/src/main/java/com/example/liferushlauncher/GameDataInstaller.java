package com.example.liferushlauncher;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.documentfile.provider.DocumentFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Imports game files selected by the user into the directory used by WarMedia. */
public final class GameDataInstaller {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public interface Callback {
        void onFinished(boolean installed, String message);
    }

    private GameDataInstaller() {}

    public static File getGameDirectory(Context context) {
        File directory = context.getExternalFilesDir(null);
        return directory != null ? directory : context.getFilesDir();
    }

    public static boolean isInstalled(Context context) {
        return isInstalledAt(getGameDirectory(context));
    }

    /** Basic sentinel-file check against an arbitrary directory, including an extracted staging tree. */
    public static boolean isInstalledAt(File root) {
        File modelInModels = new File(root, "models/gta3.img");
        File modelAtRoot = new File(root, "gta3.img");
        File handling = new File(root, "data/handling.cfg");
        boolean modelExists = (modelInModels.isFile() && modelInModels.length() > 1024 * 1024)
                || (modelAtRoot.isFile() && modelAtRoot.length() > 1024 * 1024);
        return modelExists && handling.isFile() && handling.length() > 256;
    }

    public static void importFolder(Context context, Uri treeUri, Callback callback) {
        Context appContext = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            String result;
            boolean success = false;
            try {
                DocumentFile source = DocumentFile.fromTreeUri(appContext, treeUri);
                if (source == null || !source.isDirectory()) {
                    throw new IllegalStateException("Не удалось открыть выбранную папку.");
                }

                File destination = getGameDirectory(appContext);
                if (!destination.exists() && !destination.mkdirs()) {
                    throw new IllegalStateException("Не удалось создать папку игровых данных.");
                }

                copyDirectory(appContext, source, destination);
                success = isInstalled(appContext);
                result = success
                        ? "Игровые файлы скопированы и базовая проверка пройдена."
                        : "Файлы скопированы, но не найдены models/gta3.img и data/handling.cfg. Выбери папку с полной распакованной GTA:SA.";
            } catch (Exception e) {
                result = "Не удалось импортировать файлы: " + e.getMessage();
            }

            final boolean finalSuccess = success;
            final String finalMessage = result;
            new Handler(Looper.getMainLooper()).post(
                    () -> callback.onFinished(finalSuccess, finalMessage));
        });
    }

    private static void copyDirectory(Context context, DocumentFile source, File destination)
            throws Exception {
        for (DocumentFile child : source.listFiles()) {
            String name = child.getName();
            if (name == null || name.isEmpty() || name.equals(".") || name.equals("..")) {
                continue;
            }

            File target = new File(destination, name);
            String base = destination.getCanonicalPath() + File.separator;
            if (!target.getCanonicalPath().startsWith(base)) {
                throw new SecurityException("Недопустимое имя файла: " + name);
            }

            if (child.isDirectory()) {
                if (!target.exists() && !target.mkdirs()) {
                    throw new IllegalStateException("Не удалось создать " + name);
                }
                copyDirectory(context, child, target);
            } else if (child.isFile()) {
                File parent = target.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw new IllegalStateException("Не удалось создать папку для " + name);
                }
                try (InputStream input = context.getContentResolver().openInputStream(child.getUri());
                     FileOutputStream output = new FileOutputStream(target)) {
                    if (input == null) {
                        throw new IllegalStateException("Не удалось прочитать " + name);
                    }
                    byte[] buffer = new byte[64 * 1024];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                    output.getFD().sync();
                }
            }
        }
    }
}
