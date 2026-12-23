package org.nailyourinterview.lld.cache.enums;

public enum RemovalCause {
    EVICTED,    // the cache was full
    EXPIRED,    // the TTL ran out
    DELETED     // the client called remove()
}
