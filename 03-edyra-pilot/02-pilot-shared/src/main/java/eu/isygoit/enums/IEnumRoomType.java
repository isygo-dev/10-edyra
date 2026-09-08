package eu.isygoit.enums;

public interface IEnumRoomType {
    int STR_ENUM_SIZE = 15; // "AMPHITHEATER" length

    enum Types implements IEnum {
        OFFICE("OFFICE"),
        MEETING_ROOM("MEETING_ROOM"),
        CLASSROOM("CLASSROOM"),
        AMPHITHEATER("AMPHITHEATER"),
        LABORATORY("LABORATORY"),
        COMPUTER_LAB("COMPUTER_LAB"),
        GYM("GYM"),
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