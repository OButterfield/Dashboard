package home.dashboard.departures;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Bound from dashboard.departures in config/application.yml */
@ConfigurationProperties("dashboard.departures")
public record DepartureProperties(String stationId, String stationName, String direction, int count) {}
