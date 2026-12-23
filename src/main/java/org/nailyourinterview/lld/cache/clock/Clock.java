package org.nailyourinterview.lld.cache.clock;

// Time as a dependency, so tests can move it forward
public interface Clock {
    long now();   // epoch millis
}
