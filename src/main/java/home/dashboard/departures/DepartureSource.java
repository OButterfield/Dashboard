package home.dashboard.departures;

import java.util.List;

/** One implementation is active at a time. National Rail will be another. */
public interface DepartureSource {
    /** Upcoming departures, or null if there's no recent data. */
    /** Heading for the departures column. */
    String title();

    List<Departure> next();

    /** Time of the last successful fetch as HH:mm, or null. */
    String updated();
}
