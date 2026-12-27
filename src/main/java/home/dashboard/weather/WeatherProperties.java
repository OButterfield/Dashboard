package home.dashboard.weather;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Bound from dashboard.weather in config/application.yml */
@ConfigurationProperties("dashboard.weather")
public record WeatherProperties(String name, double latitude, double longitude) {}
