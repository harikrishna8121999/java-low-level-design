package org.nailyourinterview.lld.cache.storage;

import java.util.Set;

// WHERE entries live. Swap in off-heap or Redis without touching the cache.
public interface Storage<K, V> {
    V get(K key);

    void put(K key, V value);

    V remove(K key);

    boolean containsKey(K key);

    int size();

    Set<K> keys();
}
