package eu.isygoit.enums;

/**
 * Role of a person in relation to a given student.
 * <p>
 * Carried by the {@code StudentParentLink} — a same person may be FATHER
 * to one student and LEGAL_GUARDIAN to another.
 */
public interface IEnumParentRole {

    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {
        FATHER("FATHER"),
        MOTHER("MOTHER"),
        STEP_FATHER("STEP_FATHER"),
        STEP_MOTHER("STEP_MOTHER"),
        LEGAL_GUARDIAN("LEGAL_GUARDIAN"),
        FOSTER_PARENT("FOSTER_PARENT"),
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