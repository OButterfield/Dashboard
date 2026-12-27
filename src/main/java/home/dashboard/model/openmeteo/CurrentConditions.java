package home.dashboard.model.openmeteo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CurrentConditions(
        @JsonProperty("temperature_2m") Double temperature,
        @JsonProperty("apparent_temperature") Double feelsLike,
        @JsonProperty("weather_code") Integer code,
        @JsonProperty("wind_speed_10m") Double wind) {}
