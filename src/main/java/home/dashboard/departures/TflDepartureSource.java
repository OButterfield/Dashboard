package home.dashboard.departures;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@ConditionalOnProperty(name = "dashboard.departures.source", havingValue = "tfl", matchIfMissing = true)
public class TflDepartureSource implements DepartureSource {

    private static final Logger log = LoggerFactory.getLogger(TflDepartureSource.class);
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/London"));

    private final DepartureProperties config;
    private final RestClient client;
    private final RetryTemplate retry;
    private final AtomicReference<Snapshot> latest = new AtomicReference<>();

    public TflDepartureSource(DepartureProperties config, RestClient client, RetryTemplate retry) {
        this.retry = retry;
        this.config = config;
        this.client = client;
    }

    @Scheduled(fixedRateString = "PT30S")
    public void refresh() {
        try {
            var arrivals = retry.invoke(() -> client.get()
                    .uri("https://api.tfl.gov.uk/StopPoint/{id}/Arrivals", config.stationId())
                    .retrieve()
                    .body(Arrival[].class));
            latest.set(new Snapshot(Instant.now(), Arrays.stream(arrivals)
                    .filter(a -> a.expectedArrival() != null)
                    .filter(a -> a.platformName() != null && a.platformName().startsWith(config.direction()))
                    .sorted(Comparator.comparing(Arrival::expectedArrival))
                    .toList()));
        } catch (Exception e) {
            log.warn("Departure refresh failed", e);
        }
    }

    @Override
    public String title() {
        return config.stationName() + ", " + config.direction().toLowerCase(Locale.UK);
    }

    @Override
    public List<Departure> next() {
        var snapshot = latest.get();
        var now = Instant.now();
        // Don't show predictions more than 3 minutes old
        if (snapshot == null || snapshot.fetched().isBefore(now.minus(Duration.ofMinutes(3)))) {
            return null;
        }
        return snapshot.arrivals().stream()
                .filter(a -> a.expectedArrival().isAfter(now))
                .limit(config.count())
                .map(a -> new Departure(TIME.format(a.expectedArrival()), destination(a)))
                .toList();
    }

    @Override
    public String updated() {
        var snapshot = latest.get();
        return snapshot == null ? null : TIME.format(snapshot.fetched());
    }

    /** "towards" includes the branch, e.g. "Morden via Bank". */
    private static String destination(Arrival a) {
        if (a.towards() != null && !a.towards().startsWith("Check")) return a.towards();
        if (a.destinationName() == null) return "Check front of train";
        return a.destinationName().replace(" Underground Station", "");
    }

    record Arrival(String platformName, String towards, String destinationName, Instant expectedArrival) {}

    record Snapshot(Instant fetched, List<Arrival> arrivals) {}
}
