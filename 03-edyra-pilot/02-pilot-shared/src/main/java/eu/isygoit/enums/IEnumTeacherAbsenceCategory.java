package eu.isygoit.enums;

public interface IEnumTeacherAbsenceCategory {

    int STR_ENUM_SIZE = 24;

    enum Types implements IEnum {
        SICK_LEAVE("SICK_LEAVE"),
        TRAINING("TRAINING"),
        SCHOOL_ACTIVITY("SCHOOL_ACTIVITY"),
        PERSONAL("PERSONAL"),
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
