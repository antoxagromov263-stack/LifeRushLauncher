package com.example.liferushlauncher;

import java.util.ArrayList;
import java.util.List;

public class ServerRepository {

    public static List<Server> getServers() {
        List<Server> servers = new ArrayList<>();

        servers.add(new Server("Server 1", "play.example.com"));
        servers.add(new Server("Server 2", "mc.example.com"));

        return servers;
    }
}
