package org.nailyourinterview.lld.pub_sub.retry;

import lombok.AllArgsConstructor;

// 100, 200, 400, ... up to a cap
@AllArgsConstructor
public class ExponentialBackoffRetry implements RetryPolicy {
    private final int maxAttempts;
    private final long baseMillis;
    private final long capMillis;

    @Override
    public boolean shouldRetry(int attempt) {
        return attempt < maxAttempts;
    }

    @Override
    public long delayMillis(int attempt) {
        int doublings = Math.min(attempt - 1, 20);      // no long overflow
        return Math.min(capMillis, baseMillis << doublings);
    }
}
