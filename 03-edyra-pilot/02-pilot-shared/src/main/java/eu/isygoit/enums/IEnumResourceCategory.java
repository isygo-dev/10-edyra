package eu.isygoit.enums;

/**
 * Resource category enumeration.
 */
public interface IEnumResourceCategory {

    int STR_ENUM_SIZE = 20; // "EQUIPEMENT_PEDAGOGIQUE" length

    enum Types implements IEnum {
        EQUIPEMENT_PEDAGOGIQUE("EQUIPEMENT_PEDAGOGIQUE"),
        INFORMATIQUE("INFORMATIQUE"),
        MOBILIER("MOBILIER"),
        VEHICULE("VEHICULE"),
        AUDIOVISUEL("AUDIOVISUEL"),
        RESTAURATION("RESTAURATION"),
        AUTRE("AUTRE");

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