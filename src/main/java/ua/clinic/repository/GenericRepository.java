package ua.clinic.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class GenericRepository<T> {

    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);

    private final Map<String, T> items = new LinkedHashMap<>();
    private final Class<T> type;
    private final IdentityExtractor<T> extractor;

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        if (type == null || extractor == null) {
            throw new IllegalArgumentException("Type and extractor must not be null");
        }
        this.type = type;
        this.extractor = extractor;
    }

    public void add(T item) {
        String identity = identityOf(item);
        if (items.containsKey(identity)) {
            DuplicateIdentityException e = new DuplicateIdentityException(identity, type.getSimpleName());
            log.error(e.getMessage());
            throw e;
        }
        store(identity, item);
    }

    public boolean addIfAbsent(T item) {
        String identity = identityOf(item);
        if (items.containsKey(identity)) {
            log.warn("Duplicate {} rejected: {}", type.getSimpleName(), identity);
            return false;
        }
        store(identity, item);
        return true;
    }

    public void addAll(Collection<? extends T> newItems) {
        newItems.forEach(this::add);
    }

    public boolean removeByIdentity(String identity) {
        if (items.remove(identity) == null) {
            log.warn("{} not found, nothing removed: {}", type.getSimpleName(), identity);
            return false;
        }
        log.info("Removed {}: {}", type.getSimpleName(), identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        Optional<T> result = Optional.ofNullable(items.get(identity));
        if (result.isPresent()) {
            log.info("Found {}: {}", type.getSimpleName(), identity);
        } else {
            log.warn("{} not found: {}", type.getSimpleName(), identity);
        }
        return result;
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public Stream<T> stream() {
        return items.values().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        return findAllSorted(comparator, "custom comparator");
    }

    protected List<T> findAllSorted(Comparator<T> comparator, String criterion) {
        List<T> result = stream().sorted(comparator).toList();
        log.info("Sorted {} by {}: {} items", type.getSimpleName(), criterion, result.size());
        return result;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Comparator<String> keys = switch (order) {
            case ASC -> Comparator.naturalOrder();
            case DESC -> Comparator.reverseOrder();
        };
        List<T> result = items.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(keys))
                .map(Map.Entry::getValue)
                .toList();
        log.info("Sorted {} by identity {}: {} items", type.getSimpleName(), order, result.size());
        return result;
    }

    protected <R> List<R> logSearch(String criterion, List<R> result) {
        if (result.isEmpty()) {
            log.warn("Search {} by {}: nothing found", type.getSimpleName(), criterion);
        } else {
            log.info("Search {} by {}: {} found", type.getSimpleName(), criterion, result.size());
        }
        return result;
    }

    public void copyTo(Collection<? super T> target) {
        target.addAll(items.values());
    }

    public int size() {
        return items.size();
    }

    private String identityOf(T item) {
        String identity = item == null ? null : extractor.identityOf(item);
        if (identity == null || identity.isBlank()) {
            String message = type.getSimpleName()
                    + (item == null ? " must not be null" : " identity must not be blank");
            log.error(message);
            throw new IllegalArgumentException(message);
        }
        return identity;
    }

    private void store(String identity, T item) {
        items.put(identity, item);
        log.info("Added {}: {}", type.getSimpleName(), identity);
    }
}
