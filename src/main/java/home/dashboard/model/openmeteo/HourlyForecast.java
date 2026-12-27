package home.dashboard.model.openmeteo;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record HourlyForecast(
        List<String> time,
        @JsonProperty("temperature_2m") List<Double> temperature,
        @JsonProperty("precipitation_probability") List<Integer> rain) {}
