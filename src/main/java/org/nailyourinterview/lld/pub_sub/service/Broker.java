package org.nailyourinterview.lld.pub_sub.service;

import org.nailyourinterview.lld.pub_sub.enums.StartFrom;
import org.nailyourinterview.lld.pub_sub.model.Message;
import org.nailyourinterview.lld.pub_sub.model.Subscription;
import org.nailyourinterview.lld.pub_sub.model.Topic;
import org.nailyourinterview.lld.pub_sub.retry.DeadLetter;
import org.nailyourinterview.lld.pub_sub.retry.DeadLetterQueue;
import org.nailyourinterview.lld.pub_sub.retry.RetryPolicy;
import org.nailyourinterview.lld.pub_sub.subscriber.Subscriber;
import org.nailyourinterview.lld.pub_sub.worker.SubscriptionWorker;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// Facade: topics, subscriptions and worker threads behind one API
public class Broker {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();
    private final DeadLetterQueue deadLetters = new DeadLetterQueue();
    private final RetryPolicy retryPolicy;

    // Each worker holds its thread for life. A fixed pool would starve the last subscriptions.
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private volatile boolean running = true;

    public Broker(RetryPolicy retryPolicy) {
        this.retryPolicy = retryPolicy;
    }

    public void createTopic(String name) {
        requireRunning();
        if (name == null || name.isBlank()) throw new IllegalArgumentException("topic name is required");
        if (topics.putIfAbsent(name, new Topic(name)) != null) {        // atomic check + put
            throw new IllegalArgumentException("topic " + name + " already exists");
        }
    }

    // Appends and returns. Does not wait for any subscriber.
    public int publish(String topicName, Message message) {
        return topic(topicName).append(message);
    }

    public void subscribe(String topicName, Subscriber subscriber, StartFrom startFrom) {
        Topic topic = topic(topicName);
        Subscription subscription = topic.subscribe(subscriber, startFrom);
        workers.execute(new SubscriptionWorker(topic, subscription, retryPolicy, deadLetters));
    }

    public void unsubscribe(String topicName, String subscriberId) {
        topic(topicName).unsubscribe(subscriberId);
    }

    public void resetOffset(String topicName, String subscriberId, int offset) {
        topic(topicName).seek(subscriberId, offset);
    }

    public int lag(String topicName, String subscriberId) {
        return topic(topicName).lag(subscriberId);
    }

    public List<DeadLetter> deadLetters() {
        return deadLetters.snapshot();
    }

    // Graceful first (drain the backlog), forced after the timeout. True = everything drained.
    public boolean shutdown(long timeoutMillis) throws InterruptedException {
        running = false;
        topics.values().forEach(Topic::close);
        workers.shutdown();
        if (workers.awaitTermination(timeoutMillis, TimeUnit.MILLISECONDS)) return true;
        workers.shutdownNow();          // interrupts the workers that still wait or work
        return false;
    }

    private Topic topic(String name) {
        requireRunning();
        Topic topic = name == null ? null : topics.get(name);
        if (topic == null) throw new IllegalArgumentException("no topic named " + name);
        return topic;
    }

    private void requireRunning() {
        if (!running) throw new IllegalStateException("broker is shut down");
    }
}
