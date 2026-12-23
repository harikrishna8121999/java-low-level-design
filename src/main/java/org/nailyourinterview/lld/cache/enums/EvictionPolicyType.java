package org.nailyourinterview.lld.cache.enums;

public enum EvictionPolicyType {
    LRU,    // drop the key not used for the longest time
    LFU,    // drop the key used the fewest times (ties: the oldest)
    FIFO    // drop the key that came in first
}
