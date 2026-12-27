package home.dashboard.service;

import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import home.dashboard.model.Departure;
import home.dashboard.util.London;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@ConditionalOnProperty(name = "dashboard.departures.source", havingValue = "mock")
public class MockDepartureSource implements DepartureSource {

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
        return London.clock(Instant.now());
    }

    private static Departure in(int minutes, String destination) {
        return new Departure(London.clock(Instant.now().plus(Duration.ofMinutes(minutes))), destination);
    }
}
