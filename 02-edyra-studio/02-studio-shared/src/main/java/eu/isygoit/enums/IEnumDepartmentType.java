package eu.isygoit.enums;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Department-type enumeration — mirrors the structural pattern of
 * {@link IEnumSchoolCycle} (meaning + label + lifecycle Group + helpers).
 */
public interface IEnumDepartmentType {

    int STR_ENUM_SIZE = 32;

    enum Types implements IEnum {

        ACADEMIC("ACADEMIC", "Academic department (Sciences, Languages…)"),
        ADMINISTRATIVE("ADMINISTRATIVE", "Administrative department (Registrar, Accounting…)"),
        TECHNICAL("TECHNICAL", "IT department, computer maintenance"),
        LOGISTICS("LOGISTICS", "Catering, transport, maintenance"),
        HEALTH("HEALTH", "Infirmary, school health"),
        SUPPORT("SUPPORT", "Student life, counselling & support");

        private final String meaning;
        private final String label;

        Types(String meaning, String label) {
            this.meaning = meaning;
            this.label = label;
        }

        // -----------------------------------------------------------------
        // Group helpers (same shape as IEnumSchoolCycle.Types)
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

        // -----------------------------------------------------------------
        // Accessors
        // -----------------------------------------------------------------

        @Override
        public String meaning() {
            return meaning;
        }

        public String label() {
            return label;
        }

        public Group group() {
            return switch (this) {
                case ACADEMIC -> Group.EDUCATIONAL;
                case ADMINISTRATIVE, TECHNICAL, LOGISTICS -> Group.OPERATIONAL;
                case HEALTH, SUPPORT -> Group.WELLBEING;
            };
        }
    }

    /**
     * Coarse department categories, used for statistics and grouped UI rendering.
     */
    enum Group {
        EDUCATIONAL,   // Teaching departments
        OPERATIONAL,   // Admin, technical, logistics
        WELLBEING;     // Health & student-life support

        // -----------------------------------------------------------------
        // Aggregate helpers (analogue of Group.getMinAge/getMaxAge in SchoolCycle)
        // -----------------------------------------------------------------

        /**
         * Null-safe static convenience: {@code Group.contains(OPERATIONAL, LOGISTICS)}.
         */
        public static boolean contains(Group group, Types type) {
            return group != null && group.contains(type);
        }

        public List<Types> getValues() {
            return Types.getValuesByGroup(this);
        }

        public int size() {
            return Types.getValuesByGroup(this).size();
        }

        public boolean contains(Types type) {
            return type != null && type.group() == this;
        }
    }
}