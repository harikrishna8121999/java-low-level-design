package org.nailyourinterview.lld.pub_sub.retry;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

// Many workers add, an operator reads
public class DeadLetterQueue {
    private final Queue<DeadLetter> letters = new ConcurrentLinkedQueue<>();

    public void add(DeadLetter letter) {
        letters.add(letter);
    }

    public List<DeadLetter> snapshot() {
        return List.copyOf(letters);
    }
}
