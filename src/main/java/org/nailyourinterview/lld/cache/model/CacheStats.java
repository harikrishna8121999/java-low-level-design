package org.nailyourinterview.lld.cache.model;

import lombok.Getter;

// Counters. The cache changes them under its lock and hands out copies.
@Getter
public class CacheStats {
    private long hits;
    private long misses;
    private long evictions;

    public void recordHit() { hits++; }
    public void recordMiss() { misses++; }
    public void recordEviction() { evictions++; }

    public double hitRate() {
        long total = hits + misses;
        return total == 0 ? 0 : (double) hits / total;
    }

    public CacheStats copy() {
        CacheStats c = new CacheStats();
        c.hits = hits;
        c.misses = misses;
        c.evictions = evictions;
        return c;
    }

    @Override
    public String toString() {
        return String.format("hits=%d misses=%d evictions=%d hitRate=%.1f%%",
                hits, misses, evictions, hitRate() * 100);
    }
}
