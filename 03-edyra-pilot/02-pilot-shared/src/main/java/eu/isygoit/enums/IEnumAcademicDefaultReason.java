package eu.isygoit.enums;

/**
 * Why a school year / academic period was proposed as the default context. Not persisted.
 */
public interface IEnumAcademicDefaultReason {

    int STR_ENUM_SIZE = 9; // "LAST_PAST" length

    enum Types implements IEnum {
        /**
         * The period (or year) contains today.
         */
        CURRENT("CURRENT"),
        /**
         * Nothing contains today (holidays, gap between periods): the next one to start.
         */
        UPCOMING("UPCOMING"),
        /**
         * Nothing is current or upcoming: the most recent one that ended.
         */
        LAST_PAST("LAST_PAST"),
        /**
         * The school has no usable year or period configured.
         */
        NONE("NONE");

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
