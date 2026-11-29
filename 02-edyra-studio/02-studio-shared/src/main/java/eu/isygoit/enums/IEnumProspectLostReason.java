package eu.isygoit.enums;

public interface IEnumProspectLostReason {

    enum Types implements IEnum {

        NOT_ELIGIBLE("Not eligible"),
        PRICE("Price / budget"),
        CHOSE_COMPETITOR("Chose competitor"),
        NO_RESPONSE("No response"),
        PROGRAM_CANCELLED("Program cancelled"),
        RELOCATED("Relocated"),
        OTHER("Other");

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