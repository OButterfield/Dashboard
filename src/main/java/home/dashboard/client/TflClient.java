package home.dashboard.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.resilience.annotation.Retryable;
import java.util.Objects;
import home.dashboard.model.tfl.TflArrival;
import home.dashboard.model.tfl.TflLine;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class TflClient {

    private final RestClient http;

    public TflClient(RestClient http) {
        this.http = http;
    }

    private static final String BASE = "https://api.tfl.gov.uk";

    /** Quick retries only, as departures are fetched again in 30 seconds. */
    @Retryable(includes = RestClientException.class, excludes = HttpClientErrorException.class,
            maxRetries = 2, delay = 200)
    public List<TflArrival> arrivals(String stationId) {
        return List.of(Objects.requireNonNull(http.get()
                .uri(BASE + "/StopPoint/{id}/Arrivals", stationId)
                .retrieve().body(TflArrival[].class)));
    }

    /** Waits 10, 20, 40, 80 seconds, finishing before the next 5 minute run. */
    @Retryable(includes = RestClientException.class, excludes = HttpClientErrorException.class,
            maxRetries = 4, delay = 10, multiplier = 2, timeUnit = TimeUnit.SECONDS)
    public List<TflLine> lineStatuses() {
        return List.of(Objects.requireNonNull(http.get()
                .uri(BASE + "/Line/Mode/tube,elizabeth-line,dlr,overground,tram,national-rail/Status")
                .retrieve().body(TflLine[].class)));
    }
}
