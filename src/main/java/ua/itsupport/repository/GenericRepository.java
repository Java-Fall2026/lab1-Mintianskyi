package ua.itsupport.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.util.ITSupportUtils;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class GenericRepository<T> {

    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);

    private final String name;
    private final IdentityExtractor<T> identityExtractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public GenericRepository(String name, IdentityExtractor<T> identityExtractor) {
        this.name = ITSupportUtils.cleanNotBlank(name, "Repository name");
        this.identityExtractor = ITSupportUtils.checkNotNull(identityExtractor, "Identity extractor");
    }

    public String getName() {
        return name;
    }

    public void add(T item) {
        T validItem = ITSupportUtils.checkNotNull(item, "Item");
        String id = extractValidIdentity(validItem);
        if (items.containsKey(id)) {
            log.error("Duplicate identity '{}' in repository '{}'", id, name);
            throw new DuplicateIdentityException(name, id);
        }
        items.put(id, validItem);
        log.info("Added identity '{}' to repository '{}'", id, name);
    }

    public boolean addIfAbsent(T item) {
        T validItem = ITSupportUtils.checkNotNull(item, "Item");
        String id = extractValidIdentity(validItem);
        if (items.containsKey(id)) {
            log.warn("Duplicate identity '{}' ignored in repository '{}'", id, name);
            return false;
        }
        items.put(id, validItem);
        log.info("Added identity '{}' to repository '{}' via addIfAbsent", id, name);
        return true;
    }

    public int addAll(Collection<? extends T> batch) {
        Collection<? extends T> validBatch = ITSupportUtils.checkNotNull(batch, "Batch collection");
        int addedCount = 0;
        for (T element : validBatch) {
            if (addIfAbsent(element)) {
                addedCount++;
            }
        }
        log.info("Batch add completed in repository '{}': {} added out of {}", name, addedCount, validBatch.size());
        return addedCount;
    }

    public Optional<T> findByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            log.warn("Search skipped in repository '{}': blank or null identity", name);
            return Optional.empty();
        }
        T found = items.get(identity.trim());
        if (found != null) {
            log.info("Found identity '{}' in repository '{}'", identity.trim(), name);
            return Optional.of(found);
        }
        log.warn("Identity '{}' not found in repository '{}'", identity.trim(), name);
        return Optional.empty();
    }

    public boolean removeByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            log.warn("Remove skipped in repository '{}': blank or null identity", name);
            return false;
        }
        T removed = items.remove(identity.trim());
        if (removed != null) {
            log.info("Removed identity '{}' from repository '{}'", identity.trim(), name);
            return true;
        }
        log.warn("Remove failed in repository '{}': identity '{}' not found", name, identity.trim());
        return false;
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public Stream<T> stream() {
        return items.values().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        Comparator<T> validComparator = ITSupportUtils.checkNotNull(comparator, "Comparator");
        List<T> sorted = items.values().stream()
                .sorted(validComparator)
                .toList();
        log.info("Sorted repository '{}' using custom comparator: returned {} items", name, sorted.size());
        return sorted;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        SortOrder validOrder = ITSupportUtils.checkNotNull(order, "Sort order");
        var keyComparator = Map.Entry.<String, T>comparingByKey();
        if (validOrder == SortOrder.DESC) {
            keyComparator = keyComparator.reversed();
        }
        List<T> sorted = items.entrySet().stream()
                .sorted(keyComparator)
                .map(Map.Entry::getValue)
                .toList();
        log.info("Sorted repository '{}' by identity ({}): returned {} items", name, validOrder, sorted.size());
        return sorted;
    }

    public int size() {
        return items.size();
    }

    protected Map<String, T> snapshotMap() {
        return Map.copyOf(items);
    }

    private String extractValidIdentity(T item) {
        String rawId = identityExtractor.identityOf(item);
        return ITSupportUtils.cleanNotBlank(rawId, "Extracted identity");
    }
}