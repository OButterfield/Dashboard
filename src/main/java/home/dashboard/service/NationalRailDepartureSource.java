package home.dashboard.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import home.dashboard.client.NationalRailClient;
import home.dashboard.config.RailProperties;
import home.dashboard.model.Departure;
import home.dashboard.model.rail.RailBoard;
import home.dashboard.model.rail.TrainService;
import home.dashboard.util.LatestValue;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

@Service
@ConditionalOnProperty(name = "dashboard.departures.source", havingValue = "national-rail")
public class NationalRailDepartureSource implements DepartureSource {

    private static final Logger log = LoggerFactory.getLogger(NationalRailDepartureSource.class);
    private static final Duration MAX_AGE = Duration.ofMinutes(3);
    private static final String CLOCK = "([01]\\d|2[0-3]):[0-5]\\d";

    private final NationalRailClient client;
    private final RailProperties config;
    private final LatestValue<List<Departure>> latest = new LatestValue<>();

    public NationalRailDepartureSource(NationalRailClient client, RailProperties config) {
        this.client = client;
        this.config = config;
    }

    @Scheduled(fixedRateString = "PT60S")
    public void refresh() {
        if (config.apiKey().isBlank()) {
            log.warn("No National Rail key: set dashboard.rail.api-key in config/secrets.yml");
            return;
        }
        try {
            latest.set(toDepartures(client.departures(
                    config.crs(), config.count(), config.filterCrs(), config.apiKey())));
        } catch (Exception e) {
            log.warn("Rail departure refresh failed", e);
        }
    }

    @Override
    public String title() {
        return config.stationName() + ", " + config.label();
    }

    @Override
    public List<Departure> next() {
        return latest.fresh(MAX_AGE).orElse(null);
    }

    @Override
    public String updated() {
        return latest.updated();
    }

    private List<Departure> toDepartures(RailBoard board) {
        // The list is left out altogether when there are no trains
        if (board.trainServices() == null) return List.of();
        return board.trainServices().stream()
                .limit(config.count())
                .map(NationalRailDepartureSource::toDeparture)
                .toList();
    }

    /** std is the timetabled time. etd is "On time", "Delayed", "Cancelled" or a new time. */
    private static Departure toDeparture(TrainService service) {
        var destination = service.destination().getFirst();
        var name = destination.via() == null
                ? destination.locationName()
                : destination.locationName() + " " + destination.via();
        var std = Objects.requireNonNull(service.std());
        var etd = Objects.requireNonNullElse(service.etd(), "");
        if (etd.matches(CLOCK)) return new Departure(etd, name, "Due " + std);
        if (etd.equals("Cancelled") || etd.equals("Delayed")) return new Departure(std, name, etd);
        return new Departure(std, name);
    }
}
