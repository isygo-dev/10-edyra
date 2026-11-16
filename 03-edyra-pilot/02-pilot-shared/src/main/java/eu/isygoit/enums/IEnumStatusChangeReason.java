package eu.isygoit.enums;

/**
 * Why a student or an enrollment changed status. A coded reason (reportable, translated) goes with an optional
 * free comment; both are kept in the status history.
 */
public interface IEnumStatusChangeReason {

    int STR_ENUM_SIZE = 24;

    enum Types implements IEnum {
        /**
         * The family asked for it.
         */
        FAMILY_REQUEST("FAMILY_REQUEST"),
        /**
         * The family moved.
         */
        RELOCATION("RELOCATION"),
        /**
         * The student joins another school.
         */
        TRANSFER_TO_OTHER_SCHOOL("TRANSFER_TO_OTHER_SCHOOL"),
        /**
         * Disciplinary decision.
         */
        DISCIPLINARY("DISCIPLINARY"),
        /**
         * Medical reason.
         */
        MEDICAL("MEDICAL"),
        /**
         * Unpaid fees.
         */
        FEES_UNPAID("FEES_UNPAID"),
        /**
         * Missing or invalid documents.
         */
        DOCUMENTS_MISSING("DOCUMENTS_MISSING"),
        /**
         * No answer from the family before the deadline.
         */
        NO_RESPONSE("NO_RESPONSE"),
        /**
         * No seat available.
         */
        NO_CAPACITY("NO_CAPACITY"),
        /**
         * Does not meet the admission criteria.
         */
        NOT_ELIGIBLE("NOT_ELIGIBLE"),
        /**
         * Registered twice.
         */
        DUPLICATE("DUPLICATE"),
        /**
         * Entered by mistake.
         */
        DATA_ERROR("DATA_ERROR"),
        /**
         * Anything else: the comment explains.
         */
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
