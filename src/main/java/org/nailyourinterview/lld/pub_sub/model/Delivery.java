package org.nailyourinterview.lld.pub_sub.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

// One message handed to one subscriber, plus its place in the log
@Getter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class Delivery {
    private final String topicName;
    private final int offset;
    @Getter(AccessLevel.PACKAGE)
    private final int epoch;            // the epoch of the subscription at poll time
    private final Message message;
}
