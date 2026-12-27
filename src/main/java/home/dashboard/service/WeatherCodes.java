package home.dashboard.service;


/** WMO weather codes, as used by Open-Meteo. */
final class WeatherCodes {

    private WeatherCodes() {}

    static String describe(int code) {
        return switch (code) {
            case 0 -> "Clear";
            case 1 -> "Mostly clear";
            case 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57, 66, 67 -> "Freezing rain";
            case 61, 63, 65 -> "Rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Showers";
            case 85, 86 -> "Snow showers";
            case 95, 96, 99 -> "Thunderstorms";
            default -> "Unknown";
        };
    }
}
