package eu.isygoit.enums;

/**
 * Resource category enumeration.
 *
 * <p>Chaque valeur est accompagnée d'exemples représentatifs permettant
 * d'orienter le choix lors de la saisie d'une ressource dans EDYRA Studio.</p>
 */
public interface IEnumResourceCategory {

    /**
     * Longueur maximale des noms d'énumération.
     * La valeur la plus longue est "EQUIPEMENT_PEDAGOGIQUE" (22 caractères).
     */
    int STR_ENUM_SIZE = 30;

    enum Types implements IEnum {

        // ── Locaux / espaces ────────────────────────────────────────────────
        /**
         * Bâtiments, salles de classe, bureaux, laboratoires, gymnases.
         * Ex : "Bâtiment A", "Salle 101", "Laboratoire de physique".
         */
        LOCAUX("LOCAUX"),

        // ── Équipements et matériel ─────────────────────────────────────────
        /**
         * Équipements durables dédiés à l'enseignement.
         * Ex : "Tableau interactif", "Vidéoprojecteur", "Microscope binoculaire".
         */
        EQUIPEMENT_PEDAGOGIQUE("EQUIPEMENT_PEDAGOGIQUE"),

        /**
         * Matériel pédagogique non électrique ou consommable lentement.
         * Ex : "Globe terrestre", "Kit de géométrie", "Cartes murales".
         */
        MATERIEL_PEDAGOGIQUE("MATERIEL_PEDAGOGIQUE"),

        /**
         * Matériel informatique et réseau.
         * Ex : "Ordinateur portable", "Serveur NAS", "Switch 24 ports".
         */
        INFORMATIQUE("INFORMATIQUE"),

        /**
         * Équipements audiovisuels et multimédias.
         * Ex : "Téléviseur 55\"", "Caméra de surveillance", "Table de mixage".
         */
        AUDIOVISUEL("AUDIOVISUEL"),

        // ── Mobilier et véhicules ───────────────────────────────────────────
        /**
         * Mobilier scolaire et de bureau.
         * Ex : "Table élève", "Bureau direction", "Armoire métallique".
         */
        MOBILIER("MOBILIER"),

        /**
         * Véhicules de l'établissement.
         * Ex : "Minibus scolaire", "Voiture de service", "Scooter de livraison".
         */
        VEHICULE("VEHICULE"),

        // ── Services / consommables ─────────────────────────────────────────
        /**
         * Matériel et équipements liés à la restauration.
         * Ex : "Four professionnel", "Chariot de service", "Bain-marie".
         */
        RESTAURATION("RESTAURATION"),

        /**
         * Consommables et petites fournitures.
         * Ex : "Ramette A4", "Toner imprimante", "Craie", "Produits d'entretien".
         */
        FOURNITURES("FOURNITURES"),

        // ── Fallback ────────────────────────────────────────────────────────
        /**
         * Tout élément ne rentrant dans aucune autre catégorie.
         * Ex : "Abonnement logiciel", "Licence annuelle".
         */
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