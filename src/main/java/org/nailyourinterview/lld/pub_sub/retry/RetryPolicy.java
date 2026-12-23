package org.nailyourinterview.lld.pub_sub.retry;

// Strategy: what to do after attempt number n failed (n starts at 1)
public interface RetryPolicy {
    boolean shouldRetry(int attempt);

    long delayMillis(int attempt);
}
