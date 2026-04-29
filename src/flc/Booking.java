package flc;

/**
 * Represents one booking record linking a Member to a Lesson.
 * The bookingId is globally unique and never reused.
 */
public class Booking {
    private static int idCounter = 1000;

    private final int bookingId;
    private final Member member;
    private Lesson lesson;
    private BookingStatus status;
    private String review;
    private int rating; // 0 = not yet rated

    public Booking(Member member, Lesson lesson) {
        this.bookingId = idCounter++;
        this.member    = member;
        this.lesson    = lesson;
        this.status    = BookingStatus.BOOKED;
        this.review    = "";
        this.rating    = 0;
    }

    // ---- actions ----------------------------------------------------------

    /** Marks the lesson as attended and captures review/rating. */
    public void attend(String review, int rating) {
        this.status = BookingStatus.ATTENDED;
        this.review = review;
        this.rating = rating;
        lesson.addRating(rating);
    }

    /**
     * Changes this booking to a new lesson.
     * The old lesson's enrolled count is reduced; the new one is incremented.
     */
    public void changeTo(Lesson newLesson) {
        this.lesson.decrementEnrolled();
        this.lesson = newLesson;
        this.lesson.incrementEnrolled();
        this.status = BookingStatus.CHANGED;
    }

    /** Cancels this booking and releases the lesson slot. */
    public void cancel() {
        lesson.decrementEnrolled();
        this.status = BookingStatus.CANCELLED;
    }

    // ---- getters ----------------------------------------------------------

    public int           getBookingId() { return bookingId; }
    public Member        getMember()    { return member;    }
    public Lesson        getLesson()    { return lesson;    }
    public BookingStatus getStatus()    { return status;    }
    public String        getReview()    { return review;    }
    public int           getRating()    { return rating;    }

    public boolean isActive() {
        return status == BookingStatus.BOOKED || status == BookingStatus.CHANGED;
    }

    // ---- display ----------------------------------------------------------

    @Override
    public String toString() {
        return String.format("Booking #%d | Member: %-15s | %s | Status: %s",
                bookingId, member.getName(), lesson, status);
    }
}
