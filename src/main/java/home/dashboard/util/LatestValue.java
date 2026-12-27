package home.dashboard.util;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/** Thread-safe holder for the last successful fetch. */
public class LatestValue<T> {

    private record Entry<T>(T value, Instant fetched) {}

    private final AtomicReference<Entry<T>> entry = new AtomicReference<>();

    public void set(T value) {
        entry.set(new Entry<>(value, Instant.now()));
    }

    public Optional<T> get() {
        return Optional.ofNullable(entry.get()).map(Entry::value);
    }

    /** Empty if the value is older than maxAge. */
    public Optional<T> fresh(Duration maxAge) {
        var oldest = Instant.now().minus(maxAge);
        return Optional.ofNullable(entry.get()).filter(e -> e.fetched().isAfter(oldest)).map(Entry::value);
    }

    /** HH:mm of the last fetch, or null. */
    public String updated() {
        var current = entry.get();
        return current == null ? null : London.clock(current.fetched());
    }
}
