package ua.fitness.storage;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Validator;
import ua.fitness.repository.GenericRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class DataLoader {
    private static final Logger log=LoggerFactory.getLogger(DataLoader.class);
    private final Validator validator;

    public DataLoader(Validator validator) {
        this.validator=validator;
    }

    public <T> LoadResult load(Path file,FileStorage<T> storage,GenericRepository<T> repo) {
        List<RejectedRecord> rejected=new ArrayList<>();
        int read=0,added=0;

        try {
            List<JsonNode> rows=storage.readRows(file);
            read=rows.size();

            for(int i=0;i<rows.size();i++) {
                int number=i+1;
                List<String> problems=new ArrayList<>();

                try {
                    T item=storage.decode(file,rows.get(i));
                    validator.validate(item).forEach(v->
                            problems.add(v.getPropertyPath()+": "+v.getMessage()));

                    if(problems.isEmpty()) {
                        if(repo.add(item))
                            added++;
                        else
                            problems.add("identity: Duplicate identity");
                    }
                } catch(IOException | IllegalArgumentException e) {
                    problems.add("record: "+e.getMessage());
                }

                if(!problems.isEmpty()) {
                    rejected.add(new RejectedRecord(number,problems));
                    log.warn("Rejected record {} in {}: {}",number,file,problems);
                }
            }
        } catch(IOException | IllegalArgumentException | SecurityException e) {
            rejected.add(new RejectedRecord(0,List.of("file: "+e.getMessage())));
            log.error("Cannot load file: {}",file,e);
        }

        log.info("File {}: read={}, added={}, rejected={}",file,read,added,rejected.size());
        return new LoadResult(read,added,rejected);
    }
}