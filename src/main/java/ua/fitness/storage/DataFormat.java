package ua.fitness.storage;

import java.nio.file.Path;
import java.util.Locale;

public enum DataFormat {
    JSON,YAML;

    public static DataFormat fromPath(Path file) {
        String name=file.toString().toLowerCase(Locale.ROOT);
        if(name.endsWith(".json")) return JSON;
        if(name.endsWith(".yaml") || name.endsWith(".yml")) return YAML;
        throw new IllegalArgumentException("Unknown file extension: "+file);
    }
}