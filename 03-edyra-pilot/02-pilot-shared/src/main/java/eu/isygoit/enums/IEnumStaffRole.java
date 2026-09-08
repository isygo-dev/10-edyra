package eu.isygoit.enums;

/**
 * Staff role enumeration.
 */
public interface IEnumStaffRole {

    int STR_ENUM_SIZE = 12; // "ADMINISTRATIVE" length

    enum Types implements IEnum {
        TEACHER("TEACHER"),
        ADMINISTRATIVE("ADMINISTRATIVE"),
        TECHNICAL("TECHNICAL"),
        SERVICE("SERVICE"),
        MANAGEMENT("MANAGEMENT"),
        OTHER("OTHER");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }
}