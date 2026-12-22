package eu.isygoit.enums;

/**
 * Kind of activity of one step of a lesson plan.
 */
public interface IEnumLessonStepType {

    /**
     * Maximum length of the enum name stored in the database.
     */
    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {

        INTRODUCTION("INTRODUCTION"),
        EXPLANATION("EXPLANATION"),
        PRACTICE("PRACTICE"),
        GROUP_WORK("GROUP_WORK"),
        DISCUSSION("DISCUSSION"),
        ASSESSMENT("ASSESSMENT"),
        SYNTHESIS("SYNTHESIS"),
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
