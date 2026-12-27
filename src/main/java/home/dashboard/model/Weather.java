package home.dashboard.model;


public record Weather(long temperature, long feelsLike, String description, long high, long low,
                      long wind, String updated, String sunrise, String sunset, HourlyChart chart) {}
