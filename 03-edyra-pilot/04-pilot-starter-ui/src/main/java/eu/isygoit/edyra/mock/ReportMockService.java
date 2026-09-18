package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumReportType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class ReportMockService {

    private final List<ReportDto> reports = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public ReportMockService() {
        initMockData();
    }

    private void initMockData() {
        reports.add(ReportDto.builder()
                .id(1L)
                .name("Bilan académique T1")
                .type(IEnumReportType.Types.ACADEMIC)
                .description("Résultats du premier trimestre par classe et matière")
                .parameters(Map.of(
                        "dateFrom", "2025-09-01",
                        "dateTo", "2025-12-20",
                        "classes", List.of("3A", "3B", "4A")
                ))
                .schedule("MONTHLY")
                .recipients(List.of("direction@ecole.fr", "adjoint@ecole.fr"))
                .format("PDF")
                .lastGeneratedAt(LocalDateTime.now().minusDays(5))
                .lastGeneratedBy("admin")
                .active(true)
                .build());

        reports.add(ReportDto.builder()
                .id(2L)
                .name("Suivi des absences")
                .type(IEnumReportType.Types.ATTENDANCE)
                .description("Rapport des absences par élève et par classe sur la période")
                .parameters(Map.of(
                        "dateFrom", "2025-09-01",
                        "dateTo", "2025-12-20",
                        "classes", List.of("Toutes")
                ))
                .schedule("WEEKLY")
                .recipients(List.of("vie-scolaire@ecole.fr"))
                .format("CSV")
                .lastGeneratedAt(LocalDateTime.now().minusDays(2))
                .lastGeneratedBy("admin")
                .active(true)
                .build());

        reports.add(ReportDto.builder()
                .id(3L)
                .name("Budget prévisionnel 2026")
                .type(IEnumReportType.Types.FINANCE)
                .description("Prévisions budgétaires détaillées par poste")
                .parameters(Map.of(
                        "year", "2026",
                        "scenario", "optimiste"
                ))
                .schedule("NONE")
                .recipients(List.of("direction@ecole.fr", "comptable@ecole.fr"))
                .format("EXCEL")
                .lastGeneratedAt(null)
                .lastGeneratedBy(null)
                .active(true)
                .build());

        idGenerator.set(4L);
    }

    public List<ReportDto> findAll() {
        return new ArrayList<>(reports);
    }

    public Optional<ReportDto> findById(Long id) {
        return reports.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public ReportDto save(ReportDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            reports.add(dto);
        } else {
            Optional<ReportDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = reports.indexOf(existing.get());
                reports.set(index, dto);
            } else {
                throw new RuntimeException("Rapport non trouvé avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        reports.removeIf(r -> r.getId().equals(id));
    }

    /**
     * Simule la génération du rapport : met à jour la date de dernière génération.
     */
    public void generateReport(Long id) {
        findById(id).ifPresent(report -> {
            report.setLastGeneratedAt(LocalDateTime.now());
            report.setLastGeneratedBy("current_user"); // à remplacer par l'utilisateur courant
            // Ici, on pourrait déclencher une tâche asynchrone de génération du fichier
        });
    }

    /**
     * Liste des rapports actifs pouvant être programmés.
     */
    public List<ReportDto> findActiveScheduledReports() {
        return reports.stream()
                .filter(r -> r.isActive() && !"NONE".equals(r.getSchedule()))
                .toList();
    }
}