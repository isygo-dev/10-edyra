package eu.isygoit.enums;

/**
 * Budget category enumeration.
 */
public interface IEnumBudgetCategory {

    int STR_ENUM_SIZE = 15; // "FONCTIONNEMENT" length

    enum Types implements IEnum {
        FONCTIONNEMENT("FONCTIONNEMENT"),
        ENSEIGNEMENT("ENSEIGNEMENT"),
        INFORMATIQUE("INFORMATIQUE"),
        MAINTENANCE("MAINTENANCE"),
        TRANSPORT("TRANSPORT"),
        RESTAURATION("RESTAURATION"),
        INVESTISSEMENT("INVESTISSEMENT"),
        SALAIRES("SALAIRES"),
        FORMATION("FORMATION"),
        EVENEMENTIEL("EVENEMENTIEL"),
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