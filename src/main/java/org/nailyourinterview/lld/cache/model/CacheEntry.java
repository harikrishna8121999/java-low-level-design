package org.nailyourinterview.lld.cache.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

// The value plus its expiry time. The key lives in the storage map.
@Getter
@AllArgsConstructor
public class CacheEntry<V> {
    public static final long NEVER = Long.MAX_VALUE;

    private final V value;
    private final long expiresAt;   // epoch millis, NEVER = no TTL

    public boolean isExpired(long now) {
        return now >= expiresAt;
    }
}
