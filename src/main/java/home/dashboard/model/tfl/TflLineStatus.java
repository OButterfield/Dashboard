package home.dashboard.model.tfl;

import java.util.Objects;

public record TflLineStatus(Integer statusSeverity, String statusSeverityDescription) {

    /** 10 is good service, 18 is no issues. */
    public boolean isGood() {
        return Objects.requireNonNull(statusSeverity) == 10 || statusSeverity == 18;
    }
}
