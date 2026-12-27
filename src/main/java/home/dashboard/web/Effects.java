package home.dashboard.web;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Seasonal decorations. dashboard.effects is auto, snow, fireworks or off. */
@Component
public class Effects {

    private final String mode;

    public Effects(@Value("${dashboard.effects:auto}") String mode) {
        this.mode = mode;
    }

    String current(LocalDate date) {
        if (!mode.equals("auto")) return mode;
        var month = date.getMonth();
        int day = date.getDayOfMonth();
        if ((month == Month.DECEMBER && day == 31) || (month == Month.JANUARY && day == 1)) return "fireworks";
        return month == Month.DECEMBER ? "snow" : "off";
    }

    /** CSS per flake. Timing follows the clock, so a page reload doesn't restart the snow. */
    List<String> flakes(long epochSeconds) {
        return IntStream.range(0, 30).mapToObj(i -> {
            int duration = 9 + i % 7;
            int size = 3 + i % 4;
            return String.format(Locale.ROOT,
                    "left:%d%%;width:%dpx;height:%dpx;animation-duration:%ds;animation-delay:-%ds",
                    (i * 37) % 100, size, size, duration, (epochSeconds + i * 5L) % duration);
        }).toList();
    }
}
