package eu.isygoit.service.edyra;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.enums.IEnumRegulationValueType;
import eu.isygoit.enums.IEnumScriptLanguage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class RegulationMockService implements RegulationServiceApi {

    private final List<RegulationDto> regulations = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public RegulationMockService() {
        initMockData();
    }

    // ==================================================================
    // Mock data — a representative set covering every mode / scope
    // ==================================================================

    private void initMockData() {
        long id = 1L;

        // ═══════════════════════════════════════════════════════════════
        // GRADING — 10 règles (dont 1 SCRIPT et 1 future version)
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.passing-grade",
                IEnumRegulationValueType.Types.INTEGER, "10",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Note minimale de validation pour tous les niveaux",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.max-grade",
                IEnumRegulationValueType.Types.INTEGER, "20",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Note maximale autorisée",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.min-grade",
                IEnumRegulationValueType.Types.INTEGER, "0",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Note minimale autorisée",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.rounding",
                IEnumRegulationValueType.Types.STRING, "HALF_UP",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Mode d'arrondi des moyennes (HALF_UP, HALF_DOWN, FLOOR, CEIL)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.coefficient-default",
                IEnumRegulationValueType.Types.DECIMAL, "1.0",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Coefficient par défaut appliqué aux matières sans coefficient explicite",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.resit-allowed",
                IEnumRegulationValueType.Types.BOOLEAN, "true",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Autoriser les rattrapages",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.system",
                IEnumRegulationValueType.Types.STRING, "PERCENTAGE",
                IEnumRegulationScopeType.Types.INSTITUTION, "INST-001",
                "Système de notation par défaut de l'établissement",
                LocalDate.of(2024, 9, 1), null, true));

        // Override au niveau LEVEL (cycle licence → ECTS)
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.system",
                IEnumRegulationValueType.Types.STRING, "ECTS",
                IEnumRegulationScopeType.Types.LEVEL, "LIC",
                "Système ECTS pour le cycle licence",
                LocalDate.of(2024, 9, 1), null, true));

        // SCRIPT — normalisation d'une note en pourcentage
        regulations.add(script(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.normalize",
                IEnumScriptLanguage.Types.GROOVY,
                "def max = input.maxGrade() ?: 20\n"
                        + "def pct = (input.grade() / max) * 100\n"
                        + "return Math.round(pct * 100) / 100.0",
                "com.edyra.rules.grading.GradeInput",
                "java.lang.Double",
                "Normalisation d'une note en pourcentage",
                IEnumRegulationScopeType.Types.LEVEL, "LYC",
                LocalDate.of(2024, 9, 1), null, true));

        // Version future — note de passage renforcée à partir de 2026
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GRADING,
                "grading.passing-grade",
                IEnumRegulationValueType.Types.INTEGER, "12",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Note de passage renforcée à partir de 2026",
                LocalDate.of(2026, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // ATTENDANCE — 7 règles (dont 1 SCRIPT)
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.max-absences",
                IEnumRegulationValueType.Types.INTEGER, "20",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Nombre maximal d'absences non justifiées par an",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.alert-threshold",
                IEnumRegulationValueType.Types.INTEGER, "10",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Seuil de déclenchement d'alerte avant atteinte du plafond",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.justification-delay-days",
                IEnumRegulationValueType.Types.INTEGER, "5",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Délai de dépôt d'un justificatif d'absence (jours)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.late-threshold-minutes",
                IEnumRegulationValueType.Types.INTEGER, "15",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Délai au-delà duquel un retard est comptabilisé",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.late-equals-absence",
                false,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Compter 3 retards comme 1 absence",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.roll-call-required",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Appel obligatoire à chaque séance",
                LocalDate.of(2024, 9, 1), null, true));

        // SCRIPT — décision de blocage/alerte
        regulations.add(script(id++,
                IEnumRegulationCategory.Types.ATTENDANCE,
                "attendance.decision",
                IEnumScriptLanguage.Types.SPEL,
                "#input.absencesYear() > 20 ? 'BLOCKED' : "
                        + "#input.absencesYear() > 10 ? 'ALERT'  : 'OK'",
                "com.edyra.rules.absence.AbsenceInput",
                "java.lang.String",
                "Décision de blocage/alerte selon le volume d'absences annuelles",
                IEnumRegulationScopeType.Types.CLASS, "6A",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // ENROLLMENT — 5 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ENROLLMENT,
                "enrollment.max-class-size",
                IEnumRegulationValueType.Types.INTEGER, "30",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Effectif maximal par classe",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ENROLLMENT,
                "enrollment.min-class-size",
                IEnumRegulationValueType.Types.INTEGER, "15",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Effectif minimal pour ouvrir une classe",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.ENROLLMENT,
                "enrollment.registration-open",
                true,
                IEnumRegulationScopeType.Types.SCHOOL_YEAR, "2025-2026",
                "Campagne d'inscription ouverte pour l'année 2025-2026",
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 9, 30), true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ENROLLMENT,
                "enrollment.late-fee",
                IEnumRegulationValueType.Types.DECIMAL, "50.00",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Frais supplémentaires pour inscription tardive (EUR)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.ENROLLMENT,
                "enrollment.requires-interview",
                true,
                IEnumRegulationScopeType.Types.LEVEL, "LYC",
                "Entretien obligatoire pour l'admission au lycée",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // CURRICULUM — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.CURRICULUM,
                "curriculum.min-subjects-per-level",
                IEnumRegulationValueType.Types.INTEGER, "5",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Nombre minimum de matières par niveau",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.CURRICULUM,
                "curriculum.max-subjects-per-level",
                IEnumRegulationValueType.Types.INTEGER, "15",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Nombre maximum de matières par niveau",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.CURRICULUM,
                "curriculum.weekly-hours-max",
                IEnumRegulationValueType.Types.INTEGER, "32",
                IEnumRegulationScopeType.Types.LEVEL, "LYC",
                "Charge horaire hebdomadaire maximale (lycée)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(jsonRule(id++,
                IEnumRegulationCategory.Types.CURRICULUM,
                "curriculum.languages-required",
                "[\"fr\",\"en\"]",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Langues vivantes obligatoires dans le cursus",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // ASSESSMENT — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(jsonRule(id++,
                IEnumRegulationCategory.Types.ASSESSMENT,
                "assessment.types-allowed",
                "[\"EXAM\",\"QUIZ\",\"PROJECT\",\"ORAL\",\"PRACTICAL\"]",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Types d'évaluations autorisés",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ASSESSMENT,
                "assessment.exam-duration-max-minutes",
                IEnumRegulationValueType.Types.INTEGER, "240",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée maximale d'un examen (minutes)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.ASSESSMENT,
                "assessment.anonymous-correction",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Correction anonyme obligatoire pour les examens",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.ASSESSMENT,
                "assessment.resit-max-attempts",
                IEnumRegulationValueType.Types.INTEGER, "2",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Nombre maximum de tentatives de rattrapage",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // DISCIPLINE — 4 règles (dont 1 inactive)
        // ═══════════════════════════════════════════════════════════════
        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.DISCIPLINE,
                "discipline.phone-allowed",
                false,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Usage du téléphone portable autorisé en classe",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.DISCIPLINE,
                "discipline.uniform-required",
                true,
                IEnumRegulationScopeType.Types.LEVEL, "LYC",
                "Port de l'uniforme obligatoire au lycée",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.DISCIPLINE,
                "discipline.suspension-max-days",
                IEnumRegulationValueType.Types.INTEGER, "8",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée maximale d'une suspension (jours)",
                LocalDate.of(2024, 9, 1), null, true));

        // Brouillon — non actif
        regulations.add(jsonRule(id++,
                IEnumRegulationCategory.Types.DISCIPLINE,
                "discipline.sanction-levels",
                "[\"WARNING\",\"DETENTION\",\"SUSPENSION\",\"EXCLUSION\"]",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Échelle des sanctions (brouillon, non active)",
                null, null, false));

        // ═══════════════════════════════════════════════════════════════
        // STAFFING — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.STAFFING,
                "staffing.max-classes-per-teacher",
                IEnumRegulationValueType.Types.INTEGER, "6",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Nombre maximal de classes affectées à un enseignant",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.STAFFING,
                "staffing.replacement-required-hours",
                IEnumRegulationValueType.Types.INTEGER, "4",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Seuil d'heures déclenchant un remplacement obligatoire",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.STAFFING,
                "staffing.teacher-student-ratio",
                IEnumRegulationValueType.Types.DECIMAL, "0.05",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Ratio cible enseignants / élèves",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.STAFFING,
                "staffing.trial-period-months",
                IEnumRegulationValueType.Types.INTEGER, "3",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée de la période d'essai (mois)",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // WORKLOAD — 3 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.WORKLOAD,
                "workload.max-weekly-hours",
                IEnumRegulationValueType.Types.INTEGER, "18",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Charge horaire hebdomadaire maximale par enseignant",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.WORKLOAD,
                "workload.overtime-rate",
                IEnumRegulationValueType.Types.DECIMAL, "1.25",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Coefficient appliqué aux heures supplémentaires",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.WORKLOAD,
                "workload.weekend-work-allowed",
                false,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Autoriser le travail le week-end",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // BUDGET — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.BUDGET,
                "budget.fiscal-year-start",
                IEnumRegulationValueType.Types.DATE, "2025-09-01",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Date de début de l'exercice budgétaire",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.BUDGET,
                "budget.approval-threshold",
                IEnumRegulationValueType.Types.DECIMAL, "5000.00",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Seuil au-delà duquel une dépense requiert approbation (EUR)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.BUDGET,
                "budget.currency",
                IEnumRegulationValueType.Types.STRING, "EUR",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Devise par défaut de l'établissement",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.BUDGET,
                "budget.cost-per-student-target",
                IEnumRegulationValueType.Types.DECIMAL, "8500.00",
                IEnumRegulationScopeType.Types.SCHOOL_YEAR, "2025-2026",
                "Coût cible par élève pour l'année 2025-2026 (EUR)",
                LocalDate.of(2025, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // RESOURCES — 3 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.RESOURCES,
                "resources.room-capacity-default",
                IEnumRegulationValueType.Types.INTEGER, "30",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Capacité par défaut d'une salle non renseignée",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.RESOURCES,
                "resources.equipment-replacement-years",
                IEnumRegulationValueType.Types.INTEGER, "5",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée de vie d'un équipement avant remplacement (années)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.RESOURCES,
                "resources.library-open-hours",
                IEnumRegulationValueType.Types.STRING, "08:00-19:00",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Horaires d'ouverture de la bibliothèque",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // COMMUNICATION — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.COMMUNICATION,
                "communication.sender-email",
                IEnumRegulationValueType.Types.STRING, "noreply@edyra-education.com",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Adresse d'envoi des notifications officielles",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.COMMUNICATION,
                "communication.allow-mass-mailing",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Autoriser les envois de masse (toutes familles, tous enseignants)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.COMMUNICATION,
                "communication.max-attachment-size-mb",
                IEnumRegulationValueType.Types.INTEGER, "10",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Taille maximale d'une pièce jointe (Mo)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.COMMUNICATION,
                "communication.archive-retention-days",
                IEnumRegulationValueType.Types.INTEGER, "730",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée de conservation des communications archivées (jours)",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // COMPLIANCE — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.COMPLIANCE,
                "compliance.retention-days",
                IEnumRegulationValueType.Types.INTEGER, "365",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée de rétention des données avant purge automatique",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.COMPLIANCE,
                "compliance.gdpr-dpo-email",
                IEnumRegulationValueType.Types.STRING, "dpo@edyra-education.com",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Adresse du Délégué à la Protection des Données",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.COMPLIANCE,
                "compliance.audit-log-enabled",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Journalisation obligatoire des accès aux données sensibles",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.COMPLIANCE,
                "compliance.data-export-requires-approval",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Export de données soumis à approbation préalable",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // SECURITY — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.SECURITY,
                "security.password-min-length",
                IEnumRegulationValueType.Types.INTEGER, "12",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Longueur minimale d'un mot de passe",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.SECURITY,
                "security.password-require-special",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Exiger au moins un caractère spécial dans les mots de passe",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.SECURITY,
                "security.session-timeout-minutes",
                IEnumRegulationValueType.Types.INTEGER, "30",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée d'inactivité avant déconnexion automatique (minutes)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(booleanRule(id++,
                IEnumRegulationCategory.Types.SECURITY,
                "security.mfa-required-admin",
                true,
                IEnumRegulationScopeType.Types.TENANT, null,
                "Authentification multifacteur obligatoire pour les administrateurs",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // TIMETABLE — 4 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.TIMETABLE,
                "timetable.class-duration-minutes",
                IEnumRegulationValueType.Types.INTEGER, "55",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée standard d'une séance (minutes)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.TIMETABLE,
                "timetable.break-duration-minutes",
                IEnumRegulationValueType.Types.INTEGER, "15",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Durée standard d'une pause (minutes)",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.TIMETABLE,
                "timetable.day-start",
                IEnumRegulationValueType.Types.STRING, "08:00",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Heure de début de la journée scolaire",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.TIMETABLE,
                "timetable.day-end",
                IEnumRegulationValueType.Types.STRING, "18:00",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Heure de fin de la journée scolaire",
                LocalDate.of(2024, 9, 1), null, true));

        // ═══════════════════════════════════════════════════════════════
        // GENERAL — 3 règles
        // ═══════════════════════════════════════════════════════════════
        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GENERAL,
                "general.default-language",
                IEnumRegulationValueType.Types.STRING, "fr",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Langue par défaut de l'établissement",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GENERAL,
                "general.timezone",
                IEnumRegulationValueType.Types.STRING, "Europe/Paris",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Fuseau horaire de référence",
                LocalDate.of(2024, 9, 1), null, true));

        regulations.add(value(id++,
                IEnumRegulationCategory.Types.GENERAL,
                "general.date-format",
                IEnumRegulationValueType.Types.STRING, "DD/MM/YYYY",
                IEnumRegulationScopeType.Types.TENANT, null,
                "Format d'affichage des dates",
                LocalDate.of(2024, 9, 1), null, true));

        idGenerator.set(id);

        log.info("RegulationServiceApi initialised with {} regulations", regulations.size());
    }

    // ─── Helpers de construction ────────────────────────────────────
    private RegulationDto value(long id,
                                IEnumRegulationCategory.Types category,
                                String key,
                                IEnumRegulationValueType.Types valueType,
                                String value,
                                IEnumRegulationScopeType.Types scopeType,
                                String scopeRef,
                                String description,
                                LocalDate effectiveFrom,
                                LocalDate effectiveTo,
                                boolean active) {
        return RegulationDto.builder()
                .id(id)
                .category(category)
                .key(key)
                .mode(IEnumRegulationMode.Types.VALUE)
                .valueType(valueType)
                .scopeType(scopeType)
                .scopeRef(scopeRef)
                .description(description)
                .effectiveFrom(effectiveFrom)
                .effectiveTo(effectiveTo)
                .active(active)
                .value(value)
                .build();
    }

    private RegulationDto script(long id,
                                 IEnumRegulationCategory.Types category,
                                 String key,
                                 IEnumScriptLanguage.Types language,
                                 String script,
                                 String inputType,
                                 String outputType,
                                 String description,
                                 IEnumRegulationScopeType.Types scopeType,
                                 String scopeRef,
                                 LocalDate effectiveFrom,
                                 LocalDate effectiveTo,
                                 boolean active) {
        return RegulationDto.builder()
                .id(id)
                .category(category)
                .key(key)
                .mode(IEnumRegulationMode.Types.SCRIPT)
                .scopeType(scopeType)
                .scopeRef(scopeRef)
                .description(description)
                .effectiveFrom(effectiveFrom)
                .effectiveTo(effectiveTo)
                .active(active)
                .scriptLanguage(language)
                .script(script)
                .inputType(inputType)
                .outputType(outputType)
                .scriptHash(mockHash(script))
                .build();
    }

    /** Stand-in hash — production code computes SHA-256 server-side. */
    private String mockHash(String payload) {
        return Integer.toHexString(Objects.requireNonNullElse(payload, "").hashCode());
    }

    // ==================================================================
    // IMappedCrudFetchApi
    // ==================================================================

    @Override
    public ResponseEntity<List<RegulationMinDto>> findAllList() {
        return ResponseEntity.ok(regulations.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<RegulationDto>> findAllListFull() {
        return ResponseEntity.ok(regulations.stream()
                .map(this::copy)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RegulationMinDto>> findAll(Integer page, Integer size) {
        List<RegulationMinDto> list = regulations.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RegulationDto>> findAllFull(Integer page, Integer size) {
        List<RegulationDto> list = regulations.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<RegulationDto> findById(Long id) {
        return regulations.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .map(r -> ResponseEntity.ok(copy(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) regulations.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RegulationDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        // Mock: ignore criteria — return everything
        List<RegulationDto> filtered = regulations.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new LinkedHashMap<>();
        criteria.put("category",   "Enum — " + Arrays.toString(IEnumRegulationCategory.Types.values()));
        criteria.put("key",        "String (exact or prefix, e.g. 'grading.*')");
        criteria.put("mode",       "Enum — " + Arrays.toString(IEnumRegulationMode.Types.values()));
        criteria.put("valueType",  "Enum — " + Arrays.toString(IEnumRegulationValueType.Types.values()));
        criteria.put("scopeType",  "Enum — " + Arrays.toString(IEnumRegulationScopeType.Types.values()));
        criteria.put("scopeRef",   "String (exact match)");
        criteria.put("active",     "Boolean (true/false)");
        criteria.put("effectiveFrom", "Date (>= comparison)");
        criteria.put("effectiveTo",   "Date (<= comparison)");
        return ResponseEntity.ok(criteria);
    }

    // ==================================================================
    // IMappedCrudPersistApi
    // ==================================================================

    @Override
    public ResponseEntity<RegulationDto> create(RegulationDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        if (!isInternallyConsistent(object)) {
            return ResponseEntity.badRequest().build();
        }
        object.setId(idGenerator.getAndIncrement());
        if (object.getActive() == null) {
            object.setActive(Boolean.TRUE);
        }
        if (IEnumRegulationMode.Types.SCRIPT.equals(object.getMode())) {
            object.setScriptHash(mockHash(object.getScript()));
        }
        regulations.add(object);
        log.info("Regulation created: key={} mode={} scope={}/{}",
                object.getKey(), object.getMode(), object.getScopeType(), object.getScopeRef());
        return ResponseEntity.status(HttpStatus.CREATED).body(copy(object));
    }

    @Override
    public ResponseEntity<List<RegulationDto>> createBatch(List<RegulationDto> objects) {
        if (objects == null || objects.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        List<RegulationDto> created = new ArrayList<>();
        for (RegulationDto dto : objects) {
            if (dto.getId() != null && existsById(dto.getId())) {
                continue; // skip conflicts
            }
            if (!isInternallyConsistent(dto)) {
                continue; // skip invalid
            }
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getActive() == null) {
                dto.setActive(Boolean.TRUE);
            }
            if (IEnumRegulationMode.Types.SCRIPT.equals(dto.getMode())) {
                dto.setScriptHash(mockHash(dto.getScript()));
            }
            regulations.add(dto);
            created.add(copy(dto));
        }
        if (created.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        log.info("Regulation batch created: {} record(s)", created.size());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<RegulationDto> update(Long id, RegulationDto object) {
        int index = indexOf(id);
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        // Identity is immutable
        RegulationDto existing = regulations.get(index);
        object.setId(id);
        object.setCategory(existing.getCategory());
        object.setKey(existing.getKey());
        object.setScopeType(existing.getScopeType());
        // Recompute hash if SCRIPT
        if (IEnumRegulationMode.Types.SCRIPT.equals(object.getMode())) {
            object.setScriptHash(mockHash(object.getScript()));
        } else {
            object.setScriptHash(null);
        }
        if (!isInternallyConsistent(object)) {
            return ResponseEntity.badRequest().build();
        }
        regulations.set(index, object);
        log.info("Regulation updated: id={} key={}", id, object.getKey());
        return ResponseEntity.ok(copy(object));
    }

    // ==================================================================
    // IMappedCrudDeleteApi
    // ==================================================================

    @Override
    public ResponseEntity<?> delete(Long id) {
        if (!existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        regulations.removeIf(r -> r.getId().equals(id));
        log.info("Regulation deleted: id={}", id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        boolean anyRemoved = false;
        for (Long id : ids) {
            if (existsById(id)) {
                regulations.removeIf(r -> r.getId().equals(id));
                anyRemoved = true;
            }
        }
        log.info("Regulation batch deleted: requested={} removed={}", ids.size(), anyRemoved);
        return anyRemoved ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ==================================================================
    // Helper methods
    // ==================================================================

    private boolean existsById(Long id) {
        return regulations.stream().anyMatch(r -> r.getId().equals(id));
    }

    private int indexOf(Long id) {
        for (int i = 0; i < regulations.size(); i++) {
            if (regulations.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Invariants croisés — validés avant persistance.
     * <ul>
     *     <li>{@code VALUE} → {@code value != null}, aucun champ SCRIPT</li>
     *     <li>{@code SCRIPT} → {@code script != null} + I/O + language, {@code value == null}</li>
     *     <li>{@code TENANT} → {@code scopeRef == null}, sinon {@code scopeRef != null}</li>
     *     <li>{@code effectiveTo >= effectiveFrom}</li>
     * </ul>
     */
    private boolean isInternallyConsistent(RegulationDto dto) {
        if (dto.getMode() == null || dto.getScopeType() == null) {
            return false;
        }
        // MODE consistency
        if (IEnumRegulationMode.Types.VALUE.equals(dto.getMode())) {
            if (dto.getValue() == null || dto.getValue().isBlank()) return false;
            if (dto.getScript() != null || dto.getScriptLanguage() != null) return false;
            if (dto.getInputType() != null || dto.getOutputType() != null) return false;
        } else if (IEnumRegulationMode.Types.SCRIPT.equals(dto.getMode())) {
            if (dto.getScript() == null || dto.getScript().isBlank()) return false;
            if (dto.getScriptLanguage() == null) return false;
            if (dto.getInputType() == null || dto.getOutputType() == null) return false;
            if (dto.getValue() != null) return false;
        } else {
            return false;
        }
        // SCOPE consistency
        if (IEnumRegulationScopeType.Types.TENANT.equals(dto.getScopeType())) {
            if (dto.getScopeRef() != null) return false;
        } else {
            if (dto.getScopeRef() == null || dto.getScopeRef().isBlank()) return false;
        }
        // Temporal consistency
        if (dto.getEffectiveFrom() != null && dto.getEffectiveTo() != null) {
            if (dto.getEffectiveTo().isBefore(dto.getEffectiveFrom())) return false;
        }
        return true;
    }

    /** Minimal projection for list endpoints. */
    private RegulationMinDto toMinDto(RegulationDto full) {
        return RegulationMinDto.builder()
                .id(full.getId())
                .category(full.getCategory())
                .key(full.getKey())
                .mode(full.getMode())
                .valueType(full.getValueType())
                .scopeType(full.getScopeType())
                .scopeRef(full.getScopeRef())
                .effectiveFrom(full.getEffectiveFrom())
                .effectiveTo(full.getEffectiveTo())
                .description(full.getDescription())
                .active(full.getActive())
                .build();
    }

    /** Deep copy — callers cannot mutate internal state. */
    private RegulationDto copy(RegulationDto src) {
        if (src == null) return null;
        return RegulationDto.builder()
                .id(src.getId())
                .category(src.getCategory())
                .key(src.getKey())
                .mode(src.getMode())
                .valueType(src.getValueType())
                .scopeType(src.getScopeType())
                .scopeRef(src.getScopeRef())
                .effectiveFrom(src.getEffectiveFrom())
                .effectiveTo(src.getEffectiveTo())
                .description(src.getDescription())
                .active(src.getActive())
                .value(src.getValue())
                .scriptLanguage(src.getScriptLanguage())
                .script(src.getScript())
                .inputType(src.getInputType())
                .outputType(src.getOutputType())
                .scriptHash(src.getScriptHash())
                .build();
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> buildPaginatedResponse(
            List<T> fullList, Integer page, Integer size) {
        int pageNum  = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        int total    = fullList.size();
        int fromIndex = Math.min(pageNum * pageSize, total);
        int toIndex   = Math.min(fromIndex + pageSize, total);
        List<T> content = (fromIndex < toIndex)
                ? fullList.subList(fromIndex, toIndex)
                : Collections.emptyList();
        PaginatedResponseDto<T> response = PaginatedResponseDto.<T>builder()
                .content(content)
                .pageNumber(pageNum)
                .pageSize(pageSize)
                .totalElements((long) total)
                .totalPages((int) Math.ceil((double) total / pageSize))
                .build();
        return ResponseEntity.ok(response);
    }

    /** Raccourci pour les règles booléennes. */
    private RegulationDto booleanRule(long id,
                                      IEnumRegulationCategory.Types category,
                                      String key,
                                      boolean value,
                                      IEnumRegulationScopeType.Types scopeType,
                                      String scopeRef,
                                      String description,
                                      LocalDate effectiveFrom,
                                      LocalDate effectiveTo,
                                      boolean active) {
        return value(id, category, key,
                IEnumRegulationValueType.Types.BOOLEAN,
                Boolean.toString(value),
                scopeType, scopeRef, description,
                effectiveFrom, effectiveTo, active);
    }

    /** Raccourci pour les règles JSON. */
    private RegulationDto jsonRule(long id,
                                   IEnumRegulationCategory.Types category,
                                   String key,
                                   String json,
                                   IEnumRegulationScopeType.Types scopeType,
                                   String scopeRef,
                                   String description,
                                   LocalDate effectiveFrom,
                                   LocalDate effectiveTo,
                                   boolean active) {
        return value(id, category, key,
                IEnumRegulationValueType.Types.JSON,
                json,
                scopeType, scopeRef, description,
                effectiveFrom, effectiveTo, active);
    }
}