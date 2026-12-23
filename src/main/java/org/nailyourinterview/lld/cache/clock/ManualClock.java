package org.nailyourinterview.lld.cache.clock;

import java.time.Duration;

// A test clock: time moves only when you call advance()
public class ManualClock implements Clock {
    private long now = 0;

    @Override
    public long now() {
        return now;
    }

    public void advance(Duration duration) {
        now += duration.toMillis();
    }
}
