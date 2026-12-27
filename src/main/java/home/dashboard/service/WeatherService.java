package home.dashboard.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import home.dashboard.client.OpenMeteoClient;
import home.dashboard.config.WeatherProperties;
import home.dashboard.model.HourlyChart;
import home.dashboard.model.Weather;
import home.dashboard.model.openmeteo.ForecastResponse;
import home.dashboard.util.LatestValue;
import home.dashboard.util.London;
import java.time.Instant;
import java.util.Objects;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final OpenMeteoClient client;
    private final WeatherProperties location;
    private final LatestValue<Weather> latest = new LatestValue<>();

    public WeatherService(OpenMeteoClient client, WeatherProperties location) {
        this.client = client;
        this.location = location;
    }

    @Scheduled(fixedRateString = "PT15M")
    public void refresh() {
        try {
            latest.set(toWeather(client.forecast(location.latitude(), location.longitude())));
        } catch (Exception e) {
            log.warn("Weather refresh failed", e);
        }
    }

    public Weather latest() {
        return latest.get().orElse(null);
    }

    private static Weather toWeather(ForecastResponse response) {
        var now = response.current();
        var day = response.daily();
        var hourly = response.hourly();
        return new Weather(
                Math.round(now.temperature()),
                Math.round(now.feelsLike()),
                WeatherCodes.describe(Objects.requireNonNull(now.code())),
                Math.round(day.max().getFirst()),
                Math.round(day.min().getFirst()),
                Math.round(now.wind()),
                London.clock(Instant.now()),
                timeOfDay(day.sunrise().getFirst()),
                timeOfDay(day.sunset().getFirst()),
                HourlyChart.from(hourly.time(), hourly.temperature(), hourly.rain()));
    }

    /** "2026-12-27T08:05" gives "08:05". */
    private static String timeOfDay(String dateTime) {
        return dateTime.substring(11, 16);
    }
}
