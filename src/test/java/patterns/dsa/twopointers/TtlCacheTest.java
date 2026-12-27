package patterns.dsa.twopointers;



import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import patterns.dsa.payments.TtlCache;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;


class TtlCacheTest {

    /**
     * Controllable Clock for deterministic TTL expiry tests without Thread.sleep().
     */
    private static final class MutableClock extends Clock {
        private Instant current;
        private final ZoneId zone;

        MutableClock(Instant initial) {
            this.current = initial;
            this.zone = ZoneOffset.UTC;
        }

        void advance(Duration duration) {
            this.current = this.current.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(current);
        }

        @Override
        public Instant instant() {
            return current;
        }
    }



    @Test
    @DisplayName("get returns hit before TTL elapses and empty once expired")
    void expiresEntriesDeterministicallyUsingInjectedClock() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-26T09:00:00Z"));
        TtlCache<String, BigDecimal> fxCache = new TtlCache<>(Duration.ofMinutes(5), clock);

        fxCache.put("EUR_USD", new BigDecimal("1.0850"));

        // 4m 59s later: still valid
        clock.advance(Duration.ofMinutes(4).plusSeconds(59));
        assertEquals(Optional.of(new BigDecimal("1.0850")), fxCache.get("EUR_USD"));

        // 1s later (exact 5m mark): expired and lazily evicted
        clock.advance(Duration.ofSeconds(1));
        assertTrue(fxCache.get("EUR_USD").isEmpty());
        assertEquals(0, fxCache.size());
    }

    @Test
    @DisplayName("getOrLoad invokes loader once on initial miss and refreshes once after expiry")
    void getOrLoadRefreshesOnlyAfterExpiry() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-26T09:00:00Z"));
        TtlCache<String, String> jwksCache = new TtlCache<>(Duration.ofMinutes(10), clock);
        AtomicInteger loadCount = new AtomicInteger(0);

        String v1 = jwksCache.getOrLoad("KEY_1", k -> "cert-v" + loadCount.incrementAndGet());
        String v2 = jwksCache.getOrLoad("KEY_1", k -> "cert-v" + loadCount.incrementAndGet());

        assertEquals("cert-v1", v1);
        assertEquals("cert-v1", v2);
        assertEquals(1, loadCount.get());

        // Advance past TTL -> next getOrLoad triggers a single refresh
        clock.advance(Duration.ofMinutes(10));
        String v3 = jwksCache.getOrLoad("KEY_1", k -> "cert-v" + loadCount.incrementAndGet());

        assertEquals("cert-v2", v3);
        assertEquals(2, loadCount.get());
    }

    @Test
    @DisplayName("getOrLoad prevents cache stampede when 20 threads request an expired key simultaneously")
    void getOrLoadPreventsConcurrentStampede() throws InterruptedException, ExecutionException {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-26T09:00:00Z"));
        TtlCache<String, String> cache = new TtlCache<>(Duration.ofSeconds(30), clock);
        cache.put("SEPA_ROUTING", "stale-table");

        // Expire the entry before firing 20 concurrent threads
        clock.advance(Duration.ofSeconds(31));

        int threads = 20;
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger downstreamCalls = new AtomicInteger(0);

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<String>> tasks = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                tasks.add(() -> {
                    ready.countDown();
                    startGate.await(); // Release all 20 threads at the exact same instant
                    return cache.getOrLoad("SEPA_ROUTING", k -> {
                        downstreamCalls.incrementAndGet();
                        return "fresh-table-v2";
                    });
                });
            }

            List<Future<String>> futures = new ArrayList<>();
            for (Callable<String> task : tasks) {
                futures.add(pool.submit(task));
            }

            ready.await();
            startGate.countDown();

            for (Future<String> future : futures) {
                assertEquals("fresh-table-v2", future.get());
            }
            assertEquals(String.valueOf(1), downstreamCalls.get(), "Loader must execute exactly once under stampede");
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("Constructor and methods reject invalid null or non-positive arguments")
    void validatesArguments() {
        Clock clock = Clock.systemUTC();
        assertThrows(IllegalArgumentException.class, () -> new TtlCache<>(Duration.ZERO, clock));
        assertThrows(IllegalArgumentException.class, () -> new TtlCache<>(Duration.ofSeconds(-5), clock));
        assertThrows(NullPointerException.class, () -> new TtlCache<>(Duration.ofSeconds(10), null));

        TtlCache<String, String> cache = new TtlCache<>(Duration.ofSeconds(10), clock);
        assertThrows(NullPointerException.class, () -> cache.put(null, "val"));
        assertThrows(NullPointerException.class, () -> cache.put("key", null));
        assertThrows(NullPointerException.class, () -> cache.get(null));
        assertThrows(NullPointerException.class, () -> cache.getOrLoad("key", k -> null));
    }
}

