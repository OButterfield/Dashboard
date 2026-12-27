package home.dashboard.model.openmeteo;


public record ForecastResponse(CurrentConditions current, DailyForecast daily, HourlyForecast hourly) {}
