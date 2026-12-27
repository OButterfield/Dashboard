package home.dashboard.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import home.dashboard.client.TflClient;
import home.dashboard.config.LineProperties;
import home.dashboard.model.LineGroup;
import home.dashboard.model.LineStatusReport;
import home.dashboard.model.tfl.TflLine;
import home.dashboard.util.LatestValue;
import home.dashboard.util.London;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

@Service
public class LineStatusService {

    private static final Logger log = LoggerFactory.getLogger(LineStatusService.class);
    private static final Duration MAX_AGE = Duration.ofMinutes(15);

    private final TflClient client;
    private final LineProperties config;
    private final LatestValue<LineStatusReport> latest = new LatestValue<>();

    public LineStatusService(TflClient client, LineProperties config) {
        this.client = client;
        this.config = config;
    }

    @Scheduled(fixedRateString = "PT5M")
    public void refresh() {
        try {
            latest.set(toReport(client.lineStatuses()));
        } catch (Exception e) {
            log.warn("Line status refresh failed", e);
        }
    }

    /** Null if there's no recent data. */
    public LineStatusReport latest() {
        return latest.fresh(MAX_AGE).orElse(null);
    }

    private LineStatusReport toReport(List<TflLine> lines) {
        var shown = lines.stream().filter(line -> config.show().contains(line.id())).toList();
        var problems = new LinkedHashMap<String, List<String>>();
        shown.forEach(line -> problemsFor(line).forEach(
                status -> problems.computeIfAbsent(status, key -> new ArrayList<>()).add(line.name())));
        var groups = problems.entrySet().stream()
                .map(e -> new LineGroup(e.getKey(), String.join(", ", e.getValue())))
                .sorted(Comparator.comparing(LineGroup::serious).reversed())
                .toList();
        return new LineStatusReport(groups, shown.stream().anyMatch(this::isRunningWell),
                London.clock(Instant.now()));
    }

    private boolean isRunningWell(TflLine line) {
        return problemsFor(line).isEmpty();
    }

    private List<String> problemsFor(TflLine line) {
        if (line.lineStatuses() == null || line.lineStatuses().isEmpty()) return List.of("No data");
        return line.lineStatuses().stream()
                .filter(status -> !status.isGood())
                .map(status -> Objects.requireNonNull(status.statusSeverityDescription()))
                .distinct()
                .toList();
    }
}
