package eu.isygoit.enums;

/**
 * Nature of a budget envelope.
 *
 * <p>Describes the <b>type</b> of budget, not the nature of the lines it contains
 * (see {@link IEnumBudgetLineCategory} for that). An envelope can be an expense
 * budget, an income budget, or a mixed one — the latter is rare but legitimate
 * for self-contained project budgets.</p>
 */
public interface IEnumBudgetCategory {

    /**
     * Longest value is "INVESTMENT" (10 chars) — 30 gives comfortable margin.
     */
    int STR_ENUM_SIZE = 30;

    enum Types implements IEnum {

        // ── Expenses ────────────────────────────────────────────────────
        OPERATING("OPERATING"),                 // day-to-day running costs
        INVESTMENT("INVESTMENT"),               // capital expenditure
        PROJECT("PROJECT"),                     // project-specific budget
        EVENTS("EVENTS"),                       // institutional events

        // ── Income ──────────────────────────────────────────────────────
        SUBSIDY("SUBSIDY"),                     // government / institutional grants
        TUITION("TUITION"),                     // tuition fees
        DONATIONS("DONATIONS"),                 // donations, patronage
        ANCILLARY_INCOME("ANCILLARY_INCOME"),   // canteen, boarding, shop, paid trips

        // ── Mixed ───────────────────────────────────────────────────────
        MIXED("MIXED"),

        // ── Fallback ────────────────────────────────────────────────────
        OTHER("OTHER");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }

        /**
         * Income-oriented category?
         */
        public boolean isIncome() {
            return this == SUBSIDY || this == TUITION
                    || this == DONATIONS || this == ANCILLARY_INCOME;
        }

        /**
         * Expense-oriented category?
         */
        public boolean isExpense() {
            return this == OPERATING || this == INVESTMENT
                    || this == PROJECT || this == EVENTS;
        }

        /**
         * Mixed category?
         */
        public boolean isMixed() {
            return this == MIXED;
        }
    }
}