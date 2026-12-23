package org.nailyourinterview.lld.pub_sub.model;

import lombok.Getter;
import org.nailyourinterview.lld.pub_sub.enums.StartFrom;
import org.nailyourinterview.lld.pub_sub.subscriber.Subscriber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

// A monitor: one lock guards the log, the cursors and the closed flag.
// No subscriber code ever runs while the lock is held.
public class Topic {
    @Getter
    private final String name;

    private final List<Message> log = new ArrayList<>();                     // append-only
    private final Map<String, Subscription> subscriptions = new HashMap<>(); // subscriber id -> cursor
    private boolean closed;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition changed = lock.newCondition();                   // log, cursor or flag changed

    public Topic(String name) {
        this.name = name;
    }

    // ---- publisher side ----

    public int append(Message message) {
        lock.lock();
        try {
            requireOpen();
            log.add(message);
            changed.signalAll();        // every subscriber wants this message
            return log.size() - 1;
        } finally {
            lock.unlock();
        }
    }

    // ---- worker side ----

    // Waits for the next message. Returns null when the worker must stop.
    public Delivery poll(Subscription s) throws InterruptedException {
        lock.lock();
        try {
            while (!s.closed && !closed && !hasNext(s)) {   // while, not if
                changed.await();                            // releases the lock while it waits
            }
            if (s.closed || !hasNext(s)) return null;       // a closed topic drains its backlog first
            return new Delivery(name, s.nextOffset, s.epoch, log.get(s.nextOffset));
        } finally {
            lock.unlock();
        }
    }

    // Moves the cursor after the subscriber finished. A seek in the meantime wins.
    public boolean commit(Subscription s, Delivery d) {
        lock.lock();
        try {
            if (s.epoch != d.getEpoch()) return false;
            s.nextOffset = d.getOffset() + 1;
            return true;
        } finally {
            lock.unlock();
        }
    }

    // ---- admin side ----

    public Subscription subscribe(Subscriber subscriber, StartFrom startFrom) {
        lock.lock();
        try {
            requireOpen();
            if (subscriptions.containsKey(subscriber.getId())) {
                throw new IllegalArgumentException(subscriber.getId() + " is already subscribed to " + name);
            }
            int start = startFrom == StartFrom.EARLIEST ? 0 : log.size();
            Subscription s = new Subscription(subscriber, start);
            subscriptions.put(subscriber.getId(), s);
            return s;
        } finally {
            lock.unlock();
        }
    }

    public void unsubscribe(String subscriberId) {
        lock.lock();
        try {
            find(subscriberId).closed = true;
            subscriptions.remove(subscriberId);
            changed.signalAll();        // wake the worker so that it can stop
        } finally {
            lock.unlock();
        }
    }

    public void seek(String subscriberId, int offset) {
        lock.lock();
        try {
            requireOpen();
            Subscription s = find(subscriberId);
            if (offset < 0 || offset > log.size()) {
                throw new IllegalArgumentException("offset must be 0.." + log.size());
            }
            s.nextOffset = offset;
            s.epoch++;                  // makes the commit of an in-flight delivery stale
            changed.signalAll();
        } finally {
            lock.unlock();
        }
    }

    // Messages this subscriber has not finished yet
    public int lag(String subscriberId) {
        lock.lock();
        try {
            return log.size() - find(subscriberId).nextOffset;
        } finally {
            lock.unlock();
        }
    }

    // No new messages. Workers finish the backlog, then stop.
    public void close() {
        lock.lock();
        try {
            closed = true;
            changed.signalAll();
        } finally {
            lock.unlock();
        }
    }

    // ---- helpers: call only while you hold the lock ----

    private boolean hasNext(Subscription s) {
        return s.nextOffset < log.size();
    }

    private Subscription find(String subscriberId) {
        Subscription s = subscriptions.get(subscriberId);
        if (s == null) throw new IllegalArgumentException(subscriberId + " is not subscribed to " + name);
        return s;
    }

    private void requireOpen() {
        if (closed) throw new IllegalStateException("topic " + name + " is closed");
    }
}
