package org.nailyourinterview.lld.pub_sub.model;

import lombok.Getter;

import java.util.UUID;

// Immutable, so any number of threads can read it without a lock
@Getter
public class Message {
    private final String id = UUID.randomUUID().toString();   // for idempotent subscribers
    private final String publisherId;
    private final String payload;

    public Message(String publisherId, String payload) {
        if (payload == null) throw new IllegalArgumentException("payload must not be null");
        this.publisherId = publisherId;
        this.payload = payload;
    }
}
