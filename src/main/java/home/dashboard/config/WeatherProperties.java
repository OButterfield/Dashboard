package home.dashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("dashboard.weather")
public record WeatherProperties(String name, double latitude, double longitude) {}
