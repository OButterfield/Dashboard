package home.dashboard.departures;

public record Departure(String time, String destination, String note) {

    public Departure(String time, String destination) {
        this(time, destination, null);
    }

    /** "Morden via Bank" gives "Morden". */
    public String place() {
        int via = destination.indexOf(" via ");
        return via < 0 ? destination : destination.substring(0, via);
    }

    /** "Morden via Bank" gives "via Bank", or null if there's no branch. */
    public String via() {
        if (note != null) return note;
        int via = destination.indexOf(" via ");
        return via < 0 ? null : destination.substring(via + 1);
    }
}
