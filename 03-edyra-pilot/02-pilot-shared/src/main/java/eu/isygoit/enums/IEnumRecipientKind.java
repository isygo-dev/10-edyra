package eu.isygoit.enums;

/**
 * What kind of recipient a {@code RecipientCriterion} addresses.
 */
public interface IEnumRecipientKind {

    int STR_ENUM_SIZE = 20;

    enum Types {
        ALL,
        STUDENT,          // a student's own email
        PARENT,           // a parent / guardian's email
        STAFF,            // a staff member's email
        CUSTOM_EMAIL      // a literal address entered by the user
    }
}