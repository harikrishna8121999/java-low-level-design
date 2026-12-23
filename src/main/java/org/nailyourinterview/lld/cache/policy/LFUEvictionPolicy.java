package org.nailyourinterview.lld.cache.policy;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

// O(1) LFU: key -> count, and count -> keys in arrival order (oldest first).
public class LFUEvictionPolicy<K> implements EvictionPolicy<K> {
    private final Map<K, Integer> counts = new HashMap<>();
    private final Map<Integer, LinkedHashSet<K>> buckets = new HashMap<>();
    private int minCount = 0;

    @Override
    public void onPut(K key) {
        if (counts.containsKey(key)) {   // an update counts as a use
            increment(key);
            return;
        }
        counts.put(key, 1);
        buckets.computeIfAbsent(1, c -> new LinkedHashSet<>()).add(key);
        minCount = 1;
    }

    @Override
    public void onGet(K key) {
        increment(key);
    }

    @Override
    public void onRemove(K key) {
        Integer count = counts.remove(key);
        if (count == null) return;
        LinkedHashSet<K> bucket = buckets.get(count);
        bucket.remove(key);
        if (bucket.isEmpty()) buckets.remove(count);   // minCount may now be stale
    }

    @Override
    public K evict() {
        if (counts.isEmpty()) return null;
        if (!buckets.containsKey(minCount)) {          // only after onRemove()
            minCount = Collections.min(buckets.keySet());
        }
        LinkedHashSet<K> bucket = buckets.get(minCount);
        K victim = bucket.iterator().next();           // oldest of the least used
        bucket.remove(victim);
        if (bucket.isEmpty()) buckets.remove(minCount);
        counts.remove(victim);
        return victim;
    }

    private void increment(K key) {
        int count = counts.get(key);
        LinkedHashSet<K> bucket = buckets.get(count);
        bucket.remove(key);
        if (bucket.isEmpty()) {
            buckets.remove(count);
            if (minCount == count) minCount = count + 1;
        }
        counts.put(key, count + 1);
        buckets.computeIfAbsent(count + 1, c -> new LinkedHashSet<>()).add(key);
    }
}
