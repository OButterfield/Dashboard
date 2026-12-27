package home.dashboard.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** London time, formatted the same way everywhere. */
public final class London {

    public static final ZoneId ZONE = ZoneId.of("Europe/London");
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm").withZone(ZONE);

    private London() {}

    public static String clock(Instant instant) {
        return CLOCK.format(instant);
    }
}
