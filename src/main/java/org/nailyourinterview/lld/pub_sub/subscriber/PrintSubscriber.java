package org.nailyourinterview.lld.pub_sub.subscriber;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.nailyourinterview.lld.pub_sub.model.Delivery;

// Prints each message, after a delay that stands for real work
@AllArgsConstructor
public class PrintSubscriber implements Subscriber {
    @Getter
    private final String id;
    private final long workMillis;

    @Override
    public void onMessage(Delivery d) throws InterruptedException {
        Thread.sleep(workMillis);
        System.out.println("  " + id + " <- " + d.getTopicName() + "[" + d.getOffset() + "] "
                + d.getMessage().getPayload());
    }
}
