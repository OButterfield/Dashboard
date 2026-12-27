package home.dashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("dashboard.departures")
public record DepartureProperties(String stationId, String stationName, String direction, int count) {}
