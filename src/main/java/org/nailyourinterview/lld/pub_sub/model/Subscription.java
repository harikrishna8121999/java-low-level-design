package org.nailyourinterview.lld.pub_sub.model;

import lombok.Getter;
import org.nailyourinterview.lld.pub_sub.subscriber.Subscriber;

// One subscriber's cursor on one topic.
// The three mutable fields are guarded by the lock of the topic. Only Topic touches them.
public class Subscription {
    @Getter
    private final Subscriber subscriber;

    int nextOffset;                     // next message to deliver
    int epoch;                          // +1 on every seek, so a stale commit is visible
    boolean closed;

    Subscription(Subscriber subscriber, int startOffset) {
        this.subscriber = subscriber;
        this.nextOffset = startOffset;
    }
}
