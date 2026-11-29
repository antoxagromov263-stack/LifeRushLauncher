package com.example.liferushlauncher;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;

import java.io.InputStream;

public final class ThemeManager {

    private static final String PREFS = "launcher_theme";
    private static final String FOLDER_URI = "folder_uri";

    private ThemeManager() {
    }

    public static void saveFolder(Context context, Intent data) {
        if (data == null || data.getData() == null) {
            return;
        }

        Uri uri = data.getData();

        int flags = data.getFlags()
                & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

        context.getContentResolver()
                .takePersistableUriPermission(uri, flags);

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(FOLDER_URI, uri.toString())
                .apply();
    }

    public static Bitmap loadImage(Context context, String fileName) {
        String saved = context.getSharedPreferences(
                PREFS, Context.MODE_PRIVATE
        ).getString(FOLDER_URI, null);

        if (saved == null) {
            return null;
        }

        try {
            Uri folderUri = Uri.parse(saved);
            DocumentFile folder =
                    DocumentFile.fromTreeUri(context, folderUri);

            if (folder == null || !folder.isDirectory()) {
                return null;
            }

            DocumentFile file = folder.findFile(fileName);

            if (file == null || !file.isFile()) {
                return null;
            }

            try (InputStream input = context.getContentResolver()
                    .openInputStream(file.getUri())) {
                return input == null
                        ? null
                        : BitmapFactory.decodeStream(input);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
