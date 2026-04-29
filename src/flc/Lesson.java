package flc;

import java.util.ArrayList;
import java.util.List;

/**
 * A single scheduled group exercise lesson.
 * Capacity is capped at MAX_CAPACITY members.
 */
public class Lesson {
    public static final int MAX_CAPACITY = 4;

    private final int lessonId;
    private final ExerciseType exerciseType;
    private final String day;       // "Saturday" or "Sunday"
    private final TimeSlot timeSlot;
    private final int weekNumber;   // 1-8
    private final int month;        // calendar month (1-12)

    // Rating/review storage (only attended bookings count)
    private final List<Integer> ratings = new ArrayList<>();
    private int enrolledCount = 0;  // current attendees (booked or attended)

    public Lesson(int lessonId, ExerciseType exerciseType, String day,
                  TimeSlot timeSlot, int weekNumber, int month) {
        this.lessonId     = lessonId;
        this.exerciseType = exerciseType;
        this.day          = day;
        this.timeSlot     = timeSlot;
        this.weekNumber   = weekNumber;
        this.month        = month;
    }

    // ---- capacity helpers ------------------------------------------------

    public boolean hasSpace()          { return enrolledCount < MAX_CAPACITY; }
    public int     getAvailableSpots() { return MAX_CAPACITY - enrolledCount; }
    public void    incrementEnrolled() { enrolledCount++; }
    public void    decrementEnrolled() { if (enrolledCount > 0) enrolledCount--; }

    // ---- rating helpers ---------------------------------------------------

    public void addRating(int r) {
        if (r >= 1 && r <= 5) ratings.add(r);
    }

    /** Average rating, or 0 if no ratings exist. */
    public double getAverageRating() {
        if (ratings.isEmpty()) return 0;
        return ratings.stream().mapToInt(Integer::intValue).average().orElse(0);
    }

    /** Number of members who have actually attended this lesson. */
    public int getAttendedCount() { return ratings.size(); }

    // ---- getters ----------------------------------------------------------

    public int          getLessonId()     { return lessonId;     }
    public ExerciseType getExerciseType() { return exerciseType; }
    public String       getDay()          { return day;          }
    public TimeSlot     getTimeSlot()     { return timeSlot;     }
    public int          getWeekNumber()   { return weekNumber;   }
    public int          getMonth()        { return month;        }
    public int          getEnrolledCount(){ return enrolledCount; }
    public double       getPrice()        { return exerciseType.getPrice(); }

    // ---- display ----------------------------------------------------------

    @Override
    public String toString() {
        return String.format("L%-4d | Week %-2d | %-9s | %-9s | %-10s | £%-6.2f | Spots: %d/%d",
                lessonId, weekNumber, day, timeSlot.getLabel(),
                exerciseType.getDisplayName(), exerciseType.getPrice(),
                enrolledCount, MAX_CAPACITY);
    }
}
