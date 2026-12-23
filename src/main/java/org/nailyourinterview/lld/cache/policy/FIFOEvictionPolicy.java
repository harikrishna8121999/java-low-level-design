package org.nailyourinterview.lld.cache.policy;

import java.util.LinkedHashSet;

// Arrival order only. A get does not save a key.
public class FIFOEvictionPolicy<K> implements EvictionPolicy<K> {
    private final LinkedHashSet<K> order = new LinkedHashSet<>();

    @Override
    public void onPut(K key) {
        order.add(key);   // no-op for an old key: it keeps its place
    }

    @Override
    public void onGet(K key) {
    }

    @Override
    public void onRemove(K key) {
        order.remove(key);
    }

    @Override
    public K evict() {
        if (order.isEmpty()) return null;
        K first = order.iterator().next();
        order.remove(first);
        return first;
    }
}
