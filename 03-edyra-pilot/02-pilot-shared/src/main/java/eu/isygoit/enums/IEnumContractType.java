package eu.isygoit.enums;

/**
 * Employment contract type enumeration.
 */
public interface IEnumContractType {

    int STR_ENUM_SIZE = 12; // "CIVIL_SERVANT" length

    enum Types implements IEnum {
        PERMANENT("PERMANENT"),
        FIXED_TERM("FIXED_TERM"),
        TEMPORARY("TEMPORARY"),
        INTERN("INTERN"),
        CIVIL_SERVANT("CIVIL_SERVANT"),
        CONTRACTUAL("CONTRACTUAL");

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