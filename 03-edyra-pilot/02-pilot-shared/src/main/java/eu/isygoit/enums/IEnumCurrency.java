package eu.isygoit.enums;

/**
 * Currencies an institution can use for its amounts (fees, payments, budgets, canteen prices...). The currency is
 * set once in the institution profile; amounts are displayed with it everywhere.
 */
public interface IEnumCurrency {

    int STR_ENUM_SIZE = 3; // ISO 4217 alphabetic code
    /**
     * The currency used when the institution has not chosen one yet.
     */
    Types DEFAULT = Types.EUR;

    enum Types implements IEnum {

        /**
         * Euro: Eurozone and select European territories.
         */
        EUR("EUR", "€", "978", 2, false),
        /**
         * Tunisian dinar: Tunisia. Divided in 1000 millimes.
         */
        TND("TND", "د. ت.", "788", 3, false),
        /**
         * US dollar: United States and associated territories.
         */
        USD("USD", "$", "840", 2, true);

        private final String meaning;
        private final String symbol;
        private final String numericCode;
        private final int fractionDigits;
        private final boolean symbolFirst;

        Types(String isoCode, String symbol, String numericCode, int fractionDigits, boolean symbolFirst) {
            this.meaning = isoCode;
            this.symbol = symbol;
            this.numericCode = numericCode;
            this.fractionDigits = fractionDigits;
            this.symbolFirst = symbolFirst;
        }

        @Override
        public String meaning() {
            return meaning;
        }

        /**
         * ISO 4217 alphabetic code, e.g. {@code EUR}.
         */
        public String isoCode() {
            return meaning;
        }

        /**
         * Display symbol, e.g. {@code €}.
         */
        public String symbol() {
            return symbol;
        }

        /**
         * ISO 4217 numeric code, e.g. {@code 978}.
         */
        public String numericCode() {
            return numericCode;
        }

        /**
         * Digits after the decimal separator an amount of this currency is shown with.
         */
        public int fractionDigits() {
            return fractionDigits;
        }

        /**
         * True when the symbol is written before the amount ({@code $12.50}), false after ({@code 12,50 €}).
         */
        public boolean symbolFirst() {
            return symbolFirst;
        }
    }
}
