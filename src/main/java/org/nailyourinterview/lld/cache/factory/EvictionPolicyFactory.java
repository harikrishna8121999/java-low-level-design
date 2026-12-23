package org.nailyourinterview.lld.cache.factory;

import org.nailyourinterview.lld.cache.enums.EvictionPolicyType;
import org.nailyourinterview.lld.cache.policy.EvictionPolicy;
import org.nailyourinterview.lld.cache.policy.FIFOEvictionPolicy;
import org.nailyourinterview.lld.cache.policy.LFUEvictionPolicy;
import org.nailyourinterview.lld.cache.policy.LRUEvictionPolicy;

public class EvictionPolicyFactory {
    private EvictionPolicyFactory() {
    }

    public static <K> EvictionPolicy<K> create(EvictionPolicyType type) {
        return switch (type) {
            case LRU -> new LRUEvictionPolicy<>();
            case LFU -> new LFUEvictionPolicy<>();
            case FIFO -> new FIFOEvictionPolicy<>();
        };
    }
}
