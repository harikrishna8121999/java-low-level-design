package org.nailyourinterview.lld.cache;

import org.nailyourinterview.lld.cache.clock.ManualClock;
import org.nailyourinterview.lld.cache.enums.EvictionPolicyType;
import org.nailyourinterview.lld.cache.enums.RemovalCause;
import org.nailyourinterview.lld.cache.model.CacheStats;
import org.nailyourinterview.lld.cache.service.Cache;

import java.time.Duration;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- 1. LRU: a get saves a key ---");
        Cache<String, String> lru = Cache.<String, String>builder()
                .capacity(3).policy(EvictionPolicyType.LRU).listener(Main::onRemoval).build();
        lru.put("A", "apple");
        lru.put("B", "banana");
        lru.put("C", "cherry");
        show("get A", lru.get("A"));          // order, old -> new: B, C, A
        lru.put("D", "date");                 // full: B is the oldest
        show("get B", lru.get("B"));
        System.out.println("size = " + lru.size());

        System.out.println("--- 2. Update an old key ---");
        lru.put("C", "coconut");              // no eviction. order: A, D, C
        lru.put("E", "elder");                // full: A is the oldest
        show("get C", lru.get("C"));

        System.out.println("--- 3. LFU: fewest uses go first, ties by age ---");
        Cache<String, String> lfu = Cache.<String, String>builder()
                .capacity(3).policy(EvictionPolicyType.LFU).listener(Main::onRemoval).build();
        lfu.put("A", "apple");
        lfu.put("B", "banana");
        lfu.put("C", "cherry");
        lfu.get("A");
        lfu.get("A");                         // counts: A=3, B=1, C=1
        lfu.put("D", "date");                 // B and C tie at 1, B is older
        lfu.get("C");                         // counts: A=3, C=2, D=1
        lfu.put("E", "elder");                // D has the fewest uses
        show("get B", lfu.get("B"));
        show("get C", lfu.get("C"));

        System.out.println("--- 4. FIFO: a get does not save a key ---");
        Cache<String, String> fifo = Cache.<String, String>builder()
                .capacity(2).policy(EvictionPolicyType.FIFO).listener(Main::onRemoval).build();
        fifo.put("A", "apple");
        fifo.put("B", "banana");
        fifo.get("A");
        fifo.put("C", "cherry");              // A came first, so A goes

        System.out.println("--- 5. TTL: entries expire ---");
        ManualClock clock = new ManualClock();
        Cache<String, String> ttl = Cache.<String, String>builder()
                .capacity(3).expireAfterWrite(Duration.ofSeconds(5))
                .clock(clock).listener(Main::onRemoval).build();
        ttl.put("session:1", "alice");                         // default TTL 5 s
        ttl.put("config", "v1", Duration.ofMinutes(1));        // own TTL
        clock.advance(Duration.ofSeconds(3));
        show("t=3s get session:1", ttl.get("session:1"));
        clock.advance(Duration.ofSeconds(3));
        show("t=6s get session:1", ttl.get("session:1"));      // lazy expiry on read
        show("t=6s get config", ttl.get("config"));
        ttl.put("otp:1", "4821", Duration.ofSeconds(1));
        ttl.put("otp:2", "9034", Duration.ofSeconds(1));
        clock.advance(Duration.ofSeconds(2));
        System.out.println("cleanUp removed " + ttl.cleanUp() + ", size = " + ttl.size());

        System.out.println("--- 6. Remove ---");
        System.out.println("remove config -> " + ttl.remove("config"));
        System.out.println("remove config -> " + ttl.remove("config"));

        System.out.println("--- 7. Invalid input ---");
        attempt("capacity 0", () -> Cache.<String, String>builder().capacity(0).build());
        attempt("null key", () -> lru.put(null, "x"));
        attempt("null value", () -> lru.put("k", null));
        attempt("negative TTL", () -> lru.put("k", "v", Duration.ofSeconds(-1)));

        System.out.println("--- 8. Stats ---");
        System.out.println("LRU  " + lru.stats());
        System.out.println("LFU  " + lfu.stats());

        System.out.println("--- 9. Many threads, one cache ---");
        Cache<Integer, Integer> shared = Cache.<Integer, Integer>builder().capacity(100).build();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        for (int t = 0; t < 4; t++) {
            int seed = t;
            pool.submit(() -> {
                Random random = new Random(seed);
                for (int i = 0; i < 1000; i++) {
                    int key = random.nextInt(200);
                    if (shared.get(key).isEmpty()) shared.put(key, key * key);   // cache-aside
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
        CacheStats s = shared.stats();
        System.out.println("size = " + shared.size() + " (capacity 100)");
        System.out.println("gets = " + (s.getHits() + s.getMisses()) + " (expected 4000)");
        boolean allCorrect = true;
        for (int key = 0; key < 200; key++) {
            int k = key;
            allCorrect &= shared.get(key).map(v -> v == k * k).orElse(true);
        }
        System.out.println("every value correct: " + allCorrect);
    }

    private static void onRemoval(Object key, Object value, RemovalCause cause) {
        System.out.println("  [" + cause + "] " + key + "=" + value);
    }

    private static void show(String label, Optional<?> result) {
        System.out.println(label + " -> " + result.map(Object::toString).orElse("miss"));
    }

    private static void attempt(String label, Runnable action) {
        try {
            action.run();
            System.out.println(label + " -> accepted");
        } catch (IllegalArgumentException e) {
            System.out.println(label + " -> rejected: " + e.getMessage());
        }
    }
}
