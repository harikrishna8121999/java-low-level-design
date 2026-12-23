package org.nailyourinterview.lld.pub_sub.publisher;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.nailyourinterview.lld.pub_sub.model.Message;
import org.nailyourinterview.lld.pub_sub.service.Broker;

// Knows the broker and a topic name. Never knows the subscribers.
@AllArgsConstructor
public class Publisher {
    @Getter
    private final String id;
    private final Broker broker;

    public int publish(String topicName, String payload) {
        return broker.publish(topicName, new Message(id, payload));
    }
}
