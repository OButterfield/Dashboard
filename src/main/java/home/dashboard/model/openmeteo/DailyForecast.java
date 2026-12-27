package home.dashboard.model.openmeteo;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record DailyForecast(
        @JsonProperty("temperature_2m_max") List<Double> max,
        @JsonProperty("temperature_2m_min") List<Double> min,
        List<String> sunrise,
        List<String> sunset) {}
