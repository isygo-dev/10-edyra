package eu.isygoit.enums;

public interface IEnumKpiWidgetType {
    int STR_ENUM_SIZE = 8; // "PROGRESS"

    enum Types implements IEnum {
        GAUGE("GAUGE"),
        CHART("CHART"),
        NUMBER("NUMBER"),
        PROGRESS("PROGRESS");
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