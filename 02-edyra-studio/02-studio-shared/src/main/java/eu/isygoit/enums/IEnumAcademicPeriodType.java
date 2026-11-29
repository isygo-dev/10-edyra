package eu.isygoit.enums;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Academic period type enumeration.
 * <p>
 * Covers the common ways an academic year is subdivided across education
 * systems worldwide (quarters in the US, trimesters in France, semesters
 * in most universities, terms in the UK).
 * <p>
 * Each type carries:
 * <ul>
 *   <li>{@code meaning} – machine-readable code (equal to the constant name)</li>
 *   <li>{@code label}   – human-readable English label for the UI</li>
 *   <li>{@code periodsPerYear} – typical number of periods in one academic year</li>
 * </ul>
 */
public interface IEnumAcademicPeriodType {

    /**
     * Max enum name length — currently "BIMESTER" (8 chars). Kept at 12 to
     * leave headroom for any future value.
     */
    int STR_ENUM_SIZE = 12;

    enum Types implements IEnum {

        YEAR("YEAR", "Full year", 1),
        SEMESTER("SEMESTER", "Semester", 2),
        TRIMESTER("TRIMESTER", "Trimester", 3),
        QUARTER("QUARTER", "Quarter", 4),
        TERM("TERM", "Term", 3),
        BIMESTER("BIMESTER", "Bimester", 6),
        MODULE("MODULE", "Module", 0);   // 0 = variable length, not tied to a fixed count

        private final String meaning;
        private final String label;
        private final int periodsPerYear;

        Types(String meaning, String label, int periodsPerYear) {
            this.meaning = meaning;
            this.label = label;
            this.periodsPerYear = periodsPerYear;
        }

        /**
         * All period types whose {@code periodsPerYear} equals the given value.
         * Returns an empty list if {@code periodsPerYear <= 0}.
         */
        public static List<Types> getValuesByPeriodsPerYear(int periodsPerYear) {
            if (periodsPerYear <= 0) return Collections.emptyList();
            return Arrays.stream(values())
                    .filter(t -> t.periodsPerYear == periodsPerYear)
                    .collect(Collectors.toUnmodifiableList());
        }

        @Override
        public String meaning() {
            return meaning;
        }

        public String label() {
            return label;
        }

        // -----------------------------------------------------------------
        // Lookup helpers
        // -----------------------------------------------------------------

        public int periodsPerYear() {
            return periodsPerYear;
        }
    }
}