package eu.isygoit.enums;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service-type enumeration — mirrors the structural pattern of
 * {@link IEnumSchoolCycle} (meaning + label + lifecycle Group + helpers).
 */
public interface IEnumServiceType extends IEnum {

    int STR_ENUM_SIZE = 32;

    enum Types implements IEnum {

        PEDAGOGICAL("PEDAGOGICAL", "Pedagogical service"),
        ADMINISTRATIVE("ADMINISTRATIVE", "Administrative service"),
        LOGISTICAL("LOGISTICAL", "Logistics service"),
        TECHNICAL("TECHNICAL", "Technical service"),
        SUPPORT("SUPPORT", "Support service");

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
                case PEDAGOGICAL -> Group.EDUCATIONAL;
                case ADMINISTRATIVE, LOGISTICAL, TECHNICAL -> Group.OPERATIONAL;
                case SUPPORT -> Group.AUXILIARY;
            };
        }
    }

    /**
     * Coarse service categories, used for statistics and grouped UI rendering.
     */
    enum Group {
        EDUCATIONAL,   // Teaching / pedagogy
        OPERATIONAL,   // Admin, logistics, technical
        AUXILIARY;     // Support

        // -----------------------------------------------------------------
        // Aggregate helpers (analogue of Group.getMinAge/getMaxAge in SchoolCycle)
        // -----------------------------------------------------------------

        /**
         * Null-safe static convenience: {@code Group.contains(OPERATIONAL, LOGISTICAL)}.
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