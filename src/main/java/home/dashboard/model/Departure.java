package home.dashboard.model;


public record Departure(String time, String destination, String note) {

    private static final String VIA = " via ";

    public Departure(String time, String destination) {
        this(time, destination, null);
    }

    /** "Morden via Bank" gives "Morden". */
    public String place() {
        int at = destination.indexOf(VIA);
        return at < 0 ? destination : destination.substring(0, at);
    }

    /** The small second line: a delay note if there is one, otherwise "via Bank". */
    public String via() {
        if (note != null) return note;
        int at = destination.indexOf(VIA);
        return at < 0 ? null : destination.substring(at + 1);
    }
}
