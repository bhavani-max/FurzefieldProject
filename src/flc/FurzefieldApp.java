package flc;

import java.util.List;
import java.util.Scanner;

/**
 * ============================================================
 *  Furzefield Leisure Centre – Group Exercise Booking System
 * ============================================================
 * Command-line interface providing:
 *   1. Book a group exercise lesson
 *   2. Change / Cancel a booking
 *   3. Attend a lesson (with review & rating)
 *   4. Monthly lesson report
 *   5. Monthly champion exercise type report
 *   6. Register a new member  (optional)
 *   0. Exit
 */
public class FurzefieldApp {

    private static final Scanner sc = new Scanner(System.in);
    private static final LessonRegistry lessons = new LessonRegistry();
    private static final MemberRegistry members = new MemberRegistry();
    private static final BookingManager bookings = new BookingManager();

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("  Your choice: ");
            switch (choice) {
                case 1 -> bookLesson();
                case 2 -> changeOrCancelBooking();
                case 3 -> attendLesson();
                case 4 -> monthlyLessonReport();
                case 5 -> monthlyChampionReport();
                case 6 -> registerMember();
                case 0 -> { System.out.println("\n  Goodbye! See you at the centre.\n"); running = false; }
                default -> System.out.println("  Invalid option – please try again.");
            }
        }
    }

    // =====================================================================
    //  1. BOOK A LESSON
    // =====================================================================
    private static void bookLesson() {
        section("BOOK A GROUP EXERCISE LESSON");

        Member member = selectMember();
        if (member == null) return;

        System.out.println("\n  How would you like to browse the timetable?");
        System.out.println("  [1] By day (Saturday / Sunday)");
        System.out.println("  [2] By exercise type");
        int browse = readInt("  Choice: ");

        List<Lesson> available;
        if (browse == 1) {
            String day = pickDay();
            available = lessons.getByDay(day);
        } else if (browse == 2) {
            ExerciseType et = pickExerciseType();
            if (et == null) return;
            available = lessons.getByExerciseType(et);
        } else {
            System.out.println("  Invalid choice.");
            return;
        }

        printLessonTable(available);
        int lid = readInt("  Enter Lesson ID to book (0 to cancel): ");
        if (lid == 0) return;

        Lesson lesson = lessons.findById(lid);
        if (lesson == null || !isInList(available, lid)) {
            System.out.println("  ✗ Lesson not found in the displayed list.");
            return;
        }

        Booking b = bookings.book(member, lesson);
        if (b != null) {
            System.out.println("\n  ✓ Booking confirmed! " + b);
        }
    }

    // =====================================================================
    //  2. CHANGE / CANCEL A BOOKING
    // =====================================================================
    private static void changeOrCancelBooking() {
        section("CHANGE / CANCEL A BOOKING");

        Member member = selectMember();
        if (member == null) return;

        List<Booking> myBookings = bookings.getBookingsForMember(member);
        List<Booking> active = myBookings.stream().filter(Booking::isActive).toList();

        if (active.isEmpty()) {
            System.out.println("  No active bookings found for " + member.getName() + ".");
            return;
        }

        System.out.println("\n  Active bookings:");
        for (Booking b : active) {
            System.out.println("  " + b);
        }

        int bid = readInt("\n  Enter Booking ID (0 to go back): ");
        if (bid == 0) return;

        System.out.println("\n  [1] Change to a different lesson");
        System.out.println("  [2] Cancel this booking");
        int action = readInt("  Choice: ");

        if (action == 1) {
            System.out.println("\n  Browse new lesson by:");
            System.out.println("  [1] Day   [2] Exercise type");
            int browse = readInt("  Choice: ");
            List<Lesson> pool;
            if (browse == 1) pool = lessons.getByDay(pickDay());
            else {
                ExerciseType et = pickExerciseType();
                if (et == null) return;
                pool = lessons.getByExerciseType(et);
            }
            printLessonTable(pool);
            int newLid = readInt("  Enter new Lesson ID (0 to cancel): ");
            if (newLid == 0) return;
            Lesson newLesson = lessons.findById(newLid);
            if (newLesson == null || !isInList(pool, newLid)) {
                System.out.println("  ✗ Lesson not found.");
                return;
            }
            if (bookings.change(bid, newLesson)) {
                System.out.println("  ✓ Booking #" + bid + " changed to " + newLesson.getExerciseType().getDisplayName()
                        + " – " + newLesson.getDay() + " " + newLesson.getTimeSlot().getLabel() + ".");
            }

        } else if (action == 2) {
            System.out.print("  Are you sure you want to cancel Booking #" + bid + "? (y/n): ");
            String confirm = sc.nextLine().trim().toLowerCase();
            if (confirm.equals("y")) {
                if (bookings.cancel(bid)) {
                    System.out.println("  ✓ Booking #" + bid + " has been cancelled.");
                }
            } else {
                System.out.println("  Cancellation aborted.");
            }
        } else {
            System.out.println("  Invalid choice.");
        }
    }

    // =====================================================================
    //  3. ATTEND A LESSON
    // =====================================================================
    private static void attendLesson() {
        section("ATTEND A LESSON");

        Member member = selectMember();
        if (member == null) return;

        List<Booking> active = bookings.getBookingsForMember(member)
                .stream().filter(Booking::isActive).toList();

        if (active.isEmpty()) {
            System.out.println("  No active bookings to attend.");
            return;
        }

        System.out.println("\n  Your active bookings:");
        for (Booking b : active) System.out.println("  " + b);

        int bid = readInt("\n  Enter Booking ID to mark as attended (0 to go back): ");
        if (bid == 0) return;

        System.out.print("  Write your review (a few words/sentences): ");
        String review = sc.nextLine().trim();

        int rating = 0;
        while (rating < 1 || rating > 5) {
            System.out.println("  Rate the lesson 1-5  (1=Very Dissatisfied … 5=Very Satisfied): ");
            System.out.println("  [1] Very Dissatisfied  [2] Dissatisfied  [3] Ok  [4] Satisfied  [5] Very Satisfied");
            rating = readInt("  Rating: ");
            if (rating < 1 || rating > 5) System.out.println("  Please enter a number between 1 and 5.");
        }

        if (bookings.attend(bid, review, rating)) {
            System.out.println("  ✓ Lesson attendance recorded. Thank you for your feedback!");
        }
    }

    // =====================================================================
    //  4. MONTHLY LESSON REPORT
    // =====================================================================
    private static void monthlyLessonReport() {
        section("MONTHLY LESSON REPORT");
        int month = readMonth();
        System.out.println(bookings.monthlyLessonReport(month, lessons));
    }

    // =====================================================================
    //  5. MONTHLY CHAMPION REPORT
    // =====================================================================
    private static void monthlyChampionReport() {
        section("MONTHLY CHAMPION EXERCISE TYPE REPORT");
        int month = readMonth();
        System.out.println(bookings.monthlyChampionReport(month, lessons));
    }

    // =====================================================================
    //  6. REGISTER A NEW MEMBER
    // =====================================================================
    private static void registerMember() {
        section("REGISTER NEW MEMBER");
        System.out.print("  Enter full name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("  Name cannot be empty."); return; }
        Member m = members.register(name);
        System.out.println("  ✓ New member registered: " + m);
    }

    // =====================================================================
    //  UI helpers
    // =====================================================================

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║      FURZEFIELD LEISURE CENTRE                       ║");
        System.out.println("  ║      Group Exercise Booking System  v1.0             ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("  ┌────────────────────────────────┐");
        System.out.println("  │           MAIN MENU            │");
        System.out.println("  ├────────────────────────────────┤");
        System.out.println("  │  1. Book a lesson              │");
        System.out.println("  │  2. Change / Cancel a booking  │");
        System.out.println("  │  3. Attend a lesson            │");
        System.out.println("  │  4. Monthly lesson report      │");
        System.out.println("  │  5. Champion exercise report   │");
        System.out.println("  │  6. Register new member        │");
        System.out.println("  │  0. Exit                       │");
        System.out.println("  └────────────────────────────────┘");
    }

    private static void section(String title) {
        System.out.println("\n  ── " + title + " ──");
    }

    private static Member selectMember() {
        members.printAll();
        int mid = readInt("\n  Enter your Member ID (0 to go back): ");
        if (mid == 0) return null;
        Member m = members.findById(mid);
        if (m == null) { System.out.println("  ✗ Member not found."); return null; }
        System.out.println("  Selected: " + m.getName());
        return m;
    }

    private static String pickDay() {
        String day = "";
        while (!day.equalsIgnoreCase("Saturday") && !day.equalsIgnoreCase("Sunday")) {
            System.out.print("  Enter day [Saturday / Sunday]: ");
            day = sc.nextLine().trim();
        }
        return day.substring(0, 1).toUpperCase() + day.substring(1).toLowerCase();
    }

    private static ExerciseType pickExerciseType() {
        System.out.println("  Exercise types:");
        ExerciseType[] types = ExerciseType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("    [%d] %s (£%.2f)%n", i + 1, types[i].getDisplayName(), types[i].getPrice());
        }
        int sel = readInt("  Select exercise type: ");
        if (sel < 1 || sel > types.length) { System.out.println("  ✗ Invalid selection."); return null; }
        return types[sel - 1];
    }

    private static void printLessonTable(List<Lesson> list) {
        System.out.println();
        System.out.printf("  %-5s %-4s %-9s %-10s %-12s %-7s %-12s%n",
                "LID", "Wk", "Day", "Slot", "Exercise", "Price", "Availability");
        System.out.println("  " + "-".repeat(65));
        for (Lesson l : list) {
            String avail = l.hasSpace()
                    ? l.getAvailableSpots() + " spot(s) left"
                    : "FULL";
            System.out.printf("  L%-4d %-4d %-9s %-10s %-12s £%-6.2f %-12s%n",
                    l.getLessonId(), l.getWeekNumber(), l.getDay(),
                    l.getTimeSlot().getLabel(), l.getExerciseType().getDisplayName(),
                    l.getPrice(), avail);
        }
        System.out.println();
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (true) {
            String line = sc.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException e) {
                System.out.print("  Please enter a valid number: ");
            }
        }
    }

    private static int readMonth() {
        int m = 0;
        while (m < 1 || m > 12) {
            m = readInt("  Enter month number (5 = May, 6 = June): ");
            if (m != 5 && m != 6) {
                System.out.println("  Note: timetable only covers months 5 (May) and 6 (June).");
                if (m < 1 || m > 12) System.out.println("  Please enter a value between 1 and 12.");
            }
        }
        return m;
    }

    private static boolean isInList(List<Lesson> list, int lessonId) {
        return list.stream().anyMatch(l -> l.getLessonId() == lessonId);
    }
}
