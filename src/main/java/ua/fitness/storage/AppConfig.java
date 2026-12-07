package ua.fitness.storage;

import java.io.*;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfig {
    private final Properties properties;

    public AppConfig(Properties properties) {
        this.properties=properties;
    }

    public static AppConfig load() throws IOException {
        Properties properties=new Properties();
        try(InputStream input=AppConfig.class.getResourceAsStream("/app.properties")) {
            if(input==null)
                throw new IOException("Configuration resource not found");
            properties.load(input);
        }
        return new AppConfig(properties);
    }

    public String get(String key) {
        String value=properties.getProperty(key);
        if(value==null || value.isBlank())
            throw new IllegalArgumentException("Missing property: "+key);
        return value.trim();
    }

    public Path getPath(String key) {
        return Path.of(get(key));
    }

    public int getPort() {
        int port=Integer.parseInt(get("server.port"));
        if(port<0 || port>65535)
            throw new IllegalArgumentException("Invalid server.port");
        return port;
    }
}