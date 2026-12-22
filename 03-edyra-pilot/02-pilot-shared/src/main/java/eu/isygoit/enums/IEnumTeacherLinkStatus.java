package eu.isygoit.enums;

/**
 * Outcome of resolving the signed-in user to a teacher of the school.
 * Not persisted: only carried by {@link eu.isygoit.dto.data.TeacherContextDto}.
 */
public interface IEnumTeacherLinkStatus {

    int STR_ENUM_SIZE = 13; // "NOT_A_TEACHER" length

    enum Types implements IEnum {
        /**
         * Exactly one active teacher record is linked to the user.
         */
        LINKED("LINKED"),
        /**
         * No staff record matches the user (account code or e-mail).
         */
        NOT_LINKED("NOT_LINKED"),
        /**
         * A staff record matches, but it has no teacher record.
         */
        NOT_A_TEACHER("NOT_A_TEACHER"),
        /**
         * The linked teacher is no longer active (on leave or resigned).
         */
        INACTIVE("INACTIVE"),
        /**
         * More than one staff or teacher record matches: configuration error, nothing is guessed.
         */
        AMBIGUOUS("AMBIGUOUS");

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
