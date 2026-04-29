package flc;

/**
 * Supported group exercise types offered by Furzefield Leisure Centre.
 * Each type has a fixed price regardless of time slot.
 */
public enum ExerciseType {
    YOGA      ("Yoga",       12.00),
    ZUMBA     ("Zumba",      10.00),
    AQUACISE  ("Aquacise",   9.50),
    BOX_FIT   ("Box Fit",    11.00),
    BODY_BLITZ("Body Blitz", 13.00),
    PILATES   ("Pilates",    11.50);

    private final String displayName;
    private final double price;

    ExerciseType(String displayName, double price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String getDisplayName() { return displayName; }
    public double getPrice()       { return price; }

    /** Find an ExerciseType by its display name (case-insensitive). */
    public static ExerciseType fromDisplayName(String name) {
        for (ExerciseType et : values()) {
            if (et.displayName.equalsIgnoreCase(name.trim())) return et;
        }
        return null;
    }

    @Override
    public String toString() { return displayName; }
}
