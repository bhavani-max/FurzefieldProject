package flc;

/** The three daily time slots for group exercise lessons. */
public enum TimeSlot {
    MORNING   ("Morning",   "09:00"),
    AFTERNOON ("Afternoon", "14:00"),
    EVENING   ("Evening",   "18:30");

    private final String label;
    private final String startTime;

    TimeSlot(String label, String startTime) {
        this.label = label;
        this.startTime = startTime;
    }

    public String getLabel()     { return label; }
    public String getStartTime() { return startTime; }

    @Override
    public String toString() { return label + " (" + startTime + ")"; }
}
