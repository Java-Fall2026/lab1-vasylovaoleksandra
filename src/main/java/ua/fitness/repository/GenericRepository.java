package ua.fitness.repository;

import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GenericRepository<T> {
    private static final Logger log=LoggerFactory.getLogger(GenericRepository.class);
    private final Map<String,T> items=new LinkedHashMap<>();
    private final IdentityExtractor<T> extractor;

    public GenericRepository(IdentityExtractor<T> extractor) {
        this.extractor=Objects.requireNonNull(extractor);
    }

    public boolean add(T object) {
        String id=extractor.extract(object);
        if(items.containsKey(id)) {
            log.warn("Duplicate identity: {}",id);
            return false;
        }
        items.put(id,object);
        log.info("Added object: {}",object);
        return true;
    }

    public boolean remove(T object) {
        return removeByIdentity(extractor.extract(object));
    }

    public boolean removeByIdentity(String id) {
        if(items.remove(id)!=null) {
            log.info("Removed object: {}",id);
            return true;
        }
        log.warn("Object not found: {}",id);
        return false;
    }

    public List<T> getAll() {
        return new ArrayList<>(items.values());
    }

    public Optional<T> findByIdentity(String id) {
        T object=items.get(id);
        if(object!=null)
            log.info("Found object: {}",object);
        else
            log.warn("Object not found: {}",id);
        return Optional.ofNullable(object);
    }
}
