package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Service for managing compliance, audit logs, retention policies, risk assessments, and incidents.
 */
@Slf4j
@Service
public class ComplianceMockService {

    private final List<ComplianceDto> compliances = new ArrayList<>();
    private final List<AuditLogDto> auditLogs = new ArrayList<>();
    private final List<RetentionPolicyDto> retentionPolicies = new ArrayList<>();
    private final List<RiskAssessmentDto> riskAssessments = new ArrayList<>();
    private final List<IncidentDto> incidents = new ArrayList<>();

    private final AtomicLong complianceIdGen = new AtomicLong(1L);
    private final AtomicLong auditLogIdGen = new AtomicLong(1L);
    private final AtomicLong retentionPolicyIdGen = new AtomicLong(1L);
    private final AtomicLong riskAssessmentIdGen = new AtomicLong(1L);
    private final AtomicLong incidentIdGen = new AtomicLong(1L);

    public ComplianceMockService() {
        initMockData();
    }

    private void initMockData() {
        // ─── Compliance ────────────────────────────────────────────────
        compliances.add(ComplianceDto.builder()
                .id(complianceIdGen.getAndIncrement())
                .code("GDPR-2025")
                .name("RGPD 2025")
                .description("Conformité au Règlement Général sur la Protection des Données pour 2025")
                .status(IEnumComplianceStatus.Types.COMPLIANT)
                .assessmentDate(LocalDate.of(2025, 2, 15))
                .nextAssessmentDate(LocalDate.of(2026, 2, 15))
                .responsible("Mme. Sophie Dubois")
                .notes("Tous les processus conformes")
                .build());

        compliances.add(ComplianceDto.builder()
                .id(complianceIdGen.getAndIncrement())
                .code("ISO-27001")
                .name("ISO 27001 2025")
                .description("Certification sécurité de l'information")
                .status(IEnumComplianceStatus.Types.IN_PROGRESS)
                .assessmentDate(LocalDate.of(2025, 3, 1))
                .nextAssessmentDate(LocalDate.of(2025, 9, 1))
                .responsible("M. Thomas Moreau")
                .notes("Audit intermédiaire prévu en septembre")
                .build());

        compliances.add(ComplianceDto.builder()
                .id(complianceIdGen.getAndIncrement())
                .code("CNIL-2024")
                .name("CNIL 2024")
                .description("Contrôle CNIL 2024")
                .status(IEnumComplianceStatus.Types.NON_COMPLIANT)
                .assessmentDate(LocalDate.of(2024, 11, 10))
                .nextAssessmentDate(LocalDate.of(2025, 5, 10))
                .responsible("Mme. Isabelle Durand")
                .notes("Non-conformité sur la gestion des consentements")
                .build());

        // ─── Audit Logs ─────────────────────────────────────────────────
        auditLogs.add(AuditLogDto.builder()
                .id(auditLogIdGen.getAndIncrement())
                .userId("user-001")
                .userName("Jean Dupont")
                .action("VIEW_STUDENT_DATA")
                .target("Student: Lucas Martin (ID: S-1001)")
                .timestamp(LocalDateTime.now().minusHours(2))
                .ipAddress("192.168.1.45")
                .userAgent("Mozilla/5.0 ...")
                .result(IEnumAuditResult.Types.SUCCESS)
                .details("Consultation des notes de Lucas Martin")
                .build());

        auditLogs.add(AuditLogDto.builder()
                .id(auditLogIdGen.getAndIncrement())
                .userId("user-003")
                .userName("Pierre Bernard")
                .action("EXPORT_REPORT")
                .target("Report: 2025-04_T1")
                .timestamp(LocalDateTime.now().minusDays(1))
                .ipAddress("192.168.1.78")
                .userAgent("Chrome/120...")
                .result(IEnumAuditResult.Types.SUCCESS)
                .details("Export du rapport trimestriel")
                .build());

        auditLogs.add(AuditLogDto.builder()
                .id(auditLogIdGen.getAndIncrement())
                .userId("user-005")
                .userName("Nicolas Lefèvre")
                .action("MODIFY_STUDENT_DATA")
                .target("Student: Sarah Durand (ID: S-1005)")
                .timestamp(LocalDateTime.now().minusHours(5))
                .ipAddress("192.168.1.22")
                .userAgent("Firefox/115...")
                .result(IEnumAuditResult.Types.FAILURE)
                .details("Tentative de modification non autorisée")
                .build());

        // ─── Retention Policies ────────────────────────────────────────
        retentionPolicies.add(RetentionPolicyDto.builder()
                .id(retentionPolicyIdGen.getAndIncrement())
                .code("RET-STUDENT")
                .name("Student Records Retention")
                .dataCategory("STUDENT_RECORDS")
                .retentionYears(5)
                .autoPurge(true)
                .effectiveDate(LocalDate.of(2020, 1, 1))
                .active(true)
                .notes("Student records kept for 5 years after graduation")
                .build());

        retentionPolicies.add(RetentionPolicyDto.builder()
                .id(retentionPolicyIdGen.getAndIncrement())
                .code("RET-FINANCE")
                .name("Financial Records Retention")
                .dataCategory("FINANCIAL")
                .retentionYears(10)
                .autoPurge(false)
                .effectiveDate(LocalDate.of(2018, 1, 1))
                .active(true)
                .notes("Financial records kept for 10 years by law")
                .build());

        retentionPolicies.add(RetentionPolicyDto.builder()
                .id(retentionPolicyIdGen.getAndIncrement())
                .code("RET-STAFF")
                .name("Staff Records Retention")
                .dataCategory("HR_RECORDS")
                .retentionYears(7)
                .autoPurge(true)
                .effectiveDate(LocalDate.of(2019, 1, 1))
                .active(false)
                .notes("Pending review")
                .build());

        // ─── Risk Assessments ──────────────────────────────────────────
        riskAssessments.add(RiskAssessmentDto.builder()
                .id(riskAssessmentIdGen.getAndIncrement())
                .name("Data Breach Risk 2025")
                .riskLevel(IEnumRiskLevel.Types.MEDIUM)
                .category("CYBERSECURITY")
                .description("Risk of data breach from phishing attacks")
                .assessmentDate(LocalDate.of(2025, 1, 15))
                .reviewDate(LocalDate.of(2025, 7, 15))
                .mitigationPlan("Implement MFA and phishing training")
                .responsible("M. Thomas Moreau")
                .status(IEnumRiskAssessmentStatus.Types.IN_PROGRESS)
                .notes("MFA deployment scheduled for Q2")
                .build());

        riskAssessments.add(RiskAssessmentDto.builder()
                .id(riskAssessmentIdGen.getAndIncrement())
                .name("Physical Access Risk")
                .riskLevel(IEnumRiskLevel.Types.LOW)
                .category("PHYSICAL")
                .description("Unauthorized access to server room")
                .assessmentDate(LocalDate.of(2025, 2, 1))
                .reviewDate(LocalDate.of(2025, 8, 1))
                .mitigationPlan("Install biometric access control")
                .responsible("M. Pierre Bernard")
                .status(IEnumRiskAssessmentStatus.Types.OPEN)
                .notes("Biometric system ordered")
                .build());

        // ─── Incidents ──────────────────────────────────────────────────
        incidents.add(IncidentDto.builder()
                .id(incidentIdGen.getAndIncrement())
                .code("INC-2025-001")
                .title("Phishing email reported")
                .description("A phishing email was received by 3 staff members")
                .severity(IEnumIncidentSeverity.Types.HIGH)
                .status(IEnumIncidentStatus.Types.RESOLVED)
                .reportedDate(LocalDateTime.now().minusDays(3))
                .resolvedDate(LocalDateTime.now().minusDays(1))
                .reportedBy("Mme. Marie Martin")
                .assignedTo("M. Thomas Moreau")
                .resolutionNotes("All staff informed, firewall rules updated")
                .build());

        incidents.add(IncidentDto.builder()
                .id(incidentIdGen.getAndIncrement())
                .code("INC-2025-002")
                .title("Data breach attempt")
                .description("Suspicious attempt to export student data from outside network")
                .severity(IEnumIncidentSeverity.Types.CRITICAL)
                .status(IEnumIncidentStatus.Types.INVESTIGATING)
                .reportedDate(LocalDateTime.now().minusHours(6))
                .resolvedDate(null)
                .reportedBy("Security System")
                .assignedTo("M. Thomas Moreau")
                .resolutionNotes("Investigating source IP...")
                .build());

        // Set generators to continue from next IDs
        // We'll just let them increment naturally; we used getAndIncrement so they're already set.
    }

    // ─── Compliance CRUD ──────────────────────────────────────────────

    public List<ComplianceDto> findAllCompliance() {
        return new ArrayList<>(compliances);
    }

    public Optional<ComplianceDto> findComplianceById(Long id) {
        return compliances.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public ComplianceDto saveCompliance(ComplianceDto dto) {
        if (dto.getId() == null) {
            dto.setId(complianceIdGen.getAndIncrement());
            if (dto.getStatus() == null) dto.setStatus(IEnumComplianceStatus.Types.IN_PROGRESS);
            compliances.add(dto);
        } else {
            Optional<ComplianceDto> existing = findComplianceById(dto.getId());
            if (existing.isPresent()) {
                int index = compliances.indexOf(existing.get());
                compliances.set(index, dto);
            } else {
                throw new RuntimeException("Compliance not found with id: " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteComplianceById(Long id) {
        compliances.removeIf(c -> c.getId().equals(id));
    }

    // ─── Audit Logs ────────────────────────────────────────────────────

    public List<AuditLogDto> findAllAuditLogs() {
        return new ArrayList<>(auditLogs);
    }

    public List<AuditLogDto> searchAuditLogs(String query) {
        if (query == null || query.isBlank()) return findAllAuditLogs();
        String lower = query.toLowerCase();
        return auditLogs.stream()
                .filter(log -> log.getUserId().toLowerCase().contains(lower) ||
                        log.getUserName().toLowerCase().contains(lower) ||
                        log.getAction().toLowerCase().contains(lower) ||
                        log.getTarget().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    // ─── Retention Policies ───────────────────────────────────────────

    public List<RetentionPolicyDto> findAllRetentionPolicies() {
        return new ArrayList<>(retentionPolicies);
    }

    public Optional<RetentionPolicyDto> findRetentionPolicyById(Long id) {
        return retentionPolicies.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public RetentionPolicyDto saveRetentionPolicy(RetentionPolicyDto dto) {
        if (dto.getId() == null) {
            dto.setId(retentionPolicyIdGen.getAndIncrement());
            retentionPolicies.add(dto);
        } else {
            Optional<RetentionPolicyDto> existing = findRetentionPolicyById(dto.getId());
            if (existing.isPresent()) {
                int index = retentionPolicies.indexOf(existing.get());
                retentionPolicies.set(index, dto);
            } else {
                throw new RuntimeException("Retention policy not found with id: " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteRetentionPolicyById(Long id) {
        retentionPolicies.removeIf(p -> p.getId().equals(id));
    }

    // ─── Risk Assessments ─────────────────────────────────────────────

    public List<RiskAssessmentDto> findAllRiskAssessments() {
        return new ArrayList<>(riskAssessments);
    }

    public Optional<RiskAssessmentDto> findRiskAssessmentById(Long id) {
        return riskAssessments.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public RiskAssessmentDto saveRiskAssessment(RiskAssessmentDto dto) {
        if (dto.getId() == null) {
            dto.setId(riskAssessmentIdGen.getAndIncrement());
            riskAssessments.add(dto);
        } else {
            Optional<RiskAssessmentDto> existing = findRiskAssessmentById(dto.getId());
            if (existing.isPresent()) {
                int index = riskAssessments.indexOf(existing.get());
                riskAssessments.set(index, dto);
            } else {
                throw new RuntimeException("Risk assessment not found with id: " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteRiskAssessmentById(Long id) {
        riskAssessments.removeIf(r -> r.getId().equals(id));
    }

    // ─── Incidents ─────────────────────────────────────────────────────

    public List<IncidentDto> findAllIncidents() {
        return new ArrayList<>(incidents);
    }

    public Optional<IncidentDto> findIncidentById(Long id) {
        return incidents.stream().filter(i -> i.getId().equals(id)).findFirst();
    }

    public IncidentDto saveIncident(IncidentDto dto) {
        if (dto.getId() == null) {
            dto.setId(incidentIdGen.getAndIncrement());
            if (dto.getCode() == null || dto.getCode().isBlank()) {
                dto.setCode(generateIncidentCode());
            }
            incidents.add(dto);
        } else {
            Optional<IncidentDto> existing = findIncidentById(dto.getId());
            if (existing.isPresent()) {
                int index = incidents.indexOf(existing.get());
                incidents.set(index, dto);
            } else {
                throw new RuntimeException("Incident not found with id: " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteIncidentById(Long id) {
        incidents.removeIf(i -> i.getId().equals(id));
    }

    private String generateIncidentCode() {
        long count = incidents.size() + 1;
        return "INC-" + LocalDate.now().getYear() + "-" + String.format("%03d", count);
    }
}