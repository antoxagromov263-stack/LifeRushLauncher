package com.example.liferushlauncher;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerRepository {

    private static final String SERVERS_URL =
        "https://raw.githubusercontent.com/antoxagromov263-stack/LifeRushLauncher/crmp-client-integration/app/src/main/assets/servers.json";

    private static final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    public interface Callback {
        void onLoaded(List<Server> servers);
    }

    public static void loadServers(Callback callback) {
        executor.execute(() -> {
            List<Server> servers = new ArrayList<>();
            HttpURLConnection connection = null;

            try {
                URL url = new URL(SERVERS_URL);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    StringBuilder json = new StringBuilder();

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                connection.getInputStream(),
                                StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            json.append(line);
                        }
                    }

                    String payload = json.toString().trim();
                    JSONArray array;

                    if (payload.startsWith("[")) {
                        array = new JSONArray(payload);
                    } else {
                        JSONObject root = new JSONObject(payload);
                        array = root.getJSONArray("servers");
                    }

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject object = array.optJSONObject(i);
                        if (object == null) {
                            continue;
                        }

                        String name = object.optString("name", "").trim();
                        String address = object.optString("address", "").trim();

                        if (address.isEmpty()) {
                            String host = object.optString("host", "").trim();
                            int port = object.optInt("port", 0);
                            if (!host.isEmpty()) {
                                address = port > 0 ? host + ":" + port : host;
                            }
                        }

                        if (!name.isEmpty() && !address.isEmpty()) {
                            servers.add(new Server(name, address));
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

            List<Server> result = servers;
            new Handler(Looper.getMainLooper()).post(
                () -> callback.onLoaded(result)
            );
        });
    }
}
