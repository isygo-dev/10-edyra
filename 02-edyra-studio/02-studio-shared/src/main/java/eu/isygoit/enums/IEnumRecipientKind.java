package eu.isygoit.enums;

/**
 * What kind of recipient a {@code RecipientCriterion} addresses.
 */
public interface IEnumRecipientKind {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        ALL("ALL"),
        STUDENT("STUDENT"),          // a student's own email
        PARENT("PARENT"),            // a parent / guardian's email
        STAFF("STAFF"),              // a staff member's email
        CUSTOM_EMAIL("CUSTOM_EMAIL"); // a literal address entered by the user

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