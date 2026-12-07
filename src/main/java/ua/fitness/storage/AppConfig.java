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

    public Path getPath(String key) {
        String value=properties.getProperty(key);
        if(value==null || value.isBlank())
            throw new IllegalArgumentException("Missing property: "+key);
        return Path.of(value.trim());
    }
}