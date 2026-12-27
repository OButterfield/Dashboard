package home.dashboard.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.resilience.annotation.Retryable;
import java.util.Objects;
import home.dashboard.model.openmeteo.ForecastResponse;
import java.util.concurrent.TimeUnit;

@Component
public class OpenMeteoClient {

    private final RestClient http;

    public OpenMeteoClient(RestClient http) {
        this.http = http;
    }

    private static final String URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude={lat}&longitude={lon}"
            + "&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m"
            + "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset"
            + "&hourly=temperature_2m,precipitation_probability&forecast_hours=12"
            + "&timezone=Europe/London&forecast_days=1&wind_speed_unit=mph";

    /** Waits 10, 20, 40, 80, 160 seconds: about 5 minutes of outage. */
    @Retryable(includes = RestClientException.class, excludes = HttpClientErrorException.class,
            maxRetries = 5, delay = 10, multiplier = 2, timeUnit = TimeUnit.SECONDS)
    public ForecastResponse forecast(double latitude, double longitude) {
        return Objects.requireNonNull(
                http.get().uri(URL, latitude, longitude).retrieve().body(ForecastResponse.class));
    }
}
