package eu.isygoit.enums;

public interface IEnumProspectStatus {

    enum Types implements IEnum {

        OPEN("Open"),
        CONVERTED("Converted"),
        LOST("Lost");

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