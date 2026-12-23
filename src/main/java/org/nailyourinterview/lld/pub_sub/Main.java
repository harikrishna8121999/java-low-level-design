package org.nailyourinterview.lld.pub_sub;

import org.nailyourinterview.lld.pub_sub.enums.StartFrom;
import org.nailyourinterview.lld.pub_sub.model.Delivery;
import org.nailyourinterview.lld.pub_sub.publisher.Publisher;
import org.nailyourinterview.lld.pub_sub.retry.FixedDelayRetry;
import org.nailyourinterview.lld.pub_sub.service.Broker;
import org.nailyourinterview.lld.pub_sub.subscriber.PrintSubscriber;
import org.nailyourinterview.lld.pub_sub.subscriber.Subscriber;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class Main {
    public static void main(String[] args) throws Exception {
        Broker broker = new Broker(new FixedDelayRetry(3, 10));     // 3 attempts, 10 ms apart
        Publisher shop = new Publisher("shop", broker);

        System.out.println("--- 1. Fan-out: each subscriber gets every message, in order ---");
        broker.createTopic("orders");
        broker.subscribe("orders", new PrintSubscriber("email", 5), StartFrom.EARLIEST);
        broker.subscribe("orders", new PrintSubscriber("billing", 12), StartFrom.EARLIEST);
        shop.publish("orders", "o1");
        shop.publish("orders", "o2");
        shop.publish("orders", "o3");
        await(broker, "orders", "email", "billing");

        System.out.println("--- 2. A slow subscriber blocks nobody ---");
        broker.createTopic("clicks");
        Recorder fast = new Recorder("fast", 0);
        Recorder slow = new Recorder("slow", 100);
        broker.subscribe("clicks", slow, StartFrom.EARLIEST);
        broker.subscribe("clicks", fast, StartFrom.EARLIEST);
        for (int i = 1; i <= 5; i++) shop.publish("clicks", "c" + i);
        await(broker, "clicks", "fast");
        System.out.println("fast has " + fast.seen().size() + " of 5, slow lag = " + broker.lag("clicks", "slow"));
        await(broker, "clicks", "slow");
        System.out.println("slow has " + slow.seen().size() + " of 5, lag = " + broker.lag("clicks", "slow"));

        System.out.println("--- 3. Replay: move one cursor back ---");
        broker.resetOffset("orders", "email", 1);
        await(broker, "orders", "email");                           // billing gets nothing again

        System.out.println("--- 4. Reset while a message is in flight ---");
        broker.createTopic("jobs");
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        Recorder job = new Recorder("job", 0, d -> {
            started.countDown();
            awaitLatch(finish);
        });
        broker.subscribe("jobs", job, StartFrom.EARLIEST);
        shop.publish("jobs", "j1");
        started.await();                                            // j1 is in flight now
        broker.resetOffset("jobs", "job", 0);                       // same offset, so a plain CAS would lose it
        finish.countDown();
        await(broker, "jobs", "job");
        System.out.println("job saw " + job.seen());

        System.out.println("--- 5. EARLIEST or LATEST ---");
        Recorder audit = new Recorder("audit", 0);
        Recorder live = new Recorder("live", 0);
        broker.subscribe("orders", audit, StartFrom.EARLIEST);
        broker.subscribe("orders", live, StartFrom.LATEST);
        shop.publish("orders", "o4");
        await(broker, "orders", "audit", "live", "email", "billing");
        System.out.println("audit saw " + audit.seen() + ", live saw " + live.seen());

        System.out.println("--- 6. Retry, then dead letter ---");
        broker.createTopic("payments");
        AtomicInteger p1Calls = new AtomicInteger();
        Recorder gateway = new Recorder("gateway", 0, d -> {
            String p = d.getMessage().getPayload();
            if (p.equals("p1") && p1Calls.incrementAndGet() == 1) throw new IllegalStateException("timeout");
            if (p.equals("poison")) throw new IllegalStateException("bad card data");
        });
        broker.subscribe("payments", gateway, StartFrom.EARLIEST);
        shop.publish("payments", "p1");                             // fails once, then works
        shop.publish("payments", "poison");                         // always fails
        shop.publish("payments", "p2");                             // must still arrive
        await(broker, "payments", "gateway");
        System.out.println("gateway saw " + gateway.seen());
        broker.deadLetters().forEach(l -> System.out.println("dead letter: " + l.getSubscriberId() + " "
                + l.getDelivery().getMessage().getPayload() + " (" + l.getError() + ")"));

        System.out.println("--- 7. Unsubscribe ---");
        broker.unsubscribe("orders", "live");
        shop.publish("orders", "o5");
        await(broker, "orders", "audit", "email", "billing");
        System.out.println("audit has " + audit.seen().size() + ", live has " + live.seen().size());

        System.out.println("--- 8. Invalid input ---");
        attempt("same topic twice", () -> broker.createTopic("orders"));
        attempt("unknown topic", () -> shop.publish("nope", "x"));
        attempt("null payload", () -> shop.publish("orders", null));
        attempt("same subscriber twice", () -> broker.subscribe("orders", audit, StartFrom.LATEST));
        attempt("offset past the end", () -> broker.resetOffset("orders", "audit", 99));
        attempt("not subscribed", () -> broker.unsubscribe("orders", "live"));

        System.out.println("--- 9. Many publishers, many subscribers ---");
        broker.createTopic("load");
        List<Recorder> readers = List.of(new Recorder("r1", 0), new Recorder("r2", 0), new Recorder("r3", 0));
        for (Recorder r : readers) broker.subscribe("load", r, StartFrom.EARLIEST);
        List<Thread> writers = new ArrayList<>();
        for (int w = 0; w < 4; w++) {
            Publisher p = new Publisher("w" + w, broker);
            Thread t = new Thread(() -> {
                for (int i = 0; i < 1000; i++) p.publish("load", p.getId() + ":" + i);
            });
            writers.add(t);
            t.start();
        }
        for (Thread t : writers) t.join();
        await(broker, "load", "r1", "r2", "r3");
        List<String> first = readers.get(0).seen();
        for (Recorder r : readers) {
            System.out.println(r.getId() + ": " + r.seen().size() + " messages, "
                    + r.seen().stream().distinct().count() + " distinct, same order as r1: " + r.seen().equals(first));
        }
        System.out.println("each publisher's own order kept: " + ownOrderKept(first));

        System.out.println("--- 10. Graceful shutdown ---");
        for (int i = 6; i <= 10; i++) shop.publish("clicks", "c" + i);
        System.out.println("slow lag before = " + broker.lag("clicks", "slow"));
        System.out.println("drained: " + broker.shutdown(5000));
        System.out.println("slow has " + slow.seen().size() + " of 10");
        attempt("publish after shutdown", () -> shop.publish("orders", "late"));
    }

    // Keeps what it received, so that the demo can check it
    private static class Recorder implements Subscriber {
        private final String id;
        private final long workMillis;
        private final Consumer<Delivery> work;
        private final List<String> seen = new ArrayList<>();

        Recorder(String id, long workMillis) {
            this(id, workMillis, d -> { });
        }

        Recorder(String id, long workMillis, Consumer<Delivery> work) {
            this.id = id;
            this.workMillis = workMillis;
            this.work = work;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public void onMessage(Delivery d) throws InterruptedException {
            work.accept(d);
            if (workMillis > 0) Thread.sleep(workMillis);
            synchronized (seen) {
                seen.add(d.getMessage().getPayload());
            }
        }

        List<String> seen() {
            synchronized (seen) {
                return new ArrayList<>(seen);
            }
        }
    }

    // Lag counts messages that are not committed. Lag 0 = all work done.
    private static void await(Broker broker, String topic, String... subscriberIds) throws InterruptedException {
        for (String id : subscriberIds) {
            while (broker.lag(topic, id) > 0) Thread.sleep(2);
        }
    }

    private static void awaitLatch(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static boolean ownOrderKept(List<String> payloads) {
        int[] next = new int[4];
        for (String p : payloads) {
            int writer = p.charAt(1) - '0';
            if (Integer.parseInt(p.substring(3)) != next[writer]++) return false;
        }
        return true;
    }

    private static void attempt(String label, Runnable action) {
        try {
            action.run();
            System.out.println(label + " -> accepted");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(label + " -> rejected: " + e.getMessage());
        }
    }
}
