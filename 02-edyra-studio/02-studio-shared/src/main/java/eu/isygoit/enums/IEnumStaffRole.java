package eu.isygoit.enums;

/**
 * Staff role enumeration.
 * <p>
 * Broad functional family of a staff member inside an education institution.
 * This is intentionally coarse-grained (one value per functional family) —
 * the fine-grained title is carried by {@code Staff.jobTitle}.
 * <p>
 * Covers all categories met in schools, universities, vocational centres,
 * research institutes and training organisations.
 */
public interface IEnumStaffRole {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code ADMINISTRATIVE} (14 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /* ── Core academic ──────────────────────────────────────────── */

        /**
         * Teacher, lecturer, professor, instructor, formateur.
         */
        TEACHER("TEACHER"),

        /**
         * Academic researcher (universities, research labs).
         */
        RESEARCHER("RESEARCHER"),

        /**
         * Head of department, dean, vice-principal, principal.
         */
        MANAGEMENT("MANAGEMENT"),

        /* ── Administrative & support ───────────────────────────────── */

        /**
         * Administrative staff: registrar, secretary, accountant, HR.
         */
        ADMINISTRATIVE("ADMINISTRATIVE"),

        /**
         * IT, lab technicians, maintenance, audio-visual.
         */
        TECHNICAL("TECHNICAL"),

        /**
         * Cleaning, security, cafeteria, transportation, front desk.
         */
        SERVICE("SERVICE"),

        /* ── Specialised pupil-support functions ────────────────────── */

        /**
         * School nurse, doctor, psychologist, social worker.
         */
        HEALTH("HEALTH"),

        /**
         * Career counsellor, academic advisor, orientation officer.
         */
        COUNSELLING("COUNSELLING"),

        /**
         * Librarian, archivist, documentation officer.
         */
        LIBRARY("LIBRARY"),

        /**
         * Learning support assistant, SEN aide, classroom assistant.
         */
        SUPPORT("SUPPORT"),

        /* ── Fallback ───────────────────────────────────────────────── */

        /**
         * Any other category not covered above.
         */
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