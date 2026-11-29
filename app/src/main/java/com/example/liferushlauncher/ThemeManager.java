package com.example.liferushlauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.InputStream;

public class ThemeManager {

    private static final String PREFS = "launcher_theme";
    private static final String FOLDER_URI = "folder_uri";

    public static void saveFolder(Context context, Uri uri) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(FOLDER_URI, uri.toString())
                .apply();

        context.getContentResolver()
                .takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
    }

    public static Bitmap loadImage(Context context, String fileName) {
        String saved = context.getSharedPreferences(
                PREFS, Context.MODE_PRIVATE
        ).getString(FOLDER_URI, null);

        if (saved == null) return null;

        try {
            Uri folder = Uri.parse(saved);

            Uri file = android.provider.DocumentsContract
                    .buildDocumentUriUsingTree(
                            folder,
                            android.provider.DocumentsContract
                                    .getTreeDocumentId(folder)
                                    + "/" + fileName
                    );

            try (InputStream input = context.getContentResolver()
                    .openInputStream(file)) {
                return BitmapFactory.decodeStream(input);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
