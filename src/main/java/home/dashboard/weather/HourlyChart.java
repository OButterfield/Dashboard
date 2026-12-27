package home.dashboard.weather;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** SVG positions for the next few hours, worked out here so the tablet doesn't have to. */
public record HourlyChart(List<Hour> hours, String points) {

    public record Hour(String label, long temp, int rain, int x, long y, long bar) {}

    static HourlyChart from(List<String> times, List<Double> temps, List<Integer> rain) {
        double min = Collections.min(temps);
        double range = Math.max(Collections.max(temps) - min, 4); // stops tiny changes looking dramatic
        var hours = new ArrayList<Hour>();
        for (int i = 0; i < times.size(); i++) {
            int chance = rain.get(i) == null ? 0 : rain.get(i);
            long y = Math.round(72 - (temps.get(i) - min) / range * 50);
            hours.add(new Hour(times.get(i).substring(11, 13), Math.round(temps.get(i)),
                    chance, 19 + i * 38, y, Math.round(chance * 0.7)));
        }
        var points = hours.stream().map(h -> h.x() + "," + h.y()).collect(Collectors.joining(" "));
        return new HourlyChart(List.copyOf(hours), points);
    }
}
