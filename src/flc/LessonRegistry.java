package flc;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages the full 8-weekend timetable (48 lessons).
 * Each weekend has Saturday + Sunday, each day has Morning / Afternoon / Evening.
 *
 * Weekend schedule (repeating every 4 weeks):
 *   Week 1 & 5  → Yoga / Zumba / Aquacise (Sat) | Body Blitz / Box Fit / Pilates (Sun)
 *   Week 2 & 6  → Zumba / Body Blitz / Yoga (Sat) | Pilates / Aquacise / Box Fit (Sun)
 *   Week 3 & 7  → Box Fit / Pilates / Zumba (Sat) | Yoga / Body Blitz / Aquacise (Sun)
 *   Week 4 & 8  → Aquacise / Box Fit / Body Blitz (Sat) | Zumba / Yoga / Pilates (Sun)
 */
public class LessonRegistry {

    private final List<Lesson> lessons = new ArrayList<>();
    private int idGen = 1;

    // Timetable template: [morning, afternoon, evening] for Sat then Sun
    private static final ExerciseType[][][] TEMPLATE = {
        // Week 1 & 5
        {
            {ExerciseType.YOGA, ExerciseType.ZUMBA,      ExerciseType.AQUACISE},   // Sat
            {ExerciseType.BODY_BLITZ, ExerciseType.BOX_FIT, ExerciseType.PILATES}  // Sun
        },
        // Week 2 & 6
        {
            {ExerciseType.ZUMBA, ExerciseType.BODY_BLITZ, ExerciseType.YOGA},      // Sat
            {ExerciseType.PILATES, ExerciseType.AQUACISE, ExerciseType.BOX_FIT}    // Sun
        },
        // Week 3 & 7
        {
            {ExerciseType.BOX_FIT, ExerciseType.PILATES, ExerciseType.ZUMBA},      // Sat
            {ExerciseType.YOGA, ExerciseType.BODY_BLITZ, ExerciseType.AQUACISE}    // Sun
        },
        // Week 4 & 8
        {
            {ExerciseType.AQUACISE, ExerciseType.BOX_FIT, ExerciseType.BODY_BLITZ},// Sat
            {ExerciseType.ZUMBA, ExerciseType.YOGA, ExerciseType.PILATES}          // Sun
        }
    };

    // Maps week 1-8 to month: weeks 1-4 → month 5 (May), weeks 5-8 → month 6 (June)
    private static int monthForWeek(int week) { return week <= 4 ? 5 : 6; }

    public LessonRegistry() {
        buildTimetable();
    }

    private void buildTimetable() {
        for (int week = 1; week <= 8; week++) {
            ExerciseType[][] pattern = TEMPLATE[(week - 1) % 4];
            String[] days = {"Saturday", "Sunday"};
            TimeSlot[] slots = TimeSlot.values();
            int month = monthForWeek(week);

            for (int d = 0; d < 2; d++) {
                for (int s = 0; s < 3; s++) {
                    lessons.add(new Lesson(idGen++, pattern[d][s], days[d], slots[s], week, month));
                }
            }
        }
    }

    // ---- query methods ---------------------------------------------------

    public List<Lesson> getAllLessons() { return lessons; }

    public List<Lesson> getByDay(String day) {
        return lessons.stream()
                .filter(l -> l.getDay().equalsIgnoreCase(day))
                .collect(Collectors.toList());
    }

    public List<Lesson> getByExerciseType(ExerciseType type) {
        return lessons.stream()
                .filter(l -> l.getExerciseType() == type)
                .collect(Collectors.toList());
    }

    public List<Lesson> getByMonth(int month) {
        return lessons.stream()
                .filter(l -> l.getMonth() == month)
                .collect(Collectors.toList());
    }

    public Lesson findById(int id) {
        return lessons.stream()
                .filter(l -> l.getLessonId() == id)
                .findFirst().orElse(null);
    }
}
