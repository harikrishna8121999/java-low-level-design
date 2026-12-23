package org.nailyourinterview.lld.cache.service;

import org.nailyourinterview.lld.cache.clock.Clock;
import org.nailyourinterview.lld.cache.clock.SystemClock;
import org.nailyourinterview.lld.cache.enums.EvictionPolicyType;
import org.nailyourinterview.lld.cache.enums.RemovalCause;
import org.nailyourinterview.lld.cache.factory.EvictionPolicyFactory;
import org.nailyourinterview.lld.cache.listener.RemovalListener;
import org.nailyourinterview.lld.cache.model.CacheEntry;
import org.nailyourinterview.lld.cache.model.CacheStats;
import org.nailyourinterview.lld.cache.policy.EvictionPolicy;
import org.nailyourinterview.lld.cache.storage.HashMapStorage;
import org.nailyourinterview.lld.cache.storage.Storage;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

// Facade: the client sees get / put / remove. Storage and policy stay hidden.
public class Cache<K, V> {
    private final int capacity;
    private final Duration defaultTtl;                      // null = never expires
    private final Storage<K, CacheEntry<V>> storage;
    private final EvictionPolicy<K> policy;
    private final Clock clock;
    private final RemovalListener<K, V> listener;
    private final CacheStats stats = new CacheStats();
    private final ReentrantLock lock = new ReentrantLock(); // get() changes the order too, so no read lock

    private Cache(Builder<K, V> b) {
        this.capacity = b.capacity;
        this.defaultTtl = b.defaultTtl;
        this.storage = new HashMapStorage<>();
        this.policy = EvictionPolicyFactory.create(b.policyType);
        this.clock = b.clock;
        this.listener = b.listener;
    }

    public static <K, V> Builder<K, V> builder() {
        return new Builder<>();
    }

    public Optional<V> get(K key) {
        requireKey(key);
        lock.lock();
        try {
            CacheEntry<V> entry = storage.get(key);
            if (entry == null) {
                stats.recordMiss();
                return Optional.empty();
            }
            if (entry.isExpired(clock.now())) {               // lazy expiry
                removeEntry(key, RemovalCause.EXPIRED);
                stats.recordMiss();
                return Optional.empty();
            }
            policy.onGet(key);
            stats.recordHit();
            return Optional.of(entry.getValue());
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        putInternal(key, value, defaultTtl);
    }

    public void put(K key, V value, Duration ttl) {
        if (ttl == null || ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        putInternal(key, value, ttl);
    }

    private void putInternal(K key, V value, Duration ttl) {
        requireKey(key);
        if (value == null) throw new IllegalArgumentException("value must not be null");
        lock.lock();
        try {
            long expiresAt = ttl == null ? CacheEntry.NEVER : clock.now() + ttl.toMillis();
            if (!storage.containsKey(key) && storage.size() >= capacity) {
                evictOne();                                   // make room first
            }
            storage.put(key, new CacheEntry<>(value, expiresAt));
            policy.onPut(key);
        } finally {
            lock.unlock();
        }
    }

    public boolean remove(K key) {
        requireKey(key);
        lock.lock();
        try {
            if (!storage.containsKey(key)) return false;
            removeEntry(key, RemovalCause.DELETED);
            return true;
        } finally {
            lock.unlock();
        }
    }

    // Sweep expired entries. A scheduler can call this every few seconds.
    public int cleanUp() {
        lock.lock();
        try {
            long now = clock.now();
            int removed = 0;
            for (K key : storage.keys()) {
                if (storage.get(key).isExpired(now)) {
                    removeEntry(key, RemovalCause.EXPIRED);
                    removed++;
                }
            }
            return removed;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return storage.size();
        } finally {
            lock.unlock();
        }
    }

    public CacheStats stats() {
        lock.lock();
        try {
            return stats.copy();
        } finally {
            lock.unlock();
        }
    }

    private void evictOne() {
        K victim = policy.evict();
        if (victim == null) return;
        CacheEntry<V> entry = storage.remove(victim);
        stats.recordEviction();
        listener.onRemoval(victim, entry.getValue(), RemovalCause.EVICTED);
    }

    // Storage and policy must always change together
    private void removeEntry(K key, RemovalCause cause) {
        CacheEntry<V> entry = storage.remove(key);
        policy.onRemove(key);
        listener.onRemoval(key, entry.getValue(), cause);
    }

    private void requireKey(K key) {
        if (key == null) throw new IllegalArgumentException("key must not be null");
    }

    // Builder: many optional settings, one valid object at the end
    public static class Builder<K, V> {
        private int capacity = 100;
        private EvictionPolicyType policyType = EvictionPolicyType.LRU;
        private Duration defaultTtl;
        private Clock clock = new SystemClock();
        private RemovalListener<K, V> listener = (k, v, cause) -> { };

        public Builder<K, V> capacity(int capacity) {
            this.capacity = capacity;
            return this;
        }

        public Builder<K, V> policy(EvictionPolicyType policyType) {
            this.policyType = policyType;
            return this;
        }

        public Builder<K, V> expireAfterWrite(Duration ttl) {
            this.defaultTtl = ttl;
            return this;
        }

        public Builder<K, V> clock(Clock clock) {
            this.clock = clock;
            return this;
        }

        public Builder<K, V> listener(RemovalListener<K, V> listener) {
            this.listener = listener;
            return this;
        }

        public Cache<K, V> build() {
            if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
            if (policyType == null) throw new IllegalArgumentException("policy is required");
            if (defaultTtl != null && (defaultTtl.isNegative() || defaultTtl.isZero())) {
                throw new IllegalArgumentException("ttl must be positive");
            }
            return new Cache<>(this);
        }
    }
}
