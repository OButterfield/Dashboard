package home.dashboard.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.resilience.annotation.Retryable;
import java.util.Objects;
import home.dashboard.model.rail.RailBoard;

@Component
public class NationalRailClient {

    private final RestClient http;

    public NationalRailClient(RestClient http) {
        this.http = http;
    }

    private static final String URL = "https://api1.raildata.org.uk/1010-live-departure-board-dep1_2"
            + "/LDBWS/api/20220120/GetDepartureBoard/{crs}?numRows={rows}&filterCrs={to}&filterType=to";

    @Retryable(includes = RestClientException.class, excludes = HttpClientErrorException.class,
            maxRetries = 2, delay = 200)
    public RailBoard departures(String crs, int rows, String filterCrs, String apiKey) {
        return Objects.requireNonNull(http.get().uri(URL, crs, rows, filterCrs)
                .header("x-apikey", apiKey)
                .retrieve().body(RailBoard.class));
    }
}
