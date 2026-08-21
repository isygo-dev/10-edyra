package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO décrivant la présence d'un étudiant dans une année scolaire spécifique.
 * Permet de suivre l'historique des inscriptions d'un étudiant au fil des années.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentSchoolYearDto {

    // ─── Identifiant technique ──────────────────────────────────────────────
    private Long id;

    // ─── Références ──────────────────────────────────────────────────────────
    private Long studentId;           // Référence vers StudentDto
    private Long classId;              // Référence vers SchoolClassDto


    // ─── Informations contextuelles ─────────────────────────────────────────
    private String schoolYear;         // e.g., "2025-2026"
    private LocalDate enrollmentDate;  // Date d'inscription
    private String internalId;         // Numéro interne (ex: "2025-001")

    // ─── Statut ──────────────────────────────────────────────────────────────
    private EnrollmentStatus status;   // REGISTERED, ACTIVE, TRANSFERRED, WITHDRAWN, GRADUATED, SUSPENDED

    // ─── Options / Spécialités ──────────────────────────────────────────────
    private List<String> options;      // e.g., ["Latin", "Maths expertes", "SVT"]
    private String section;            // e.g., "Générale", "Technologique", "Professionnelle"

    // ─── Enums ──────────────────────────────────────────────────────────────
    public enum EnrollmentStatus {
        REGISTERED,   // Inscrit mais pas encore actif
        ACTIVE,       // Suit les cours
        TRANSFERRED,  // Transféré vers une autre classe
        WITHDRAWN,    // Démission / Retrait
        GRADUATED,    // Diplômé
        SUSPENDED     // Suspendu
    }
}