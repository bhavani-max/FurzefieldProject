package flc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for key methods across the main classes.
 * Covers ~1 key method per class (excluding plain getters/setters).
 */
class FLCTest {

    private LessonRegistry registry;
    private BookingManager manager;
    private MemberRegistry members;
    private Member alice;
    private Member ben;
    private Lesson yogaSat;

    @BeforeEach
    void setUp() {
        registry = new LessonRegistry();
        manager  = new BookingManager();
        members  = new MemberRegistry();
        alice    = members.findById(101);
        ben      = members.findById(102);
        yogaSat  = registry.getAllLessons().get(0); // L1 – Week 1 Sat Morning Yoga
    }

    // ---- LessonRegistry.getByDay() ------------------------------------
    @Test
    void testGetByDay_returnsSaturdayLessonsOnly() {
        var satLessons = registry.getByDay("Saturday");
        assertEquals(24, satLessons.size(), "8 weeks × 3 Saturday slots = 24");
        assertTrue(satLessons.stream().allMatch(l -> l.getDay().equals("Saturday")));
    }

    // ---- Lesson.hasSpace() / incrementEnrolled() ----------------------
    @Test
    void testLessonCapacity_fullAfterFourBookings() {
        Lesson lesson = registry.getAllLessons().get(1);
        assertTrue(lesson.hasSpace());
        for (int i = 0; i < Lesson.MAX_CAPACITY; i++) lesson.incrementEnrolled();
        assertFalse(lesson.hasSpace(), "Lesson must be full at capacity");
    }

    // ---- BookingManager.book() – duplicate prevention -----------------
    @Test
    void testBook_duplicateBookingRejected() {
        Booking first = manager.book(alice, yogaSat);
        assertNotNull(first, "First booking should succeed");
        Booking dup = manager.book(alice, yogaSat);
        assertNull(dup, "Duplicate booking must be rejected");
    }

    // ---- BookingManager.book() – capacity enforcement -----------------
    @Test
    void testBook_capacityEnforced() {
        Lesson lesson = registry.getByDay("Sunday").get(0);
        Member[] fourMembers = {
            members.findById(101), members.findById(102),
            members.findById(103), members.findById(104)
        };
        for (Member m : fourMembers) manager.book(m, lesson);
        // 5th booking must fail (lesson full)
        Member fifth = members.findById(105);
        Booking overflow = manager.book(fifth, lesson);
        assertNull(overflow, "Booking must fail when lesson is full");
    }

    // ---- BookingManager.attend() – average rating propagation ---------
    @Test
    void testAttend_averageRatingCalculatedCorrectly() {
        Lesson lesson = registry.getAllLessons().get(2);
        Booking b1 = manager.book(alice, lesson);
        Booking b2 = manager.book(ben, lesson);
        assertNotNull(b1); assertNotNull(b2);
        manager.attend(b1.getBookingId(), "Great session!", 4);
        manager.attend(b2.getBookingId(), "Really enjoyed it", 2);
        // average of 4 and 2 = 3.0
        assertEquals(3.0, lesson.getAverageRating(), 0.001);
    }

    // ---- BookingManager.cancel() – slot released ----------------------
    @Test
    void testCancel_releasesSlotForNextMember() {
        // Fill lesson with 4 members
        Lesson lesson = registry.getAllLessons().get(3);
        Member[] four = {
            members.findById(101), members.findById(102),
            members.findById(103), members.findById(104)
        };
        int firstBookingId = -1;
        for (int i = 0; i < 4; i++) {
            Booking b = manager.book(four[i], lesson);
            assertNotNull(b);
            if (i == 0) firstBookingId = b.getBookingId();
        }
        assertFalse(lesson.hasSpace(), "Lesson should be full");

        // Cancel one booking
        assertTrue(manager.cancel(firstBookingId));
        assertTrue(lesson.hasSpace(), "Slot should be available after cancel");

        // A new member should now be able to book
        Member newMember = members.findById(105);
        Booking newBooking = manager.book(newMember, lesson);
        assertNotNull(newBooking, "New booking should succeed after cancellation");
    }
}
