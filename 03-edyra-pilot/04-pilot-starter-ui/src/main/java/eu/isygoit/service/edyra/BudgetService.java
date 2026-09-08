package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.enums.IEnumLineType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BudgetService {

    private final List<BudgetDto> budgets = new ArrayList<>();
    private final List<BudgetLineItemDto> lineItems = new ArrayList<>();
    private final AtomicLong budgetIdGen = new AtomicLong(1L);
    private final AtomicLong lineIdGen = new AtomicLong(1L);

    // Mock data for class student counts
    private final Map<String, Integer> classStudentCounts;

    public BudgetService() {
        // Initialize mock student counts using HashMap to avoid Map.of() limit
        classStudentCounts = new HashMap<>();
        classStudentCounts.put("6A", 28);
        classStudentCounts.put("6B", 25);
        classStudentCounts.put("4C", 28);
        classStudentCounts.put("3A", 29);
        classStudentCounts.put("Seconde 1", 33);
        classStudentCounts.put("Terminale A", 30);
        classStudentCounts.put("Première S1", 30);
        classStudentCounts.put("Terminale B", 26);
        classStudentCounts.put("3B", 27);
        classStudentCounts.put("Seconde 2", 32);
        classStudentCounts.put("CM2 A", 26);

        initMockData();
    }

    private void initMockData() {
        // Budget 1: Fonctionnement 2025
        BudgetDto b1 = BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code("BUD-2025-001")
                .name("Budget fonctionnement 2025")
                .description("Budget global de fonctionnement de l'établissement")
                .category(IEnumBudgetCategory.Types.FONCTIONNEMENT)
                .status(IEnumBudgetStatus.Types.ACTIVE)
                .budgetYear("2025")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 12, 31))
                .plannedAmount(0.0)
                .actualAmount(0.0)
                .department("Direction")
                .responsible("Mme. Isabelle Durand")
                .accountCode("FONC-2025")
                .notes("Budget principal")
                .projectId(null)
                .build();
        List<BudgetLineItemDto> lines1 = new ArrayList<>();
        lines1.add(createLineItem(b1.getId(), "SALAIRES", "Salaires enseignants", IEnumLineType.Types.EXPENSE, 600000.0, 320000.0));
        lines1.add(createLineItem(b1.getId(), "SALAIRES", "Salaires administratifs", IEnumLineType.Types.EXPENSE, 200000.0, 110000.0));
        lines1.add(createLineItem(b1.getId(), "MATERIEL", "Matériel pédagogique", IEnumLineType.Types.EXPENSE, 50000.0, 28000.0));
        lines1.add(createLineItem(b1.getId(), "ENERGIE", "Électricité / chauffage", IEnumLineType.Types.EXPENSE, 45000.0, 22000.0));
        lines1.add(createLineItem(b1.getId(), "ENTRETIEN", "Entretien locaux", IEnumLineType.Types.EXPENSE, 60000.0, 32000.0));
        lines1.add(createLineItem(b1.getId(), "TRANSPORT", "Transports scolaires", IEnumLineType.Types.EXPENSE, 45000.0, 18000.0));
        lines1.add(createLineItem(b1.getId(), "RESTAURATION", "Restauration scolaire", IEnumLineType.Types.EXPENSE, 95000.0, 43000.0));
        lines1.add(createLineItem(b1.getId(), "SUBVENTIONS", "Subventions État", IEnumLineType.Types.REVENUE, 200000.0, 150000.0));
        lines1.add(createLineItem(b1.getId(), "DONS", "Dons entreprises", IEnumLineType.Types.REVENUE, 15000.0, 8000.0));
        b1.setLineItems(lines1);
        computeBudgetTotals(b1);
        budgets.add(b1);

        // Budget 2: Enseignement 2025
        BudgetDto b2 = BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code("BUD-2025-002")
                .name("Budget enseignement 2025")
                .description("Budget pour les activités pédagogiques")
                .category(IEnumBudgetCategory.Types.ENSEIGNEMENT)
                .status(IEnumBudgetStatus.Types.ACTIVE)
                .budgetYear("2025")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 12, 31))
                .plannedAmount(0.0)
                .actualAmount(0.0)
                .department("Service pédagogique")
                .responsible("M. Jean-Pierre Lefèvre")
                .accountCode("ENS-2025")
                .notes("Matériel et sorties")
                .projectId(null)
                .build();
        List<BudgetLineItemDto> lines2 = new ArrayList<>();
        lines2.add(createLineItem(b2.getId(), "MATERIEL", "Fournitures scolaires", IEnumLineType.Types.EXPENSE, 30000.0, 18000.0));
        lines2.add(createLineItem(b2.getId(), "LABO", "Matériel de laboratoire", IEnumLineType.Types.EXPENSE, 20000.0, 12000.0));
        lines2.add(createLineItem(b2.getId(), "SORTIES", "Sorties pédagogiques", IEnumLineType.Types.EXPENSE, 15000.0, 7000.0));
        lines2.add(createLineItem(b2.getId(), "FORMATION", "Formation enseignants", IEnumLineType.Types.EXPENSE, 10000.0, 4000.0));
        lines2.add(createLineItem(b2.getId(), "SUBVENTIONS", "Subventions pédagogiques", IEnumLineType.Types.REVENUE, 25000.0, 18000.0));
        b2.setLineItems(lines2);
        computeBudgetTotals(b2);
        budgets.add(b2);

        // Budget 3: Investissement 2025 (PLANNED)
        BudgetDto b3 = BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code("BUD-2025-003")
                .name("Budget investissement 2025")
                .description("Projet d'extension et rénovation")
                .category(IEnumBudgetCategory.Types.INVESTISSEMENT)
                .status(IEnumBudgetStatus.Types.PLANNED)
                .budgetYear("2025")
                .startDate(LocalDate.of(2025, 6, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .plannedAmount(300000.0)
                .actualAmount(0.0)
                .department("Direction")
                .responsible("Mme. Isabelle Durand")
                .accountCode("INV-2025")
                .notes("Construction nouvelle aile")
                .projectId(1L)
                .build();
        b3.setLineItems(new ArrayList<>());
        computeBudgetTotals(b3);
        budgets.add(b3);

        // Budget 4: Fonctionnement 2024 (ARCHIVED)
        BudgetDto b4 = BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code("BUD-2024-001")
                .name("Budget fonctionnement 2024")
                .description("Budget 2024 archivé")
                .category(IEnumBudgetCategory.Types.FONCTIONNEMENT)
                .status(IEnumBudgetStatus.Types.ARCHIVED)
                .budgetYear("2024")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 12, 31))
                .plannedAmount(820000.0)
                .actualAmount(795000.0)
                .department("Direction")
                .responsible("Mme. Isabelle Durand")
                .accountCode("FONC-2024")
                .notes("Budget 2024 archivé")
                .projectId(null)
                .build();
        List<BudgetLineItemDto> lines4 = new ArrayList<>();
        lines4.add(createLineItem(b4.getId(), "SALAIRES", "Salaires", IEnumLineType.Types.EXPENSE, 580000.0, 560000.0));
        lines4.add(createLineItem(b4.getId(), "MATERIEL", "Matériel", IEnumLineType.Types.EXPENSE, 48000.0, 46000.0));
        b4.setLineItems(lines4);
        computeBudgetTotals(b4);
        budgets.add(b4);

        // Budget 5: Transport 2025 (PLANNED)
        BudgetDto b5 = BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code("BUD-2025-004")
                .name("Budget transport 2025")
                .description("Budget pour les transports scolaires")
                .category(IEnumBudgetCategory.Types.TRANSPORT)
                .status(IEnumBudgetStatus.Types.PLANNED)
                .budgetYear("2025")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 12, 31))
                .plannedAmount(45000.0)
                .actualAmount(0.0)
                .department("Service transport")
                .responsible("M. Michel Delacroix")
                .accountCode("TRANS-2025")
                .notes("Lignes de bus")
                .projectId(null)
                .build();
        b5.setLineItems(new ArrayList<>());
        computeBudgetTotals(b5);
        budgets.add(b5);
    }

    private BudgetLineItemDto createLineItem(Long budgetId, String category, String name,
                                             IEnumLineType.Types type, Double planned, Double actual) {
        BudgetLineItemDto item = BudgetLineItemDto.builder()
                .id(lineIdGen.getAndIncrement())
                .budgetId(budgetId)
                .code("LI-" + String.format("%04d", lineIdGen.get()))
                .name(name)
                .category(category)
                .type(type)
                .plannedAmount(planned)
                .actualAmount(actual)
                .dueDate(LocalDate.now().plusMonths(3))
                .assignedTo(null)
                .notes("")
                .build();
        lineItems.add(item);
        return item;
    }

    private void computeBudgetTotals(BudgetDto budget) {
        List<BudgetLineItemDto> items = budget.getLineItems();
        if (items == null) {
            budget.setPlannedAmount(0.0);
            budget.setActualAmount(0.0);
            budget.setVariance(0.0);
            budget.setExecutionRate(0.0);
            return;
        }
        double planned = items.stream().mapToDouble(BudgetLineItemDto::getPlannedAmount).sum();
        double actual = items.stream().mapToDouble(BudgetLineItemDto::getActualAmount).sum();
        budget.setPlannedAmount(planned);
        budget.setActualAmount(actual);
        budget.setVariance(planned - actual);
        budget.setExecutionRate(planned != 0 ? (actual / planned) * 100 : 0.0);
    }

    // ─── CRUD ────────────────────────────────────────────────────────────

    public List<BudgetDto> findAll() {
        return budgets.stream().map(this::enrichBudgetWithLines).collect(Collectors.toList());
    }

    public Optional<BudgetDto> findById(Long id) {
        return budgets.stream()
                .filter(b -> b.getId().equals(id))
                .map(this::enrichBudgetWithLines)
                .findFirst();
    }

    public BudgetDto save(BudgetDto dto) {
        if (dto.getId() == null) {
            dto.setId(budgetIdGen.getAndIncrement());
            if (dto.getStatus() == null) dto.setStatus(IEnumBudgetStatus.Types.DRAFT);
            if (dto.getCode() == null || dto.getCode().isBlank()) {
                dto.setCode(generateCode(dto.getBudgetYear()));
            }
            if (dto.getLineItems() != null) {
                for (BudgetLineItemDto item : dto.getLineItems()) {
                    if (item.getId() == null) {
                        item.setId(lineIdGen.getAndIncrement());
                        item.setBudgetId(dto.getId());
                        lineItems.add(item);
                    }
                }
            }
            budgets.add(dto);
        } else {
            Optional<BudgetDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = budgets.indexOf(existing.get());
                lineItems.removeIf(li -> li.getBudgetId().equals(dto.getId()));
                if (dto.getLineItems() != null) {
                    for (BudgetLineItemDto item : dto.getLineItems()) {
                        if (item.getId() == null) {
                            item.setId(lineIdGen.getAndIncrement());
                        }
                        item.setBudgetId(dto.getId());
                        lineItems.add(item);
                    }
                }
                budgets.set(index, dto);
            } else {
                throw new RuntimeException("Budget non trouvé avec l'id : " + dto.getId());
            }
        }
        computeBudgetTotals(dto);
        return dto;
    }

    public void deleteById(Long id) {
        budgets.removeIf(b -> b.getId().equals(id));
        lineItems.removeIf(li -> li.getBudgetId().equals(id));
    }

    // ─── Line Items ──────────────────────────────────────────────────────

    public List<BudgetLineItemDto> getLineItemsForBudget(Long budgetId) {
        return lineItems.stream()
                .filter(li -> li.getBudgetId().equals(budgetId))
                .collect(Collectors.toList());
    }

    public BudgetLineItemDto addLineItem(Long budgetId, BudgetLineItemDto item) {
        Optional<BudgetDto> budgetOpt = findById(budgetId);
        if (budgetOpt.isEmpty()) {
            throw new RuntimeException("Budget non trouvé");
        }
        item.setId(lineIdGen.getAndIncrement());
        item.setBudgetId(budgetId);
        lineItems.add(item);
        BudgetDto budget = budgetOpt.get();
        if (budget.getLineItems() == null) budget.setLineItems(new ArrayList<>());
        budget.getLineItems().add(item);
        computeBudgetTotals(budget);
        return item;
    }

    public void deleteLineItem(Long lineItemId) {
        Optional<BudgetLineItemDto> itemOpt = lineItems.stream()
                .filter(li -> li.getId().equals(lineItemId)).findFirst();
        if (itemOpt.isPresent()) {
            BudgetLineItemDto item = itemOpt.get();
            Long budgetId = item.getBudgetId();
            lineItems.removeIf(li -> li.getId().equals(lineItemId));
            findById(budgetId).ifPresent(budget -> {
                budget.getLineItems().removeIf(li -> li.getId().equals(lineItemId));
                computeBudgetTotals(budget);
            });
        }
    }

    // ─── Allocations ─────────────────────────────────────────────────────

    public List<BudgetAllocationDto> getAllocationPerClass(Long budgetId) {
        Optional<BudgetDto> budgetOpt = findById(budgetId);
        if (budgetOpt.isEmpty()) return Collections.emptyList();
        BudgetDto budget = budgetOpt.get();
        double totalExpense = budget.getLineItems().stream()
                .filter(li -> li.getType() == IEnumLineType.Types.EXPENSE)
                .mapToDouble(BudgetLineItemDto::getActualAmount)
                .sum();
        if (totalExpense == 0) return Collections.emptyList();

        int totalStudents = classStudentCounts.values().stream().mapToInt(Integer::intValue).sum();
        if (totalStudents == 0) return Collections.emptyList();

        List<BudgetAllocationDto> allocations = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : classStudentCounts.entrySet()) {
            String className = entry.getKey();
            int studentCount = entry.getValue();
            double ratio = (double) studentCount / totalStudents;
            double allocated = totalExpense * ratio;
            allocations.add(BudgetAllocationDto.builder()
                    .budgetId(budgetId)
                    .allocationType(IEnumAllocationType.Types.CLASS)
                    .targetId(className)
                    .targetName("Classe " + className)
                    .allocatedAmount(allocated)
                    .percentage(ratio * 100)
                    .build());
        }
        return allocations;
    }

    // ─── Variance Analysis ─────────────────────────────────────────────

    public Map<String, Object> analyzeVariance(Long budgetId) {
        Optional<BudgetDto> budgetOpt = findById(budgetId);
        if (budgetOpt.isEmpty()) return Collections.emptyMap();

        BudgetDto budget = budgetOpt.get();
        Map<String, Object> analysis = new LinkedHashMap<>();
        analysis.put("budgetId", budgetId);
        analysis.put("budgetName", budget.getName());
        analysis.put("plannedTotal", budget.getPlannedAmount());
        analysis.put("actualTotal", budget.getActualAmount());
        analysis.put("variance", budget.getPlannedAmount() - budget.getActualAmount());
        analysis.put("executionRate", budget.getExecutionRate());

        Map<String, Double> plannedByCategory = new HashMap<>();
        Map<String, Double> actualByCategory = new HashMap<>();
        for (BudgetLineItemDto item : budget.getLineItems()) {
            String cat = item.getCategory() != null ? item.getCategory() : "AUTRE";
            plannedByCategory.merge(cat, item.getPlannedAmount(), Double::sum);
            actualByCategory.merge(cat, item.getActualAmount(), Double::sum);
        }

        Map<String, Map<String, Double>> categoryVariance = new LinkedHashMap<>();
        for (String cat : plannedByCategory.keySet()) {
            Map<String, Double> vals = new HashMap<>();
            vals.put("planned", plannedByCategory.getOrDefault(cat, 0.0));
            vals.put("actual", actualByCategory.getOrDefault(cat, 0.0));
            vals.put("variance", plannedByCategory.getOrDefault(cat, 0.0) - actualByCategory.getOrDefault(cat, 0.0));
            categoryVariance.put(cat, vals);
        }
        analysis.put("categoryVariance", categoryVariance);
        return analysis;
    }

    // ─── Search / Filters ──────────────────────────────────────────────

    public List<BudgetDto> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        String lower = query.toLowerCase();
        return budgets.stream()
                .filter(b -> b.getName().toLowerCase().contains(lower) ||
                        b.getCode().toLowerCase().contains(lower) ||
                        (b.getDescription() != null && b.getDescription().toLowerCase().contains(lower)) ||
                        (b.getDepartment() != null && b.getDepartment().toLowerCase().contains(lower)))
                .map(this::enrichBudgetWithLines)
                .collect(Collectors.toList());
    }

    public List<BudgetDto> filterByYear(String year) {
        return budgets.stream()
                .filter(b -> year.equals(b.getBudgetYear()))
                .map(this::enrichBudgetWithLines)
                .collect(Collectors.toList());
    }

    // ─── Private helpers ───────────────────────────────────────────────

    private BudgetDto enrichBudgetWithLines(BudgetDto budget) {
        List<BudgetLineItemDto> lines = getLineItemsForBudget(budget.getId());
        budget.setLineItems(lines);
        computeBudgetTotals(budget);
        return budget;
    }

    private String generateCode(String year) {
        long count = budgets.stream()
                .filter(b -> b.getBudgetYear() != null && b.getBudgetYear().equals(year))
                .count() + 1;
        return "BUD-" + year + "-" + String.format("%03d", count);
    }

    // ─── Forecasting ──────────────────────────────────────────────────────

    public Map<String, Object> forecastBudget(Long budgetId, Double growthRate) {
        Optional<BudgetDto> budgetOpt = findById(budgetId);
        if (budgetOpt.isEmpty()) return Collections.emptyMap();

        BudgetDto budget = budgetOpt.get();
        double currentActual = budget.getActualAmount() != null ? budget.getActualAmount() : 0.0;
        double currentPlanned = budget.getPlannedAmount() != null ? budget.getPlannedAmount() : 0.0;

        double forecastPlanned = currentPlanned * (1 + growthRate);
        double forecastActual = currentActual * (1 + growthRate);

        Map<String, Object> forecast = new LinkedHashMap<>();
        forecast.put("budgetId", budgetId);
        forecast.put("budgetName", budget.getName());
        forecast.put("growthRate", growthRate);
        forecast.put("currentPlanned", currentPlanned);
        forecast.put("currentActual", currentActual);
        forecast.put("forecastPlanned", forecastPlanned);
        forecast.put("forecastActual", forecastActual);
        forecast.put("variance", forecastPlanned - forecastActual);
        forecast.put("executionRate", currentPlanned != 0 ? (currentActual / currentPlanned) * 100 : 0.0);
        return forecast;
    }
}