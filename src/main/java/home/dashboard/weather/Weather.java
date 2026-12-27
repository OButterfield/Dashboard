package home.dashboard.weather;

/** What the page needs. Temperatures in °C, wind in mph. */
public record Weather(long temperature, long feelsLike, String description,
                      long high, long low, Integer rainChance, long wind, String updated,
                      String sunrise, String sunset, HourlyChart chart) {}
