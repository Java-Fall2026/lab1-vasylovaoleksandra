package ua.fitness.storage;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public final class MapperFactory {
    private MapperFactory() {}

    public static ObjectMapper create(DataFormat format) {
        ObjectMapper mapper=switch(format) {
            case JSON -> new ObjectMapper();
            case YAML -> new ObjectMapper(new YAMLFactory());
        };
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }
}