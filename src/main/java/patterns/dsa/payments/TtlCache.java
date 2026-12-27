package patterns.dsa.payments;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Thread-safe, in-memory Time-To-Live (TTL) cache with atomic stampede protection
 * and deterministic {@link Clock} injection for zero-sleep unit testing.
 *
 * <p><b>Complexity:</b> O(1) average time for {@code get}, {@code put}, and {@code getOrLoad}.
 * <p><b>Concurrency:</b> Uses {@link ConcurrentHashMap#compute} for per-key atomic refresh
 * and conditional {@link ConcurrentHashMap#remove(Object, Object)} so lazy eviction never
 * deletes a fresh value inserted concurrently by another thread.
 */
public class TtlCache<K, V> {

    // Immutable wrapper pairing a cached value with its exact expiration timestamp
    private record Entry<V>(V value, Instant expiresAt) {}

    private final ConcurrentHashMap<K, Entry<V>> store = new ConcurrentHashMap<>();
    private final Duration ttl;
    private final Clock clock;

    public TtlCache(Duration ttl, Clock clock) {
        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        this.ttl = ttl;
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Inserts or overwrites a cache entry with a fresh expiration timestamp.
     */
    public void put(K key, V value) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");
        store.put(key, new Entry<>(value, clock.instant().plus(ttl)));
    }

    /**
     * Retrieves a non-expired value, lazily evicting the entry if its TTL has elapsed.
     */
    public Optional<V> get(K key) {
        Objects.requireNonNull(key, "key must not be null");
        Entry<V> entry = store.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (isExpired(entry)) {
            // Conditional remove: ONLY deletes if the map still holds THIS exact expired Entry.
            // If Thread B already wrote a newer Entry for 'key', Thread A won't accidentally wipe it out!
            store.remove(key, entry);
            return Optional.empty();
        }
        return Optional.of(entry.value());
    }

    /**
     * Atomically returns the cached value if valid, or invokes {@code loader} once per key
     * to populate/refresh the entry without a cache stampede.
     */
    public V getOrLoad(K key, Function<K, V> loader) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(loader, "loader must not be null");

        // Locks ONLY this key's bucket while checking expiry and loading a fresh value
        Entry<V> result = store.compute(key, (k, existing) -> {
            if (existing != null && !isExpired(existing)) {
                return existing; // Valid hit: reuse without calling loader
            }
            V freshValue = Objects.requireNonNull(loader.apply(k), "loader must not return null");
            return new Entry<>(freshValue, clock.instant().plus(ttl));
        });

        return result.value();
    }

    /**
     * Purges expired entries and returns the count of active entries.
     */
    public int size() {
        store.entrySet().removeIf(e -> isExpired(e.getValue()));
        return store.size();
    }

    private boolean isExpired(Entry<V> entry) {
        // Expired once current time reaches or passes expiresAt
        return !clock.instant().isBefore(entry.expiresAt());
    }
}

