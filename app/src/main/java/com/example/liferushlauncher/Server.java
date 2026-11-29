package com.example.liferushlauncher;

public class Server {
    private final String name;
    private final String address;

    public Server(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }
}
