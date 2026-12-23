package org.nailyourinterview.lld.pub_sub.worker;

import lombok.AllArgsConstructor;
import org.nailyourinterview.lld.pub_sub.model.Delivery;
import org.nailyourinterview.lld.pub_sub.model.Subscription;
import org.nailyourinterview.lld.pub_sub.model.Topic;
import org.nailyourinterview.lld.pub_sub.retry.DeadLetter;
import org.nailyourinterview.lld.pub_sub.retry.DeadLetterQueue;
import org.nailyourinterview.lld.pub_sub.retry.RetryPolicy;

// One per subscription: poll -> deliver -> commit, until poll returns null.
// poll and commit take the topic lock. deliver runs with no lock.
@AllArgsConstructor
public class SubscriptionWorker implements Runnable {
    private final Topic topic;
    private final Subscription subscription;
    private final RetryPolicy retryPolicy;
    private final DeadLetterQueue deadLetters;

    @Override
    public void run() {
        try {
            Delivery delivery;
            while ((delivery = topic.poll(subscription)) != null) {
                deliver(delivery);
                topic.commit(subscription, delivery);   // after the work: at-least-once
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();         // forced stop: no commit
        }
    }

    // A bad message must not kill the worker and must not block the messages after it
    private void deliver(Delivery delivery) throws InterruptedException {
        for (int attempt = 1; ; attempt++) {
            try {
                subscription.getSubscriber().onMessage(delivery);
                return;
            } catch (InterruptedException e) {
                throw e;
            } catch (Exception e) {
                if (!retryPolicy.shouldRetry(attempt)) {
                    deadLetters.add(new DeadLetter(
                            subscription.getSubscriber().getId(), delivery, e.getMessage()));
                    return;
                }
                Thread.sleep(retryPolicy.delayMillis(attempt));
            }
        }
    }
}
