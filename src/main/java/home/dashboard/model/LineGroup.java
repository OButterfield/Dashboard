package home.dashboard.model;

public record LineGroup(String status, String lines) {

    /** Closures and suspensions are shown first and in red. */
    public boolean serious() {
        return status.contains("Clos") || status.contains("Suspended");
    }
}
