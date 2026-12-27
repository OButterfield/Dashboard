package home.dashboard.model.tfl;

import java.time.Instant;

public record TflArrival(String platformName, String towards, String destinationName, Instant expectedArrival) {}
