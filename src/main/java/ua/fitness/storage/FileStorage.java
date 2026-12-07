package ua.fitness.storage;

import com.fasterxml.jackson.databind.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class FileStorage<T> {
    private final Class<T> type;

    public FileStorage(Class<T> type) {
        this.type=type;
    }

    private ObjectMapper mapper(Path file) {
        return MapperFactory.create(DataFormat.fromPath(file));
    }

    List<JsonNode> readRows(Path file) throws IOException {
        JsonNode root=mapper(file).readTree(file.toFile());
        if(root==null || !root.isArray())
            throw new IOException("Expected an array of objects");
        List<JsonNode> rows=new ArrayList<>();
        root.forEach(rows::add);
        return rows;
    }

    T decode(Path file,JsonNode node) throws IOException {
        if(!node.isObject())
            throw new IOException("Expected an object");
        return mapper(file).treeToValue(node,type);
    }

    public List<T> load(Path file) throws IOException {
        List<T> items=new ArrayList<>();
        for(JsonNode node:readRows(file))
            items.add(decode(file,node));
        return items;
    }

    public void save(Path file,List<T> items) throws IOException {
        mapper(file).writerWithDefaultPrettyPrinter().writeValue(file.toFile(),items);
    }
}