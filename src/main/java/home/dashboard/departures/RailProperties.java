package home.dashboard.departures;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Bound from dashboard.rail. Station codes are the 3-letter CRS codes. */
@ConfigurationProperties("dashboard.rail")
public record RailProperties(
        @DefaultValue("ISL") String crs,
        @DefaultValue("Isleworth") String stationName,
        // Only show trains calling here, which picks the direction
        @DefaultValue("BFD") String filterCrs,
        @DefaultValue("via Brentford") String label,
        @DefaultValue("4") int count,
        @DefaultValue("") String apiKey) {}
