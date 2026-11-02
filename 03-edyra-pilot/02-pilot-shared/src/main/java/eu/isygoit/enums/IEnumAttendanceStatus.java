package eu.isygoit.enums;

public interface IEnumAttendanceStatus {

    int STR_ENUM_SIZE = 8;

    enum Types implements IEnum {
        PRESENT("PRESENT"),
        ABSENT("ABSENT"),
        LATE("LATE"),
        EXCUSED("EXCUSED");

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
