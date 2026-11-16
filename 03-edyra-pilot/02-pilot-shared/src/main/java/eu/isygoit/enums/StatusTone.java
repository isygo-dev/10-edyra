package eu.isygoit.enums;

/**
 * Semantic colour of a status for display (tags, chips, pipeline columns). Presentation hint only: the meaning
 * of a status never depends on its tone.
 */
public interface StatusTone {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        /**
         * Not started, neutral or archived.
         */
        NEUTRAL("NEUTRAL"),
        /**
         * In progress, nothing to decide yet.
         */
        INFO("INFO"),
        /**
         * Healthy, positive outcome.
         */
        SUCCESS("SUCCESS"),
        /**
         * Needs attention, temporary or reversible problem.
         */
        WARNING("WARNING"),
        /**
         * Negative or irreversible outcome.
         */
        DANGER("DANGER");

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