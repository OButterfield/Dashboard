package home.dashboard.departures;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@ConditionalOnProperty(name = "dashboard.departures.source", havingValue = "national-rail")
public class NationalRailDepartureSource implements DepartureSource {

    private static final Logger log = LoggerFactory.getLogger(NationalRailDepartureSource.class);
    private static final String URL = "https://api1.raildata.org.uk/1010-live-departure-board-dep1_2"
            + "/LDBWS/api/20220120/GetDepartureBoard/{crs}?numRows={rows}&filterCrs={to}&filterType=to";
    private static final String CLOCK = "([01]\\d|2[0-3]):[0-5]\\d";
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/London"));

    private final RailProperties config;
    private final RestClient client;
    private final RetryTemplate retry;
    private final AtomicReference<Snapshot> latest = new AtomicReference<>();

    public NationalRailDepartureSource(RailProperties config, RestClient client, RetryTemplate retry) {
        this.retry = retry;
        this.config = config;
        this.client = client;
    }

    @Scheduled(fixedRateString = "PT60S")
    public void refresh() {
        if (config.apiKey().isBlank()) {
            log.warn("No National Rail key: set dashboard.rail.api-key in config/secrets.yml");
            return;
        }
        try {
            var board = retry.invoke(() -> client.get()
                    .uri(URL, config.crs(), config.count(), config.filterCrs())
                    .header("x-apikey", config.apiKey())
                    .retrieve()
                    .body(Board.class));
            Objects.requireNonNull(board);
            // The list is left out altogether when there are no trains
            var services = board.trainServices() == null ? List.<TrainService>of() : board.trainServices();
            latest.set(new Snapshot(Instant.now(),
                    services.stream().limit(config.count()).map(NationalRailDepartureSource::toDeparture).toList()));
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
        var snapshot = latest.get();
        boolean stale = snapshot == null
                || snapshot.fetched().isBefore(Instant.now().minus(Duration.ofMinutes(3)));
        return stale ? null : snapshot.departures();
    }

    @Override
    public String updated() {
        var snapshot = latest.get();
        return snapshot == null ? null : TIME.format(snapshot.fetched());
    }

    /** std is the timetabled time. etd is "On time", "Delayed", "Cancelled" or a new time. */
    private static Departure toDeparture(TrainService s) {
        var destination = s.destination().getFirst();
        var name = destination.locationName();
        if (destination.via() != null) name += " " + destination.via();
        var std = Objects.requireNonNull(s.std());
        var etd = s.etd() == null ? "" : s.etd();
        if (etd.matches(CLOCK)) return new Departure(etd, name, "Due " + std);
        if (etd.equals("Cancelled") || etd.equals("Delayed")) return new Departure(std, name, etd);
        return new Departure(std, name);
    }

    record Board(List<TrainService> trainServices) {}

    record TrainService(String std, String etd, List<Destination> destination) {}

    record Destination(String locationName, String via) {}

    record Snapshot(Instant fetched, List<Departure> departures) {}
}
