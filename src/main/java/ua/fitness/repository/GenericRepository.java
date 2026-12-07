package ua.fitness.repository;

import java.util.*;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GenericRepository<T> {
    private static final Logger log=LoggerFactory.getLogger(GenericRepository.class);
    private final Map<String,T> items=new LinkedHashMap<>();
    private final IdentityExtractor<T> extractor;

    public GenericRepository(IdentityExtractor<T> extractor) {
        this.extractor=Objects.requireNonNull(extractor);
    }

    public String identityOf(T item) {
        return Objects.requireNonNull(extractor.extract(Objects.requireNonNull(item)));
    }

    public synchronized boolean add(T object) {
        String id=identityOf(object);
        if(items.containsKey(id)) {
            log.warn("Duplicate identity: {}",id);
            return false;
        }
        items.put(id,object);
        log.info("Added object: {}",object);
        return true;
    }

    public synchronized boolean replace(T item) {
        String id=identityOf(item);
        if(!items.containsKey(id)) return false;
        items.put(id,item);
        log.info("Replaced object: {}",id);
        return true;
    }

    public boolean remove(T object) {
        return removeByIdentity(identityOf(object));
    }

    public synchronized boolean removeByIdentity(String id) {
        if(items.remove(id)!=null) {
            log.info("Removed object: {}",id);
            return true;
        }
        log.warn("Object not found: {}",id);
        return false;
    }

    public synchronized List<T> getAll() {
        return new ArrayList<>(items.values());
    }

    public List<T> findAll() {
        return getAll();
    }

    public Stream<T> stream() {
        return getAll().stream();
    }

    public Optional<T> findByIdentity(String id) {
        Optional<T> result=stream()
                .filter(x->Objects.equals(identityOf(x),id))
                .findFirst();
        logSearch("Identity "+id,result.isEmpty()?0:1);
        return result;
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        return findAllSorted(comparator,"Custom comparator");
    }

    public List<T> findAllSorted(Comparator<T> comparator,String criterion) {
        List<T> result=stream().sorted(comparator).toList();
        log.info("Sorted by {}: {} objects",criterion,result.size());
        return result;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Objects.requireNonNull(order);
        Comparator<T> comparator=Comparator.comparing(this::identityOf);
        if(order==SortOrder.DESC)
            comparator=comparator.reversed();
        return findAllSorted(comparator,"Identity "+order);
    }

    protected void logSearch(String criterion,int count) {
        if(count==0)
            log.warn("Search by {}: no results",criterion);
        else
            log.info("Search by {}: {} objects",criterion,count);
    }
}