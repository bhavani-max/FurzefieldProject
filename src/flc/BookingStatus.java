package flc;

/** Lifecycle states of a single booking record. */
public enum BookingStatus {
    BOOKED,    // reserved but not yet attended
    ATTENDED,  // member attended the lesson
    CHANGED,   // booking moved to a different lesson (old booking record kept)
    CANCELLED  // booking cancelled; slot released
}
