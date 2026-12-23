package org.nailyourinterview.lld.cache.listener;

import org.nailyourinterview.lld.cache.enums.RemovalCause;

// Observer: hear about every key that leaves (write-back, metrics, logs)
@FunctionalInterface
public interface RemovalListener<K, V> {
    void onRemoval(K key, V value, RemovalCause cause);
}
