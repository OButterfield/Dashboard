package home.dashboard.service;

import home.dashboard.model.Departure;
import java.util.List;

/** One implementation is active at a time, chosen by dashboard.departures.source. */
public interface DepartureSource {

    String title();

    /** Upcoming departures, or null if there's no recent data. */
    List<Departure> next();

    String updated();
}
