package home.dashboard.departures;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/** Fake trains for checking the layout. Enable with source: mock */
@Service
@ConditionalOnProperty(name = "dashboard.departures.source", havingValue = "mock")
public class MockDepartureSource implements DepartureSource {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public String title() {
        return "Test trains";
    }

    @Override
    public List<Departure> next() {
        return List.of(
                in(3, "Morden via Bank"),
                in(7, "Battersea via Charing Cross"),
                in(12, "Kennington via Charing Cross"),
                in(18, "Morden via Bank"));
    }

    @Override
    public String updated() {
        return now().format(TIME);
    }

    private static Departure in(int minutes, String destination) {
        return new Departure(now().plusMinutes(minutes).format(TIME), destination);
    }

    private static LocalTime now() {
        return LocalTime.now(ZoneId.of("Europe/London"));
    }
}
