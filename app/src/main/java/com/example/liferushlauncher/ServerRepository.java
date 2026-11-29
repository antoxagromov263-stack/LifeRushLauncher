package com.example.liferushlauncher;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ServerRepository {

    public static List<Server> getServers(Context context) {
        List<Server> servers = new ArrayList<>();

        try {
            InputStream input = context.getAssets()
                .open("servers.json");

            byte[] data = new byte[input.available()];
            input.read(data);
            input.close();

            String json = new String(
                data, StandardCharsets.UTF_8
            );

            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                String name = object.getString("name");
                String address = object.getString("address");

                servers.add(new Server(name, address));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return servers;
    }
}
