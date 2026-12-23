package org.nailyourinterview.lld.pub_sub.retry;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.nailyourinterview.lld.pub_sub.model.Delivery;

// A message that one subscriber could not process
@Getter
@AllArgsConstructor
public class DeadLetter {
    private final String subscriberId;
    private final Delivery delivery;
    private final String error;
}
