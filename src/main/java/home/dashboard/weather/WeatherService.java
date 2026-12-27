package home.dashboard.weather;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);
    private static final String URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude={lat}&longitude={lon}"
            + "&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m"
            + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max"
            + "&timezone=Europe/London&forecast_days=1&wind_speed_unit=mph";

    private final WeatherProperties location;
    private final RestClient client;
    private final AtomicReference<Weather> latest = new AtomicReference<>();

    public WeatherService(WeatherProperties location, RestClient client) {
        this.location = location;
        this.client = client;
    }

    /** Runs at startup, then every 15 minutes. A failure keeps the last good data. */
    @Scheduled(fixedRateString = "PT15M")
    public void refresh() {
        try {
            var r = client.get()
                    .uri(URL, location.latitude(), location.longitude())
                    .retrieve()
                    .body(Response.class);
            var now = r.current();
            var day = r.daily();
            latest.set(new Weather(
                    Math.round(now.temperature()), Math.round(now.feelsLike()), describe(Objects.requireNonNull(now.code())),
                    Math.round(day.max().getFirst()), Math.round(day.min().getFirst()),
                    day.rain().getFirst(), Math.round(now.wind()),
                    LocalTime.now(ZoneId.of("Europe/London")).format(DateTimeFormatter.ofPattern("HH:mm"))));
        } catch (Exception e) {
            log.warn("Weather refresh failed: {}", e.toString());
        }
    }

    public Weather latest() {
        return latest.get();
    }

    /** WMO weather codes, as used by Open-Meteo. */
    private static String describe(int code) {
        return switch (code) {
            case 0 -> "Clear";
            case 1 -> "Mostly clear";
            case 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57, 66, 67 -> "Freezing rain";
            case 61, 63, 65 -> "Rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Showers";
            case 85, 86 -> "Snow showers";
            case 95, 96, 99 -> "Thunderstorms";
            default -> "Unknown";
        };
    }

    record Response(Current current, Daily daily) {}

    record Current(@JsonProperty("temperature_2m") Double temperature,
                   @JsonProperty("apparent_temperature") Double feelsLike,
                   @JsonProperty("weather_code") Integer code,
                   @JsonProperty("wind_speed_10m") Double wind) {}

    record Daily(@JsonProperty("temperature_2m_max") List<Double> max,
                 @JsonProperty("temperature_2m_min") List<Double> min,
                 @JsonProperty("precipitation_probability_max") List<Integer> rain) {}
}
