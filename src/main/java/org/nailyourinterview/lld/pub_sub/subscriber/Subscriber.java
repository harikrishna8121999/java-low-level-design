package org.nailyourinterview.lld.pub_sub.subscriber;

import org.nailyourinterview.lld.pub_sub.model.Delivery;

// Observer. One subscription calls onMessage from one thread at a time.
// A subscriber on two topics gets calls from two threads, so it must be thread-safe.
public interface Subscriber {
    String getId();

    void onMessage(Delivery delivery) throws Exception;
}
