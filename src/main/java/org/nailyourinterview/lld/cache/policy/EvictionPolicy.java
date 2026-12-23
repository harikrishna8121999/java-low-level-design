package org.nailyourinterview.lld.cache.policy;

// Decides WHICH key leaves when the cache is full. It never sees values.
public interface EvictionPolicy<K> {
    void onPut(K key);      // new key, or new value for an old key

    void onGet(K key);      // a hit

    void onRemove(K key);   // remove() or expiry

    K evict();              // pick a victim, forget it, return it (null if empty)
}
