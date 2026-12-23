package org.nailyourinterview.lld.cache.clock;

public class SystemClock implements Clock {
    @Override
    public long now() {
        return System.currentTimeMillis();
    }
}
