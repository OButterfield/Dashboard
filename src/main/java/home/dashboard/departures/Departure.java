package home.dashboard.departures;

public record Departure(String time, String destination) {

    /** "Morden via Bank" gives "Morden". */
    public String place() {
        int via = destination.indexOf(" via ");
        return via < 0 ? destination : destination.substring(0, via);
    }

    /** "Morden via Bank" gives "via Bank", or null if there's no branch. */
    public String via() {
        int via = destination.indexOf(" via ");
        return via < 0 ? null : destination.substring(via + 1);
    }
}
