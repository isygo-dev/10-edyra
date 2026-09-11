package eu.isygoit.enums;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * School cycle enumeration covering the full life-long learning journey.
 */
public interface IEnumSchoolCycle {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {

        // Early childhood
        INFANT("INFANT", "0–1 — crèche / nursery", 0, 1),
        TODDLER("TODDLER", "1–3 — early stimulation / halte-garderie", 1, 3),
        PRESCHOOL("PRESCHOOL", "3–6 — maternelle / preschool", 3, 6),

        // Compulsory education
        ELEMENTARY("ELEMENTARY", "6–11 — primaire (CP → CM2)", 6, 11),
        MIDDLE("MIDDLE", "11–15 — collège (6ème → 3ème)", 11, 15),
        HIGH("HIGH", "15–18 — lycée (2nde → Terminale)", 15, 18),

        // Higher education
        UNDERGRADUATE("UNDERGRADUATE", "18–21 — licence / bachelor", 18, 21),
        GRADUATE("GRADUATE", "21–24 — master", 21, 24),
        DOCTORATE("DOCTORATE", "24–28 — doctorat / PhD", 24, 28),

        // Adult & continuous education
        PROFESSIONAL("PROFESSIONAL", "18–65 — vocational / professional training", 18, 65),
        ADULT_LEARNING("ADULT_LEARNING", "18–65 — returning adults / evening classes", 18, 65),
        CONTINUING_ED("CONTINUING_ED", "18–65 — continuing education / formation continue", 18, 65),

        // Senior / lifelong learning
        SENIOR_LEARNING("SENIOR_LEARNING", "65+ — third-age education / lifelong learning", 65, 120);

        private final String meaning;
        private final String label;
        private final int minAge;
        private final int maxAge;

        Types(String meaning, String label, int minAge, int maxAge) {
            this.meaning = meaning;
            this.label = label;
            this.minAge = minAge;
            this.maxAge = maxAge;
        }

        @Override
        public String meaning() {
            return meaning;
        }

        public String label() {
            return label;
        }

        public int minAge() {
            return minAge;
        }

        public int maxAge() {
            return maxAge;
        }

        public String ageRange() {
            if (this == SENIOR_LEARNING
                    || this == PROFESSIONAL
                    || this == ADULT_LEARNING
                    || this == CONTINUING_ED) {
                return minAge + "+";
            }
            return minAge + "–" + maxAge;
        }

        public Group group() {
            return switch (this) {
                case INFANT, TODDLER, PRESCHOOL -> Group.EARLY_CHILDHOOD;
                case ELEMENTARY, MIDDLE, HIGH -> Group.COMPULSORY;
                case UNDERGRADUATE, GRADUATE, DOCTORATE -> Group.HIGHER;
                case PROFESSIONAL, ADULT_LEARNING, CONTINUING_ED -> Group.ADULT;
                case SENIOR_LEARNING -> Group.SENIOR;
            };
        }

        // -----------------------------------------------------------------
        // Age validation
        // -----------------------------------------------------------------

        public boolean isAgeValid(int age) {
            return age >= minAge && age <= maxAge;
        }

        public static boolean isAgeValid(Types cycle, int age) {
            return cycle != null && cycle.isAgeValid(age);
        }

        public static boolean isAgeValid(Group group, int age) {
            return group != null && group.isAgeValid(age);
        }

        // -----------------------------------------------------------------
        // Lookup helpers
        // -----------------------------------------------------------------

        public static List<Types> getValuesByGroup(Group group) {
            if (group == null) return Collections.emptyList();
            return Arrays.stream(values())
                    .filter(t -> t.group() == group)
                    .collect(Collectors.toUnmodifiableList());
        }

        public static Map<Group, List<Types>> getValuesByGroup() {
            Map<Group, List<Types>> result = new LinkedHashMap<>();
            for (Group g : Group.values()) {
                List<Types> values = getValuesByGroup(g);
                if (!values.isEmpty()) {
                    result.put(g, values);
                }
            }
            return Collections.unmodifiableMap(result);
        }

        public static Map<Group, List<Types>> getValuesByGroupAsEnumMap() {
            Map<Group, List<Types>> result = new EnumMap<>(Group.class);
            for (Group g : Group.values()) {
                List<Types> values = getValuesByGroup(g);
                if (!values.isEmpty()) {
                    result.put(g, values);
                }
            }
            return result;
        }
    }

    /**
     * Coarse lifecycle groups, used for statistics and grouped UI rendering.
     */
    enum Group {
        EARLY_CHILDHOOD,
        COMPULSORY,
        HIGHER,
        ADULT,
        SENIOR;

        // -----------------------------------------------------------------
        // Aggregate age bounds across all cycles in this group
        // -----------------------------------------------------------------

        /**
         * Lower bound of this group's age range: the smallest {@code minAge}
         * across all cycles belonging to the group.
         * <p>
         * Examples:
         * <ul>
         *   <li>{@code EARLY_CHILDHOOD.getMinAge()} → {@code 0}</li>
         *   <li>{@code COMPULSORY.getMinAge()}      → {@code 6}</li>
         *   <li>{@code HIGHER.getMinAge()}          → {@code 18}</li>
         *   <li>{@code ADULT.getMinAge()}           → {@code 18}</li>
         *   <li>{@code SENIOR.getMinAge()}          → {@code 65}</li>
         * </ul>
         */
        public int getMinAge() {
            return Types.getValuesByGroup(this).stream()
                    .mapToInt(Types::minAge)
                    .min()
                    .orElse(0);
        }

        /**
         * Upper bound of this group's age range: the largest {@code maxAge}
         * across all cycles belonging to the group.
         * <p>
         * Examples:
         * <ul>
         *   <li>{@code EARLY_CHILDHOOD.getMaxAge()} → {@code 6}</li>
         *   <li>{@code COMPULSORY.getMaxAge()}      → {@code 18}</li>
         *   <li>{@code HIGHER.getMaxAge()}          → {@code 28}</li>
         *   <li>{@code ADULT.getMaxAge()}           → {@code 65}</li>
         *   <li>{@code SENIOR.getMaxAge()}          → {@code 120}</li>
         * </ul>
         */
        public int getMaxAge() {
            return Types.getValuesByGroup(this).stream()
                    .mapToInt(Types::maxAge)
                    .max()
                    .orElse(0);
        }

        /**
         * Display-friendly aggregate age range, e.g. {@code "6–18"} or
         * {@code "65+"} for open-ended groups.
         */
        public String ageRange() {
            int min = getMinAge();
            int max = getMaxAge();
            // SENIOR and ADULT are conceptually open-ended
            if (this == SENIOR || this == ADULT) {
                return min + "+";
            }
            return min + "–" + max;
        }

        // -----------------------------------------------------------------
        // Age validation
        // -----------------------------------------------------------------

        /**
         * Returns {@code true} if the given age is valid for any cycle
         * belonging to this group.
         */
        public boolean isAgeValid(int age) {
            return Types.getValuesByGroup(this).stream()
                    .anyMatch(cycle -> cycle.isAgeValid(age));
        }

        /**
         * Static convenience overload: {@code isAgeValid(COMPULSORY, 12)}.
         * Null-safe — returns {@code false} when {@code group} is {@code null}.
         */
        public static boolean isAgeValid(Group group, int age) {
            return group != null && group.isAgeValid(age);
        }
    }
}