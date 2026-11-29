package com.example.liferushlauncher;

public class Server {
    public final String id;
    public final String name;
    public final String host;
    public final int port;
    public final String description;
    public final String clientPackage;

    public Server(String id, String name, String host, int port,
                  String description, String clientPackage) {
        this.id = id;
        this.name = name;
        this.host = host;
        this.port = port;
        this.description = description;
        this.clientPackage = clientPackage;
    }

    public String getAddress() {
        return host + ":" + port;
    }
}
