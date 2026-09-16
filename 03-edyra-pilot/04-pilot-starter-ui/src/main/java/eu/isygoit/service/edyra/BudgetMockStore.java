package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.enums.*;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Getter
@Component
@Profile("test")
public class BudgetMockStore {

    final List<BudgetDto> budgets = new ArrayList<>();
    final List<BudgetLineItemDto> lineItems = new ArrayList<>();
    final List<BudgetAllocationDto> allocations = new ArrayList<>();

    final AtomicLong budgetIdGen     = new AtomicLong(1L);
    final AtomicLong lineIdGen       = new AtomicLong(1L);
    final AtomicLong allocationIdGen = new AtomicLong(1L);
    final AtomicLong fileIdGen       = new AtomicLong(1L);

    final Map<Long, Map<Long, byte[]>> budgetFileStorage     = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> lineFileStorage       = new HashMap<>();
    final Map<Long, Map<Long, byte[]>> allocationFileStorage = new HashMap<>();

    final Map<Long, String> classCatalog = new LinkedHashMap<>();
    final Map<Long, Integer> classStudentCounts = new LinkedHashMap<>();

    @PostConstruct
    void init() {
        initClassCatalog();
        initMockData();
        log.info("BudgetMockStore initialised with {} budgets, {} line items, {} allocations",
                budgets.size(), lineItems.size(), allocations.size());
    }

    private void initClassCatalog() {
        classCatalog.put(1L,  "6A");
        classCatalog.put(2L,  "6B");
        classCatalog.put(3L,  "4C");
        classCatalog.put(4L,  "3A");
        classCatalog.put(5L,  "Seconde 1");
        classCatalog.put(6L,  "Terminale A");
        classCatalog.put(7L,  "Première S1");
        classCatalog.put(8L,  "Terminale B");
        classCatalog.put(9L,  "3B");
        classCatalog.put(10L, "Seconde 2");
        classCatalog.put(11L, "CM2 A");

        classStudentCounts.put(1L,  28);
        classStudentCounts.put(2L,  25);
        classStudentCounts.put(3L,  28);
        classStudentCounts.put(4L,  29);
        classStudentCounts.put(5L,  33);
        classStudentCounts.put(6L,  30);
        classStudentCounts.put(7L,  30);
        classStudentCounts.put(8L,  26);
        classStudentCounts.put(9L,  27);
        classStudentCounts.put(10L, 32);
        classStudentCounts.put(11L, 26);
    }

    private void initMockData() {

        // ── 1. Operating 2025 (ACTIVE) ─────────────────────────────────
        BudgetDto b1 = baseBudget("BUD-2025-001", "Budget fonctionnement 2025",
                "Budget global de fonctionnement de l'établissement",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                1L, 101L, "FONC-2025", null, "Budget principal de l'exercice");

        addLine(b1, IEnumBudgetLineCategory.Types.SALARY,          "Salaires enseignants",    IEnumLineType.Types.EXPENSE, "600000", "320000");
        addLine(b1, IEnumBudgetLineCategory.Types.SALARY,          "Salaires administratifs", IEnumLineType.Types.EXPENSE, "200000", "110000");
        addLine(b1, IEnumBudgetLineCategory.Types.EQUIPMENT,       "Matériel pédagogique",    IEnumLineType.Types.EXPENSE,  "50000",  "28000");
        addLine(b1, IEnumBudgetLineCategory.Types.UTILITIES,       "Électricité / chauffage", IEnumLineType.Types.EXPENSE,  "45000",  "22000");
        addLine(b1, IEnumBudgetLineCategory.Types.MAINTENANCE,     "Entretien locaux",        IEnumLineType.Types.EXPENSE,  "60000",  "32000");
        addLine(b1, IEnumBudgetLineCategory.Types.TRANSPORT,       "Transports scolaires",    IEnumLineType.Types.EXPENSE,  "45000",  "18000");
        addLine(b1, IEnumBudgetLineCategory.Types.SERVICES,        "Restauration scolaire",   IEnumLineType.Types.EXPENSE,  "95000",  "43000");
        addLine(b1, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME,  "Subventions État",        IEnumLineType.Types.REVENUE, "200000", "150000");
        addLine(b1, IEnumBudgetLineCategory.Types.DONATION_INCOME, "Dons entreprises",        IEnumLineType.Types.REVENUE,  "15000",   "8000");

        allocatePerClass(b1);
        computeTotals(b1);
        register(b1);

        // ── 2. Project 2025 (ACTIVE) ───────────────────────────────────
        BudgetDto b2 = baseBudget("BUD-2025-002", "Budget enseignement 2025",
                "Budget pour les activités pédagogiques",
                IEnumBudgetCategory.Types.PROJECT, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                2L, 102L, "ENS-2025", 2L, "Matériel et sorties");

        addLine(b2, IEnumBudgetLineCategory.Types.SUPPLIES,       "Fournitures scolaires",     IEnumLineType.Types.EXPENSE, "30000", "18000");
        addLine(b2, IEnumBudgetLineCategory.Types.EQUIPMENT,      "Matériel de laboratoire",   IEnumLineType.Types.EXPENSE, "20000", "12000");
        addLine(b2, IEnumBudgetLineCategory.Types.OTHER,          "Sorties pédagogiques",      IEnumLineType.Types.EXPENSE, "15000",  "7000");
        addLine(b2, IEnumBudgetLineCategory.Types.TRAINING,       "Formation enseignants",     IEnumLineType.Types.EXPENSE, "10000",  "4000");
        addLine(b2, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME, "Subventions pédagogiques",  IEnumLineType.Types.REVENUE, "25000", "18000");

        allocatePerClass(b2);
        computeTotals(b2);
        register(b2);

        // ── 3. Investment 2025 (PLANNED) ───────────────────────────────
        BudgetDto b3 = baseBudget("BUD-2025-003", "Budget investissement 2025",
                "Projet d'extension et rénovation",
                IEnumBudgetCategory.Types.INVESTMENT, IEnumBudgetStatus.Types.PLANNED,
                2025, LocalDate.of(2025, 6, 1), LocalDate.of(2026, 12, 31),
                1L, 101L, "INV-2025", 1L, "Construction nouvelle aile");

        addLine(b3, IEnumBudgetLineCategory.Types.EQUIPMENT, "Construction nouvelle aile",   IEnumLineType.Types.EXPENSE, "250000", "0");
        addLine(b3, IEnumBudgetLineCategory.Types.SERVICES,  "Architecte & maîtrise d'œuvre", IEnumLineType.Types.EXPENSE,  "30000", "0");
        addLine(b3, IEnumBudgetLineCategory.Types.EQUIPMENT, "Mobilier nouvelle aile",        IEnumLineType.Types.EXPENSE,  "20000", "0");

        computeTotals(b3);
        register(b3);

        // ── 4. Operating 2024 (ARCHIVED) ───────────────────────────────
        BudgetDto b4 = baseBudget("BUD-2024-001", "Budget fonctionnement 2024",
                "Budget 2024 archivé",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.ARCHIVED,
                2024, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
                1L, 101L, "FONC-2024", null, "Budget 2024 archivé");

        addLine(b4, IEnumBudgetLineCategory.Types.SALARY,    "Salaires", IEnumLineType.Types.EXPENSE, "580000", "560000");
        addLine(b4, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel", IEnumLineType.Types.EXPENSE,  "48000",  "46000");

        computeTotals(b4);
        register(b4);

        // ── 5. Events 2025 (PLANNED) ───────────────────────────────────
        BudgetDto b5 = baseBudget("BUD-2025-004", "Budget événementiel 2025",
                "Budget pour les événements institutionnels",
                IEnumBudgetCategory.Types.EVENTS, IEnumBudgetStatus.Types.PLANNED,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                3L, 103L, "EVT-2025", null, "Cérémonies, remises de diplômes");

        addLine(b5, IEnumBudgetLineCategory.Types.OTHER,    "Cérémonie de remise des diplômes", IEnumLineType.Types.EXPENSE, "25000", "0");
        addLine(b5, IEnumBudgetLineCategory.Types.SERVICES, "Réception partenaires",             IEnumLineType.Types.EXPENSE, "12000", "0");
        addLine(b5, IEnumBudgetLineCategory.Types.OTHER,    "Imprévus",                          IEnumLineType.Types.EXPENSE,  "8000", "0");

        computeTotals(b5);
        register(b5);
    }

    // ==================================================================
    // Helpers (unchanged)
    // ==================================================================

    private BudgetDto baseBudget(String code, String name, String description,
                                 IEnumBudgetCategory.Types category,
                                 IEnumBudgetStatus.Types status,
                                 Integer budgetYear, LocalDate start, LocalDate end,
                                 Long departmentId, Long responsibleId,
                                 String accountCode, Long projectId, String notes) {
        return BudgetDto.builder()
                .id(budgetIdGen.getAndIncrement())
                .code(code).name(name).description(description)
                .category(category).status(status)
                .budgetYear(budgetYear).currency("EUR")
                .startDate(start).endDate(end)
                .departmentId(departmentId).responsibleId(responsibleId)
                .accountCode(accountCode).projectId(projectId).notes(notes)
                .lineItems(new ArrayList<>())
                .allocations(new ArrayList<>())
                .additionalFiles(new ArrayList<>())
                .build();
    }

    private void addLine(BudgetDto parent,
                         IEnumBudgetLineCategory.Types category,
                         String name, IEnumLineType.Types type,
                         String planned, String actual) {
        BudgetLineItemDto line = BudgetLineItemDto.builder()
                .id(lineIdGen.getAndIncrement())
                .budgetId(parent.getId())
                .name(name).category(category).type(type)
                .plannedAmount(new BigDecimal(planned))
                .actualAmount(new BigDecimal(actual))
                .currency(parent.getCurrency())
                .dueDate(LocalDate.of(parent.getBudgetYear(), 12, 31))
                .position(parent.getLineItems().size() + 1)
                .additionalFiles(new ArrayList<>())
                .build();
        lineItems.add(line);
        parent.getLineItems().add(line);
        lineFileStorage.put(line.getId(), new HashMap<>());
    }

    private void allocatePerClass(BudgetDto budget) {
        BigDecimal totalExpense = budget.getLineItems().stream()
                .filter(l -> l.getType() == IEnumLineType.Types.EXPENSE)
                .map(BudgetLineItemDto::getActualAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalExpense.signum() == 0) return;

        int totalStudents = classStudentCounts.values().stream().mapToInt(Integer::intValue).sum();
        BigDecimal totalBD = BigDecimal.valueOf(totalStudents);

        for (Map.Entry<Long, Integer> e : classStudentCounts.entrySet()) {
            BigDecimal ratio = BigDecimal.valueOf(e.getValue())
                    .divide(totalBD, 6, RoundingMode.HALF_UP);
            BigDecimal allocated = totalExpense.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
            BigDecimal pct = ratio.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);

            BudgetAllocationDto alloc = BudgetAllocationDto.builder()
                    .id(allocationIdGen.getAndIncrement())
                    .budgetId(budget.getId())
                    .allocationType(IEnumAllocationType.Types.CLASS)
                    .targetId(e.getKey())
                    .targetName("Classe " + classCatalog.get(e.getKey()))
                    .allocatedAmount(allocated)
                    .percentage(pct)
                    .allocatedAt(LocalDate.now())
                    .additionalFiles(new ArrayList<>())
                    .build();
            allocations.add(alloc);
            budget.getAllocations().add(alloc);
            allocationFileStorage.put(alloc.getId(), new HashMap<>());
        }
    }

    public void computeTotals(BudgetDto budget) {
        BigDecimal planned = budget.getLineItems().stream()
                .map(BudgetLineItemDto::getPlannedAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actual = budget.getLineItems().stream()
                .map(BudgetLineItemDto::getActualAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        budget.setPlannedAmount(planned);
        budget.setActualAmount(actual);
        budget.setVariance(planned.subtract(actual));
        budget.setExecutionRate(planned.signum() == 0
                ? BigDecimal.ZERO
                : actual.multiply(BigDecimal.valueOf(100)).divide(planned, 2, RoundingMode.HALF_UP));
    }

    private void register(BudgetDto b) {
        budgets.add(b);
        budgetFileStorage.put(b.getId(), new HashMap<>());
    }

    public Optional<BudgetDto> findBudget(Long id) {
        return budgets.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public Optional<BudgetLineItemDto> findLine(Long id) {
        return lineItems.stream().filter(l -> l.getId().equals(id)).findFirst();
    }

    public Optional<BudgetAllocationDto> findAllocation(Long id) {
        return allocations.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public boolean budgetExists(Long id) {
        return budgets.stream().anyMatch(b -> b.getId().equals(id));
    }
}