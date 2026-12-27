package home.dashboard.lines;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LineStatusService {

    private static final Logger log = LoggerFactory.getLogger(LineStatusService.class);
    private static final String URL =
            "https://api.tfl.gov.uk/Line/Mode/tube,elizabeth-line,dlr,overground,tram/Status";

    private final LineProperties config;
    private final RestClient client;
    private final AtomicReference<Status> latest = new AtomicReference<>();

    public LineStatusService(LineProperties config, RestClient client) {
        this.config = config;
        this.client = client;
    }

    @Scheduled(fixedRateString = "PT5M")
    public void refresh() {
        try {
            var lines = client.get().uri(URL).retrieve().body(Line[].class);
            var grouped = new LinkedHashMap<String, List<String>>();
            boolean anyGood = false;
            for (var line : lines) {
                if (!config.show().contains(line.id())) continue;
                if (line.lineStatuses() == null || line.lineStatuses().isEmpty()) {
                    throw new IllegalStateException("No status for " + line.id());
                }
                anyGood |= line.lineStatuses().stream()
                        .allMatch(LineStatus::isGood);
                line.lineStatuses().stream()
                        // 10 is good service, 18 is no issues
                        .filter(s -> !s.isGood())
                        .map(s -> Objects.requireNonNull(s.statusSeverityDescription()))
                        .distinct()
                        .forEach(d -> grouped.computeIfAbsent(d, k -> new ArrayList<>()).add(line.name()));
            }
            var problems = grouped.entrySet().stream()
                    .map(e -> new Group(e.getKey(), String.join(", ", e.getValue())))
                    .toList();
            latest.set(new Status(Instant.now(), problems, anyGood));
        } catch (Exception e) {
            log.warn("Line status refresh failed: {}", e.toString());
        }
    }

    /** Null if there's no data from the last 15 minutes. */
    public Status latest() {
        var status = latest.get();
        boolean stale = status == null
                || status.fetched().isBefore(Instant.now().minus(Duration.ofMinutes(15)));
        return stale ? null : status;
    }

    public record Status(Instant fetched, List<Group> problems, boolean anyGood) {
        public String updated() {
            return DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Europe/London")).format(fetched);
        }
    }

    public record Group(String status, String lines) {}

    record Line(String id, String name, List<LineStatus> lineStatuses) {}

    record LineStatus(Integer statusSeverity, String statusSeverityDescription) {
        boolean isGood() {
            return Objects.requireNonNull(statusSeverity) == 10 || statusSeverity == 18;
        }
    }
}
