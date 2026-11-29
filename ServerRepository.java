package com.example.liferushlauncher;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ServerRepository {
    private ServerRepository() {}

    public static List<Server> load(Context context) throws Exception {
        List<Server> result = new ArrayList<>();
        try (InputStream input = context.getAssets().open("servers.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            JSONObject root = new JSONObject(
                new String(output.toByteArray(), StandardCharsets.UTF_8)
            );
            JSONArray servers = root.getJSONArray("servers");
            for (int i = 0; i < servers.length(); i++) {
                JSONObject item = servers.getJSONObject(i);
                result.add(new Server(
                    item.optString("id", "server-" + i),
                    item.optString("name", "Server " + (i + 1)),
                    item.getString("host"),
                    item.getInt("port"),
                    item.optString("description", ""),
                    item.optString("client_package", "")
                ));
            }
        }
        return result;
    }
}
