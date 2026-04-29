package flc;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages all booking operations for the Furzefield Leisure Centre.
 * Contains the business rules: no duplicates, capacity cap, status transitions.
 */
public class BookingManager {

    private final List<Booking> bookings = new ArrayList<>();

    // ---- Book ------------------------------------------------------------

    /**
     * Books a member into a lesson.
     * @return the new Booking, or null if the booking violates constraints.
     */
    public Booking book(Member member, Lesson lesson) {
        if (!lesson.hasSpace()) {
            System.out.println("  ✗ Sorry – this lesson is full (max " + Lesson.MAX_CAPACITY + " members).");
            return null;
        }
        if (isDuplicateBooking(member, lesson)) {
            System.out.println("  ✗ You already have an active booking for this lesson.");
            return null;
        }
        Booking b = new Booking(member, lesson);
        lesson.incrementEnrolled();
        bookings.add(b);
        return b;
    }

    // ---- Change ----------------------------------------------------------

    /**
     * Changes an existing active booking to a different lesson.
     * @return true on success.
     */
    public boolean change(int bookingId, Lesson newLesson) {
        Booking b = findActiveById(bookingId);
        if (b == null) {
            System.out.println("  ✗ No active booking found with ID " + bookingId + ".");
            return false;
        }
        if (b.getLesson().equals(newLesson)) {
            System.out.println("  ✗ New lesson is the same as the current lesson.");
            return false;
        }
        if (!newLesson.hasSpace()) {
            System.out.println("  ✗ The selected lesson is full.");
            return false;
        }
        if (isDuplicateBooking(b.getMember(), newLesson)) {
            System.out.println("  ✗ You already have a booking for that lesson.");
            return false;
        }
        b.changeTo(newLesson);
        return true;
    }

    // ---- Cancel ----------------------------------------------------------

    /**
     * Cancels an existing active booking.
     * @return true on success.
     */
    public boolean cancel(int bookingId) {
        Booking b = findActiveById(bookingId);
        if (b == null) {
            System.out.println("  ✗ No active booking found with ID " + bookingId + ".");
            return false;
        }
        b.cancel();
        return true;
    }

    // ---- Attend ----------------------------------------------------------

    /**
     * Records a member attending a lesson; captures review and rating.
     * @return true on success.
     */
    public boolean attend(int bookingId, String review, int rating) {
        Booking b = findActiveById(bookingId);
        if (b == null) {
            System.out.println("  ✗ No active booking found with ID " + bookingId + ".");
            return false;
        }
        if (rating < 1 || rating > 5) {
            System.out.println("  ✗ Rating must be between 1 and 5.");
            return false;
        }
        b.attend(review, rating);
        return true;
    }

    // ---- Reports ---------------------------------------------------------

    /**
     * Returns a formatted monthly lesson report for the given month.
     * Only attended bookings count towards member numbers and ratings.
     */
    public String monthlyLessonReport(int month, LessonRegistry registry) {
        List<Lesson> monthLessons = registry.getByMonth(month);
        if (monthLessons.isEmpty()) {
            return "No lessons found for month " + month + ".";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║     MONTHLY LESSON REPORT – Month %02d                        ║\n", month));
        sb.append("╚══════════════════════════════════════════════════════════════╝\n");
        sb.append(String.format("%-5s %-4s %-9s %-10s %-11s %-8s %-10s%n",
                "LID", "Wk", "Day", "Slot", "Exercise", "Attended", "Avg Rating"));
        sb.append("-".repeat(65)).append("\n");

        for (Lesson l : monthLessons) {
            long attended = attendedCountForLesson(l.getLessonId());
            double avgRating = l.getAverageRating();
            String ratingStr = attended > 0 ? String.format("%.1f/5.0", avgRating) : "N/A";
            sb.append(String.format("L%-4d %-4d %-9s %-10s %-11s %-8d %-10s%n",
                    l.getLessonId(), l.getWeekNumber(), l.getDay(),
                    l.getTimeSlot().getLabel(), l.getExerciseType().getDisplayName(),
                    attended, ratingStr));
        }
        return sb.toString();
    }

    /**
     * Returns a formatted monthly champion exercise type report.
     */
    public String monthlyChampionReport(int month, LessonRegistry registry) {
        List<Lesson> monthLessons = registry.getByMonth(month);
        if (monthLessons.isEmpty()) {
            return "No lessons found for month " + month + ".";
        }

        // Aggregate income by exercise type (only attended bookings)
        java.util.Map<ExerciseType, Double> incomeMap = new java.util.EnumMap<>(ExerciseType.class);
        for (ExerciseType et : ExerciseType.values()) incomeMap.put(et, 0.0);

        for (Lesson l : monthLessons) {
            long attendedCount = attendedCountForLesson(l.getLessonId());
            incomeMap.merge(l.getExerciseType(), attendedCount * l.getPrice(), Double::sum);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║     CHAMPION EXERCISE REPORT – Month %02d                     ║\n", month));
        sb.append("╚══════════════════════════════════════════════════════════════╝\n");
        sb.append(String.format("%-15s  %s%n", "Exercise Type", "Total Income (£)"));
        sb.append("-".repeat(35)).append("\n");

        ExerciseType champion = null;
        double maxIncome = -1;
        for (ExerciseType et : ExerciseType.values()) {
            double income = incomeMap.get(et);
            sb.append(String.format("%-15s  £%.2f%n", et.getDisplayName(), income));
            if (income > maxIncome) { maxIncome = income; champion = et; }
        }

        sb.append("-".repeat(35)).append("\n");
        sb.append(String.format("🏆 Champion: %s  (£%.2f)%n",
                champion != null ? champion.getDisplayName() : "None", maxIncome));
        return sb.toString();
    }

    // ---- Lookup helpers --------------------------------------------------

    public Booking findActiveById(int id) {
        return bookings.stream()
                .filter(b -> b.getBookingId() == id && b.isActive())
                .findFirst().orElse(null);
    }

    public List<Booking> getBookingsForMember(Member member) {
        return bookings.stream()
                .filter(b -> b.getMember().getMemberId() == member.getMemberId())
                .collect(Collectors.toList());
    }

    public List<Booking> getAllBookings() { return bookings; }

    private boolean isDuplicateBooking(Member member, Lesson lesson) {
        return bookings.stream().anyMatch(b ->
                b.getMember().getMemberId() == member.getMemberId()
                && b.getLesson().getLessonId() == lesson.getLessonId()
                && b.isActive());
    }

    private long attendedCountForLesson(int lessonId) {
        return bookings.stream()
                .filter(b -> b.getLesson().getLessonId() == lessonId
                        && b.getStatus() == BookingStatus.ATTENDED)
                .count();
    }
}
