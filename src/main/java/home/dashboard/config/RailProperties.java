package home.dashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("dashboard.rail")
public record RailProperties(
        @DefaultValue("ISL") String crs,
        @DefaultValue("Isleworth") String stationName,
        @DefaultValue("BFD") String filterCrs,
        @DefaultValue("via Brentford") String label,
        @DefaultValue("4") int count,
        @DefaultValue("") String apiKey) {}
