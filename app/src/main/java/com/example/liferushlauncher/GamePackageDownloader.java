package com.example.liferushlauncher;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Downloads a redistributable game-support package described by an HTTPS JSON manifest.
 * The manifest must be hosted by the project owner and must only reference files they
 * are authorized to distribute. It deliberately contains no built-in GTA download URL.
 */
public final class GamePackageDownloader {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final long MAX_ARCHIVE_BYTES = 3L * 1024L * 1024L * 1024L;
    private static final long MAX_EXTRACTED_BYTES = 5L * 1024L * 1024L * 1024L;
    private static final int MAX_ENTRIES = 50000;

    public interface Callback {
        void onProgress(int percent, String message);
        void onFinished(boolean success, String message);
    }

    private GamePackageDownloader() {}

    public static void download(Context context, String manifestUrl, Callback callback) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            boolean ok = false;
            String message;
            File archive = new File(app.getCacheDir(), "game-package.zip.part");
            try {
                JSONObject manifest = readManifest(manifestUrl);
                String packageUrl = requireHttps(manifest.getString("url"));
                String expectedSha = manifest.getString("sha256").toLowerCase(Locale.ROOT);
                if (!expectedSha.matches("[a-f0-9]{64}")) {
                    throw new IllegalArgumentException("В манифесте неверный SHA-256");
                }
                long expectedSize = manifest.optLong("size", -1L);
                if (expectedSize <= 0 || expectedSize > MAX_ARCHIVE_BYTES) {
                    throw new IllegalArgumentException("Размер пакета в манифесте неверный");
                }

                postProgress(callback, 0, "Подключение к серверу...");
                downloadArchive(packageUrl, archive, expectedSize, callback);
                postProgress(callback, 90, "Проверка контрольной суммы...");
                String actualSha = sha256(archive);
                if (!expectedSha.equals(actualSha)) {
                    throw new SecurityException("SHA-256 не совпадает. Архив отклонён.");
                }

                postProgress(callback, 95, "Распаковка игровых файлов...");
                File staging = new File(app.getFilesDir(), "game-package-staging");
                deleteRecursively(staging);
                if (!staging.mkdirs() && !staging.isDirectory()) {
                    throw new IllegalStateException("Не удалось создать временную папку");
                }
                extractSafely(archive, staging);

                // Reject incomplete or incorrectly structured archives before touching
                // the existing game directory. This prevents a bad package from
                // partially overwriting a previously working installation.
                if (!GameDataInstaller.isInstalledAt(staging)) {
                    throw new IllegalStateException("В архиве не найдены обязательные файлы models/gta3.img и data/handling.cfg");
                }

                File target = GameDataInstaller.getGameDirectory(app);
                if (!target.exists() && !target.mkdirs()) {
                    throw new IllegalStateException("Не удалось создать папку игры");
                }
                copyTree(staging, target);
                deleteRecursively(staging);
                if (!GameDataInstaller.isInstalled(app)) {
                    throw new IllegalStateException("После установки обязательные игровые файлы не прошли проверку");
                }
                ok = true;
                message = "Пакет проверен и установлен.";
            } catch (Exception e) {
                message = "Загрузка не выполнена: " + e.getMessage();
            } finally {
                // Keep no partial download after success or failure.
                //noinspection ResultOfMethodCallIgnored
                archive.delete();
            }
            final boolean result = ok;
            final String resultMessage = message;
            MAIN.post(() -> callback.onFinished(result, resultMessage));
        });
    }

    private static JSONObject readManifest(String manifestUrl) throws Exception {
        HttpURLConnection c = open(requireHttps(manifestUrl));
        try (InputStream in = new BufferedInputStream(c.getInputStream())) {
            byte[] data = readLimited(in, 64 * 1024);
            return new JSONObject(new String(data, java.nio.charset.StandardCharsets.UTF_8));
        } finally {
            c.disconnect();
        }
    }

    private static String requireHttps(String value) throws Exception {
        URL url = new URL(value);
        if (!"https".equalsIgnoreCase(url.getProtocol()) || url.getHost() == null
                || url.getUserInfo() != null) {
            throw new SecurityException("Разрешены только HTTPS-ссылки без логина и пароля");
        }
        return url.toString();
    }

    private static HttpURLConnection open(String value) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(value).openConnection();
        c.setConnectTimeout(CONNECT_TIMEOUT_MS);
        c.setReadTimeout(READ_TIMEOUT_MS);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "LifeRushLauncher/1.0");
        int status = c.getResponseCode();
        if (status < 200 || status >= 300) {
            c.disconnect();
            throw new IllegalStateException("Сервер ответил HTTP " + status);
        }
        if (!"https".equalsIgnoreCase(c.getURL().getProtocol())) {
            c.disconnect();
            throw new SecurityException("CDN перенаправил запрос на небезопасный HTTP-адрес");
        }
        return c;
    }

    private static void downloadArchive(String url, File target, long expectedSize,
                                        Callback callback) throws Exception {
        HttpURLConnection c = open(url);
        try (InputStream in = new BufferedInputStream(c.getInputStream());
             FileOutputStream file = new FileOutputStream(target);
             BufferedOutputStream out = new BufferedOutputStream(file)) {
            byte[] buffer = new byte[64 * 1024];
            long total = 0;
            int count;
            while ((count = in.read(buffer)) != -1) {
                total += count;
                if (total > MAX_ARCHIVE_BYTES || total > expectedSize) {
                    throw new IllegalStateException("Архив превышает заявленный размер");
                }
                out.write(buffer, 0, count);
                int progress = (int) Math.min(88, total * 88 / expectedSize);
                postProgress(callback, progress, "Скачано: " + formatMegabytes(total) + " МБ из " + formatMegabytes(expectedSize) + " МБ");
            }
            out.flush();
            file.getFD().sync();
            if (total != expectedSize) {
                throw new IllegalStateException("Размер архива не совпадает с манифестом");
            }
        } finally {
            c.disconnect();
        }
    }

    private static void extractSafely(File archive, File destination) throws Exception {
        String root = destination.getCanonicalPath() + File.separator;
        long total = 0;
        int entries = 0;
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(archive)))) {
            ZipEntry entry;
            byte[] buffer = new byte[64 * 1024];
            while ((entry = zip.getNextEntry()) != null) {
                if (++entries > MAX_ENTRIES) throw new IllegalStateException("Слишком много файлов в архиве");
                File output = new File(destination, entry.getName());
                String canonical = output.getCanonicalPath();
                if (!canonical.startsWith(root)) throw new SecurityException("Недопустимый путь в ZIP");
                if (entry.isDirectory()) {
                    if (!output.mkdirs() && !output.isDirectory()) throw new IllegalStateException("Не удалось создать папку");
                } else {
                    File parent = output.getParentFile();
                    if (parent != null && !parent.mkdirs() && !parent.isDirectory()) {
                        throw new IllegalStateException("Не удалось создать папку файла");
                    }
                    try (FileOutputStream stream = new FileOutputStream(output)) {
                        int count;
                        while ((count = zip.read(buffer)) != -1) {
                            total += count;
                            if (total > MAX_EXTRACTED_BYTES) throw new IllegalStateException("Распакованный пакет слишком большой");
                            stream.write(buffer, 0, count);
                        }
                        stream.getFD().sync();
                    }
                }
                zip.closeEntry();
            }
        }
    }

    private static String formatMegabytes(long bytes) {
        return String.format(Locale.ROOT, "%.2f", bytes / (1024.0 * 1024.0));
    }

    private static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = in.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        StringBuilder result = new StringBuilder();
        for (byte b : digest.digest()) result.append(String.format(Locale.ROOT, "%02x", b & 0xff));
        return result.toString();
    }

    private static byte[] readLimited(InputStream in, int limit) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        while ((count = in.read(buffer)) != -1) {
            if (out.size() + count > limit) throw new IllegalStateException("Манифест слишком большой");
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    private static void copyTree(File source, File target) throws Exception {
        File[] children = source.listFiles();
        if (children == null) return;
        for (File child : children) {
            File dest = new File(target, child.getName());
            if (child.isDirectory()) {
                if (!dest.mkdirs() && !dest.isDirectory()) throw new IllegalStateException("Не удалось создать " + dest.getName());
                copyTree(child, dest);
            } else {
                try (InputStream in = new FileInputStream(child); FileOutputStream out = new FileOutputStream(dest)) {
                    byte[] buffer = new byte[64 * 1024];
                    int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                    out.getFD().sync();
                }
            }
        }
    }

    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) deleteRecursively(child);
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private static void postProgress(Callback callback, int percent, String message) {
        MAIN.post(() -> callback.onProgress(percent, message));
    }
}
