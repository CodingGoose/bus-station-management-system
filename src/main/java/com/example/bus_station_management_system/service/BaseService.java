package com.example.bus_station_management_system.service;

import com.example.bus_station_management_system.exception.ValidationException;
import com.example.bus_station_management_system.filter.BaseFilter;
import com.example.bus_station_management_system.model.Identifiable;
import com.example.bus_station_management_system.repository.IRepository;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @param <T> the entity this service manages
 * @param <F> the filter class of the entity's list page (filter fields + selected sort)
 */
public abstract class BaseService<T extends Identifiable, F extends BaseFilter> {

    protected final IRepository<T> repository;

    public BaseService(IRepository<T> repository) {
        this.repository = repository;
    }

    public T create(T entity) {
        if (entity == null) {
            throw new ValidationException("Entity must not be null.");
        }
        if (isBlank(entity.getId())) {
            entity.setId(UUID.randomUUID().toString());
        } else if (repository.existsById(entity.getId())) {
            throw new ValidationException("id", "An entity with ID " + entity.getId() + " already exists.");
        }
        validateForCreate(entity);
        return repository.create(entity);
    }

    public T update(T entity) {
        if (entity == null) {
            throw new ValidationException("Entity must not be null.");
        }
        if (isBlank(entity.getId()) || !repository.existsById(entity.getId())) {
            throw new NoSuchElementException("An entity with ID " + entity.getId() + " doesn't exist.");
        }
        validateForUpdate(entity);
        return repository.update(entity);
    }

    public List<T> findAll() {
        return repository.findAll();
    }

    // ---------- Filtering and sorting (same code for all three storage modes) ----------

    /** One attribute the list can be sorted by: its name on the page and how two entities compare. */
    protected record SortField<E>(String label, Comparator<E> comparator) {
    }

    /**
     * Entities that match every filter in {@code filter}, sorted as selected in it.
     * Works on {@link #findAll()}, so it behaves the same whichever repository is active.
     */
    public List<T> search(F filter) {
        if (filter == null) {
            return findAll();
        }
        Predicate<T> matches = matcher(filter);
        List<T> result = findAll().stream()
                .filter(matches)
                .toList();

        SortField<T> sortField = filter.getSort() == null ? null : sortFields().get(filter.getSort());
        if (sortField == null) {
            return result; // no (or an unknown) sort selected: keep the stored order
        }
        Comparator<T> comparator = filter.isDescending()
                ? sortField.comparator().reversed()
                : sortField.comparator();
        return result.stream().sorted(comparator).toList();
    }

    /**
     * The test an entity must pass to be shown, built once per search from the filter values.
     * Services override this; the default shows everything.
     * Values that need other data (e.g. counts) are computed once here, not once per entity.
     */
    protected Predicate<T> matcher(F filter) {
        return entity -> true;
    }

    /** Attributes the list can be sorted by, keyed by the value the form sends as {@code sort}. */
    protected Map<String, SortField<T>> sortFields() {
        return Map.of();
    }

    /** Sort key → label, for the "sort by" dropdown on the list page. */
    public Map<String, String> sortOptions() {
        Map<String, String> options = new LinkedHashMap<>();
        sortFields().forEach((key, field) -> options.put(key, field.label()));
        return options;
    }

    /** True if {@code value} contains {@code query} (ignoring case), or if no query was entered. */
    protected static boolean containsText(String value, String query) {
        if (isBlank(query)) {
            return true;
        }
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }

    /** True if nothing was selected in the dropdown, or if {@code value} is the selected option. */
    protected static boolean matchesSelection(Object value, Object selected) {
        if (selected == null || (selected instanceof String text && text.isBlank())) {
            return true;
        }
        return selected.equals(value);
    }

    /** True if {@code value} lies between {@code min} and {@code max}; an empty (null) bound is not checked. */
    protected static boolean inRange(double value, Number min, Number max) {
        return (min == null || value >= min.doubleValue())
                && (max == null || value <= max.doubleValue());
    }

    /** Compares by a text attribute, ignoring case; entities without a value come last. */
    protected static <E> Comparator<E> byText(Function<E, String> attribute) {
        return Comparator.comparing(attribute, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
    }

    public T findById(String id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Entity with ID " + id + " not found."));
    }

    public boolean existsById(String id) {
        return !isBlank(id) && repository.existsById(id);
    }

    public void delete(String id) {
        if (!existsById(id)) {
            throw new NoSuchElementException("Entity with ID " + id + " not found.");
        }
        validateForDelete(id);
        beforeDelete(id);
        repository.delete(id);
    }

    // Runs after validation passed, before the entity is removed (e.g. to clean up dependent records)
    protected void beforeDelete(String id) {
    }

    protected void validateForCreate(T entity) {
    }

    protected void validateForUpdate(T entity) {
        validateForCreate(entity);
    }

    protected void validateForDelete(String id) {
    }

    protected static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    protected static void requireNonBlank(String value, String field, String message) {
        if (isBlank(value)) {
            throw new ValidationException(field, message);
        }
    }

    protected String label(T entity) {
        return entity.getId();
    }

    public Map<String, String> labels() {
        Map<String, String> labels = new LinkedHashMap<>();
        for (T entity : findAll()) {
            labels.put(entity.getId(), label(entity));
        }
        return labels;
    }

    /**
     * Extra detail that tells apart entities with the same {@link #label}, e.g. the city of a station.
     * Null if the entity has nothing better; {@link #distinctLabels()} then numbers the duplicates.
     */
    protected String labelDetail(T entity) {
        return null;
    }

    /**
     * ID → a label no other entity of this kind shares (ignoring case). Filter dropdowns send this label
     * instead of the ID, so the URL shows a readable name. A label shared by several entities gets
     * {@link #labelDetail} in brackets, and if that still collides, " #2", " #3"... in stored order.
     */
    public Map<String, String> distinctLabels() {
        List<T> all = findAll();
        Map<String, Long> counts = all.stream()
                .collect(Collectors.groupingBy(entity -> String.valueOf(label(entity)).toLowerCase(), Collectors.counting()));
        Map<String, String> result = new LinkedHashMap<>();
        Set<String> used = new HashSet<>();
        for (T entity : all) {
            String label = String.valueOf(label(entity));
            String detail = labelDetail(entity);
            if (counts.get(label.toLowerCase()) > 1 && !isBlank(detail)) {
                label += " (" + detail + ")";
            }
            String candidate = label;
            for (int n = 2; !used.add(candidate.toLowerCase()); n++) {
                candidate = label + " #" + n;
            }
            result.put(entity.getId(), candidate);
        }
        return result;
    }

    /** Name of the entity with this ID, or a placeholder if there is none (e.g. it was deleted). */
    public String labelOf(String id) {
        if (id == null) {
            return "-";
        }
        return repository.findById(id).map(this::label).orElse("(deleted)");
    }
}
