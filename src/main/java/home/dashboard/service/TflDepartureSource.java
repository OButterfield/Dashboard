package home.dashboard.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import home.dashboard.client.TflClient;
import home.dashboard.config.DepartureProperties;
import home.dashboard.model.Departure;
import home.dashboard.model.tfl.TflArrival;
import home.dashboard.util.LatestValue;
import home.dashboard.util.London;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@ConditionalOnProperty(name = "dashboard.departures.source", havingValue = "tfl", matchIfMissing = true)
public class TflDepartureSource implements DepartureSource {

    private static final Logger log = LoggerFactory.getLogger(TflDepartureSource.class);
    private static final Duration MAX_AGE = Duration.ofMinutes(3);

    private final TflClient client;
    private final DepartureProperties config;
    private final LatestValue<List<TflArrival>> latest = new LatestValue<>();

    public TflDepartureSource(TflClient client, DepartureProperties config) {
        this.client = client;
        this.config = config;
    }

    @Scheduled(fixedRateString = "PT30S")
    public void refresh() {
        try {
            var arrivals = client.arrivals(config.stationId());
            var wanted = arrivals.stream()
                    .filter(this::isWanted)
                    .sorted(Comparator.comparing(TflArrival::expectedArrival))
                    .toList();
            if (wanted.isEmpty()) {
                log.info("No {} trains among {} arrivals. Platforms seen: {}", config.direction(), arrivals.size(),
                        arrivals.stream().map(a -> String.valueOf(a.platformName())).distinct().toList());
            }
            latest.set(wanted);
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
        return latest.fresh(MAX_AGE).map(this::upcoming).orElse(null);
    }

    @Override
    public String updated() {
        return latest.updated();
    }

    private boolean isWanted(TflArrival arrival) {
        return arrival.expectedArrival() != null
                && arrival.platformName() != null
                && arrival.platformName().startsWith(config.direction());
    }

    private List<Departure> upcoming(List<TflArrival> arrivals) {
        var now = Instant.now();
        return arrivals.stream()
                .filter(a -> a.expectedArrival().isAfter(now))
                .limit(config.count())
                .map(a -> new Departure(London.clock(a.expectedArrival()), destination(a)))
                .toList();
    }

    /** "towards" includes the branch, e.g. "Morden via Bank". */
    private static String destination(TflArrival arrival) {
        if (arrival.towards() != null && !arrival.towards().startsWith("Check")) return arrival.towards();
        if (arrival.destinationName() == null) return "Check front of train";
        return arrival.destinationName().replace(" Underground Station", "");
    }
}
