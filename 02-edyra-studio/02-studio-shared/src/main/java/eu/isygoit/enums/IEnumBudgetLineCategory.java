package eu.isygoit.enums;

/**
 * Budget line item category enumeration.
 *
 * <p>Correspond aux grandes masses d'un plan comptable d'établissement
 * scolaire. La distinction recette / dépense est portée par
 * {@link IEnumLineType}, la catégorie affine la nature de la ligne.</p>
 */
public interface IEnumBudgetLineCategory {

    /**
     * Longest value is "TUITION_INCOME" (14 chars) — 20 gives margin.
     */
    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {

        // ── Dépenses ────────────────────────────────────────────────────
        SALARY("SALARY"),                       // salaires, charges, indemnités
        EQUIPMENT("EQUIPMENT"),                 // équipements, immobilisations
        MAINTENANCE("MAINTENANCE"),             // entretien, réparations
        SUPPLIES("SUPPLIES"),                   // fournitures, consommables
        UTILITIES("UTILITIES"),                 // énergie, eau, télécoms
        TRANSPORT("TRANSPORT"),                 // transport, déplacements
        TRAINING("TRAINING"),                   // formation du personnel
        SERVICES("SERVICES"),                   // prestations externes

        // ── Recettes ────────────────────────────────────────────────────
        TUITION_INCOME("TUITION_INCOME"),       // frais de scolarité
        SUBSIDY_INCOME("SUBSIDY_INCOME"),       // subventions, dotations
        DONATION_INCOME("DONATION_INCOME"),     // dons, mécénat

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
    }
}