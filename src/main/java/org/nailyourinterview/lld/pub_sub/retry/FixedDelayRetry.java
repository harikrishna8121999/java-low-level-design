package org.nailyourinterview.lld.pub_sub.retry;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FixedDelayRetry implements RetryPolicy {
    private final int maxAttempts;
    private final long delayMillis;

    @Override
    public boolean shouldRetry(int attempt) {
        return attempt < maxAttempts;
    }

    @Override
    public long delayMillis(int attempt) {
        return delayMillis;
    }
}
