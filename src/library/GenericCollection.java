package library;

import java.util.*;

public class GenericCollection<T> {
    private Map<String, T> items = new HashMap<>();

    public void add(String id, T item) {
        items.put(id, item);
    }

    public T get(String id) {
        return items.get(id);
    }

    public boolean contains(String id) {
        return items.containsKey(id);
    }

    public Collection<T> values() {
        return items.values();
    }

    public Set<String> keys() {
        return items.keySet();
    }

    public T remove(String id) {
        return items.remove(id);
    }

    public int size() {
        return items.size();
    }
}

