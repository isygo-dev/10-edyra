package eu.isygoit.enums;

/**
 * Digits numbers and dates are written with. Set in the institution profile; it mostly matters for Arabic, where both
 * styles are in use.
 */
public interface IEnumNumeralSystem {

    int STR_ENUM_SIZE = 12;
    Types DEFAULT = Types.LATIN;

    enum Types implements IEnum {

        /**
         * Latin digits: {@code 1,600,000}.
         */
        LATIN("LATIN", "latn", "1,600,000"),
        /**
         * Arabic-Indic digits: {@code ١٬٦٠٠٬٠٠٠}.
         */
        ARABIC_INDIC("ARABIC_INDIC", "arab", "١٬٦٠٠٬٠٠٠");

        private final String meaning;
        private final String unicodeKey;
        private final String sample;

        Types(String meaning, String unicodeKey, String sample) {
            this.meaning = meaning;
            this.unicodeKey = unicodeKey;
            this.sample = sample;
        }

        @Override
        public String meaning() {
            return meaning;
        }

        /**
         * Unicode numbering system key ({@code latn}, {@code arab}) used to format numbers.
         */
        public String unicodeKey() {
            return unicodeKey;
        }

        /**
         * An example number written in this style.
         */
        public String sample() {
            return sample;
        }
    }
}
