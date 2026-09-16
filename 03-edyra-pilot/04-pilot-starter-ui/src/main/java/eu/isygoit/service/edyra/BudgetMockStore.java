package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.enums.*;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Getter
@Component
@Profile("test")
public class BudgetMockStore {

    // ==================================================================
    // State
    // ==================================================================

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

    // ==================================================================
    // NEW — Linked-file templates used by seedLinkedFiles()
    // ==================================================================

    /** name, mimetype, placeholder content — Budget-level documents. */
    private static final String[][] BUDGET_FILE_TEMPLATES = {
            {"Résolution budgétaire.pdf", "application/pdf",
                    "Résolution du conseil d'administration approuvant le budget de l'exercice."},
            {"Présentation CA.pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "Slide 1 — Contexte\nSlide 2 — Hypothèses\nSlide 3 — Répartition\nSlide 4 — Engagements."},
            {"Annexe budgétaire.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "Poste;Prévu;Réalisé\nSalaires;600000;320000\nMatériel;50000;28000\nEntretien;60000;32000"},
            {"Note de cadrage.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "Objectifs de l'exercice, contraintes réglementaires, arbitrages retenus par la direction."}
    };

    /** name, mimetype, placeholder content — Line-item proof documents. */
    private static final String[][] LINE_FILE_TEMPLATES = {
            {"Facture fournisseur.pdf", "application/pdf",
                    "Facture n°2025-0123 — Montant HT / TVA / TTC, référence du bon de commande."},
            {"Bon de commande.pdf", "application/pdf",
                    "BC n°2025-0456 émis le 12/03/2025, validé par la direction."},
            {"Devis signé.pdf", "application/pdf",
                    "Devis accepté par la direction — 3 signatures, validité 30 jours."},
            {"Photo livraison.jpg", "image/jpeg",
                    "Image JPEG de la livraison (contenu binaire simulé)."}
    };

    /** name, mimetype, placeholder content — Allocation decision documents. */
    private static final String[][] ALLOCATION_FILE_TEMPLATES = {
            {"Décision d'allocation.pdf", "application/pdf",
                    "Décision formelle d'allocation de crédits à la cible désignée."},
            {"Notification cible.pdf", "application/pdf",
                    "Notification adressée au responsable de la cible, accusé de réception joint."},
            {"PV de réunion.pdf", "application/pdf",
                    "Procès-verbal de la réunion d'arbitrage du comité budgétaire."}
    };

    // ==================================================================
    // Bootstrap
    // ==================================================================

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

        // ── 1. Operating 2025 (ACTIVE) ──────────────────────────────────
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
        allocateByLevel(b1);
        allocateByService(b1);
        computeTotals(b1);
        register(b1);

        // ── 2. Project 2025 (ACTIVE) ────────────────────────────────────
        BudgetDto b2 = baseBudget("BUD-2025-002", "Budget enseignement 2025",
                "Budget pour les activités pédagogiques",
                IEnumBudgetCategory.Types.PROJECT, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                2L, 102L, "ENS-2025", 2L, "Matériel et sorties");
        addLine(b2, IEnumBudgetLineCategory.Types.SUPPLIES,        "Fournitures scolaires",     IEnumLineType.Types.EXPENSE, "30000", "18000");
        addLine(b2, IEnumBudgetLineCategory.Types.EQUIPMENT,       "Matériel de laboratoire",   IEnumLineType.Types.EXPENSE, "20000", "12000");
        addLine(b2, IEnumBudgetLineCategory.Types.OTHER,           "Sorties pédagogiques",      IEnumLineType.Types.EXPENSE, "15000",  "7000");
        addLine(b2, IEnumBudgetLineCategory.Types.TRAINING,        "Formation enseignants",     IEnumLineType.Types.EXPENSE, "10000",  "4000");
        addLine(b2, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME,  "Subventions pédagogiques",  IEnumLineType.Types.REVENUE, "25000", "18000");
        allocatePerClass(b2);
        allocateByLevel(b2);
        computeTotals(b2);
        register(b2);

        // ── 3. Investment 2025 (PLANNED) ────────────────────────────────
        BudgetDto b3 = baseBudget("BUD-2025-003", "Budget investissement 2025",
                "Projet d'extension et rénovation",
                IEnumBudgetCategory.Types.INVESTMENT, IEnumBudgetStatus.Types.PLANNED,
                2025, LocalDate.of(2025, 6, 1), LocalDate.of(2026, 12, 31),
                1L, 101L, "INV-2025", 1L, "Construction nouvelle aile");
        addLine(b3, IEnumBudgetLineCategory.Types.EQUIPMENT, "Construction nouvelle aile",   IEnumLineType.Types.EXPENSE, "250000", "45000");
        addLine(b3, IEnumBudgetLineCategory.Types.SERVICES,  "Architecte & maîtrise d'œuvre", IEnumLineType.Types.EXPENSE,  "30000", "12000");
        addLine(b3, IEnumBudgetLineCategory.Types.EQUIPMENT, "Mobilier nouvelle aile",        IEnumLineType.Types.EXPENSE,  "20000", "0");
        allocatePerClass(b3);
        allocateByLevel(b3);
        computeTotals(b3);
        register(b3);

        // ── 4. Operating 2024 (ARCHIVED) ────────────────────────────────
        BudgetDto b4 = baseBudget("BUD-2024-001", "Budget fonctionnement 2024",
                "Budget 2024 archivé",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.ARCHIVED,
                2024, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
                1L, 101L, "FONC-2024", null, "Budget 2024 archivé");
        addLine(b4, IEnumBudgetLineCategory.Types.SALARY,    "Salaires", IEnumLineType.Types.EXPENSE, "580000", "560000");
        addLine(b4, IEnumBudgetLineCategory.Types.EQUIPMENT, "Matériel", IEnumLineType.Types.EXPENSE,  "48000",  "46000");
        allocatePerClass(b4);
        computeTotals(b4);
        register(b4);

        // ── 5. Events 2025 (PLANNED) ────────────────────────────────────
        BudgetDto b5 = baseBudget("BUD-2025-004", "Budget événementiel 2025",
                "Budget pour les événements institutionnels",
                IEnumBudgetCategory.Types.EVENTS, IEnumBudgetStatus.Types.PLANNED,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                3L, 103L, "EVT-2025", null, "Cérémonies, remises de diplômes");
        addLine(b5, IEnumBudgetLineCategory.Types.OTHER,     "Cérémonie de remise des diplômes", IEnumLineType.Types.EXPENSE, "25000", "18000");
        addLine(b5, IEnumBudgetLineCategory.Types.SERVICES,  "Réception partenaires",             IEnumLineType.Types.EXPENSE, "12000",  "9500");
        addLine(b5, IEnumBudgetLineCategory.Types.OTHER,     "Imprévus",                          IEnumLineType.Types.EXPENSE,  "8000",  "3200");
        allocatePerClass(b5);
        computeTotals(b5);
        register(b5);

        // ── 6. Tuition 2025 (ACTIVE, income-only envelope) ──────────────
        BudgetDto b6 = baseBudget("BUD-2025-005", "Budget scolarité 2025",
                "Recettes des frais de scolarité",
                IEnumBudgetCategory.Types.TUITION, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                4L, 104L, "SCO-2025", null, "Recettes principales");
        addLine(b6, IEnumBudgetLineCategory.Types.TUITION_INCOME,  "Frais scolarité T1", IEnumLineType.Types.REVENUE, "220000", "218000");
        addLine(b6, IEnumBudgetLineCategory.Types.TUITION_INCOME,  "Frais scolarité T2", IEnumLineType.Types.REVENUE, "220000", "215000");
        addLine(b6, IEnumBudgetLineCategory.Types.TUITION_INCOME,  "Frais scolarité T3", IEnumLineType.Types.REVENUE, "220000", "160000");
        addLine(b6, IEnumBudgetLineCategory.Types.SERVICES,        "Cantine",            IEnumLineType.Types.REVENUE,  "85000",  "62000");
        computeTotals(b6);
        register(b6);

        // ── 7. Subsidy 2025 (ACTIVE, income-only envelope) ──────────────
        BudgetDto b7 = baseBudget("BUD-2025-006", "Budget subventions 2025",
                "Subventions et financements externes",
                IEnumBudgetCategory.Types.SUBSIDY, IEnumBudgetStatus.Types.ACTIVE,
                2025, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                1L, 101L, "SUB-2025", null, "Subventions régionales et européennes");
        addLine(b7, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME,  "Subvention Région", IEnumLineType.Types.REVENUE,  "80000", "80000");
        addLine(b7, IEnumBudgetLineCategory.Types.SUBSIDY_INCOME,  "Subvention Europe", IEnumLineType.Types.REVENUE, "120000", "60000");
        addLine(b7, IEnumBudgetLineCategory.Types.DONATION_INCOME, "Mécénat",           IEnumLineType.Types.REVENUE,  "30000", "22000");
        computeTotals(b7);
        register(b7);

        // ── 8. Operating 2026 (DRAFT) ───────────────────────────────────
        BudgetDto b8 = baseBudget("BUD-2026-001", "Budget fonctionnement 2026",
                "Budget prévisionnel de fonctionnement",
                IEnumBudgetCategory.Types.OPERATING, IEnumBudgetStatus.Types.DRAFT,
                2026, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                1L, 101L, "FONC-2026", null, "En préparation");
        addLine(b8, IEnumBudgetLineCategory.Types.SALARY,      "Salaires enseignants",    IEnumLineType.Types.EXPENSE, "630000", "0");
        addLine(b8, IEnumBudgetLineCategory.Types.SALARY,      "Salaires administratifs", IEnumLineType.Types.EXPENSE, "210000", "0");
        addLine(b8, IEnumBudgetLineCategory.Types.EQUIPMENT,   "Matériel pédagogique",    IEnumLineType.Types.EXPENSE,  "55000", "0");
        addLine(b8, IEnumBudgetLineCategory.Types.UTILITIES,   "Énergie",                 IEnumLineType.Types.EXPENSE,  "50000", "0");
        computeTotals(b8);
        register(b8);

        // ── 9. NEW — attach 3–4 linked files to every budget / line / allocation ──
        seedLinkedFiles();
    }

    // ==================================================================
    // NEW — Linked files : seeding
    // ==================================================================

    /**
     * Attaches 3–4 linked files to every budget, every line item and every
     * allocation. Files carry a realistic size (~2–6 KB) and a
     * deterministic count so the mock is stable across restarts.
     */
    private void seedLinkedFiles() {

        // ── Budgets ─────────────────────────────────────────────────────
        for (BudgetDto b : budgets) {
            int count = pickFileCount(b.getId());
            for (int i = 0; i < count && i < BUDGET_FILE_TEMPLATES.length; i++) {
                String[] tpl = BUDGET_FILE_TEMPLATES[i];
                attachBudgetFile(b, tpl[0], tpl[1], tpl[2]);
            }
        }

        // ── Line items ──────────────────────────────────────────────────
        for (BudgetLineItemDto l : lineItems) {
            int count = pickFileCount(l.getId());
            for (int i = 0; i < count && i < LINE_FILE_TEMPLATES.length; i++) {
                String[] tpl = LINE_FILE_TEMPLATES[i];
                attachLineFile(l, tpl[0], tpl[1], tpl[2]);
            }
        }

        // ── Allocations ─────────────────────────────────────────────────
        for (BudgetAllocationDto a : allocations) {
            int count = pickFileCount(a.getId());
            for (int i = 0; i < count && i < ALLOCATION_FILE_TEMPLATES.length; i++) {
                String[] tpl = ALLOCATION_FILE_TEMPLATES[i];
                attachAllocationFile(a, tpl[0], tpl[1], tpl[2]);
            }
        }

        log.info("Linked files seeded: {} budget files, {} line files, {} allocation files",
                budgetFileStorage.values().stream().mapToInt(Map::size).sum(),
                lineFileStorage.values().stream().mapToInt(Map::size).sum(),
                allocationFileStorage.values().stream().mapToInt(Map::size).sum());
    }

    /** Deterministic 3 or 4 based on id — 3 by default, 4 for one id in three. */
    private int pickFileCount(Long id) {
        return (id == null || id % 3L != 0L) ? 3 : 4;
    }

    // ==================================================================
    // NEW — Linked files : attachment helpers
    // ==================================================================

    private void attachBudgetFile(BudgetDto parent,
                                  String originalFileName,
                                  String mimetype,
                                  String placeholder) {
        byte[] content = mockContent(placeholder);
        Long fileId = fileIdGen.getAndIncrement();

        budgetFileStorage.computeIfAbsent(parent.getId(), k -> new HashMap<>()).put(fileId, content);
        if (parent.getAdditionalFiles() == null) parent.setAdditionalFiles(new ArrayList<>());

        parent.getAdditionalFiles().add(BudgetLinkedFileDto.builder()
                .id(fileId)
                .code("BUD-FILE-" + fileId)
                .category("BUDGET")
                .originalFileName(originalFileName)
                .fileName(originalFileName)
                .extension(extractExtension(originalFileName))
                .size((long) content.length)
                .version(1L)
                .mimetype(mimetype)
                .path("/mock/budget/" + parent.getId() + "/" + originalFileName)
                .build());
    }

    private void attachLineFile(BudgetLineItemDto parent,
                                String originalFileName,
                                String mimetype,
                                String placeholder) {
        byte[] content = mockContent(placeholder);
        Long fileId = fileIdGen.getAndIncrement();

        lineFileStorage.computeIfAbsent(parent.getId(), k -> new HashMap<>()).put(fileId, content);
        if (parent.getAdditionalFiles() == null) parent.setAdditionalFiles(new ArrayList<>());

        parent.getAdditionalFiles().add(BudgetLineLinkedFileDto.builder()
                .id(fileId)
                .code("LINE-FILE-" + fileId)
                .category("BUDGET_LINE")
                .originalFileName(originalFileName)
                .fileName(originalFileName)
                .extension(extractExtension(originalFileName))
                .size((long) content.length)
                .version(1L)
                .mimetype(mimetype)
                .path("/mock/line/" + parent.getId() + "/" + originalFileName)
                .build());
    }

    private void attachAllocationFile(BudgetAllocationDto parent,
                                      String originalFileName,
                                      String mimetype,
                                      String placeholder) {
        byte[] content = mockContent(placeholder);
        Long fileId = fileIdGen.getAndIncrement();

        allocationFileStorage.computeIfAbsent(parent.getId(), k -> new HashMap<>()).put(fileId, content);
        if (parent.getAdditionalFiles() == null) parent.setAdditionalFiles(new ArrayList<>());

        parent.getAdditionalFiles().add(BudgetAllocationLinkedFileDto.builder()
                .id(fileId)
                .code("ALLOC-FILE-" + fileId)
                .category("BUDGET_ALLOCATION")
                .originalFileName(originalFileName)
                .fileName(originalFileName)
                .extension(extractExtension(originalFileName))
                .size((long) content.length)
                .version(1L)
                .mimetype(mimetype)
                .path("/mock/allocation/" + parent.getId() + "/" + originalFileName)
                .build());
    }

    /**
     * Generates a deterministic pseudo-binary payload of ~2–6 KB so that
     * {@code size} is meaningful and download returns real bytes.
     */
    private byte[] mockContent(String placeholder) {
        String body = placeholder == null ? "placeholder" : placeholder;
        int targetBytes = 2048 + (Math.abs(body.hashCode()) % 4096);
        StringBuilder sb = new StringBuilder(targetBytes + body.length());
        while (sb.length() < targetBytes) {
            sb.append(body).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String extractExtension(String fileName) {
        if (fileName == null) return null;
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 && dot < fileName.length() - 1 ? fileName.substring(dot + 1) : null;
    }

    // ==================================================================
    // Allocation helpers — class / level / service
    // ==================================================================

    /** Distributes the actual expense across classes, pro-rata by student count. */
    private void allocatePerClass(BudgetDto budget) {
        BigDecimal totalExpense = totalActualExpense(budget);
        if (totalExpense.signum() == 0) return;

        int totalStudents = classStudentCounts.values().stream().mapToInt(Integer::intValue).sum();
        if (totalStudents == 0) return;
        BigDecimal totalBD = BigDecimal.valueOf(totalStudents);

        for (Map.Entry<Long, Integer> e : classStudentCounts.entrySet()) {
            BigDecimal ratio = BigDecimal.valueOf(e.getValue())
                    .divide(totalBD, 6, RoundingMode.HALF_UP);
            BigDecimal allocated = totalExpense.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
            BigDecimal pct = ratio.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);

            registerAllocation(budget,
                    IEnumAllocationType.Types.CLASS,
                    e.getKey(),
                    "Classe " + classCatalog.get(e.getKey()),
                    allocated, pct);
        }
    }

    /** Distributes 25 % of the actual expense across levels. */
    private void allocateByLevel(BudgetDto budget) {
        BigDecimal totalExpense = totalActualExpense(budget);
        if (totalExpense.signum() == 0) return;

        BigDecimal levelBucket = totalExpense.multiply(new BigDecimal("0.25"));
        record Level(long id, String name, int weight) {}
        List<Level> levels = List.of(
                new Level(100L, "Collège",  4),
                new Level(101L, "Lycée",    4),
                new Level(102L, "Primaire", 2));
        int totalWeight = levels.stream().mapToInt(Level::weight).sum();

        for (Level lvl : levels) {
            BigDecimal ratio = BigDecimal.valueOf(lvl.weight())
                    .divide(BigDecimal.valueOf(totalWeight), 6, RoundingMode.HALF_UP);
            BigDecimal amount = levelBucket.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
            BigDecimal pct = amount.multiply(BigDecimal.valueOf(100))
                    .divide(totalExpense, 2, RoundingMode.HALF_UP);

            registerAllocation(budget,
                    IEnumAllocationType.Types.CLASS,
                    lvl.id(),
                    lvl.name(),
                    amount, pct);
        }
    }

    /** Distributes 15 % of the actual expense across services. */
    private void allocateByService(BudgetDto budget) {
        BigDecimal totalExpense = totalActualExpense(budget);
        if (totalExpense.signum() == 0) return;

        BigDecimal serviceBucket = totalExpense.multiply(new BigDecimal("0.15"));
        record Svc(long id, String name, int weight) {}
        List<Svc> services = List.of(
                new Svc(200L, "Service informatique", 5),
                new Svc(201L, "Service logistique",   3),
                new Svc(202L, "Service pédagogique",  7));
        int totalWeight = services.stream().mapToInt(Svc::weight).sum();

        for (Svc svc : services) {
            BigDecimal ratio = BigDecimal.valueOf(svc.weight())
                    .divide(BigDecimal.valueOf(totalWeight), 6, RoundingMode.HALF_UP);
            BigDecimal amount = serviceBucket.multiply(ratio).setScale(4, RoundingMode.HALF_UP);
            BigDecimal pct = amount.multiply(BigDecimal.valueOf(100))
                    .divide(totalExpense, 2, RoundingMode.HALF_UP);

            registerAllocation(budget,
                    IEnumAllocationType.Types.STUDENT,
                    svc.id(),
                    svc.name(),
                    amount, pct);
        }
    }

    /** Factorised allocation creation + registration in the store. */
    private void registerAllocation(BudgetDto budget,
                                    IEnumAllocationType.Types type,
                                    Long targetId,
                                    String targetName,
                                    BigDecimal amount,
                                    BigDecimal percentage) {
        BudgetAllocationDto alloc = BudgetAllocationDto.builder()
                .id(allocationIdGen.getAndIncrement())
                .budgetId(budget.getId())
                .allocationType(type)
                .targetId(targetId)
                .targetName(targetName)
                .allocatedAmount(amount)
                .percentage(percentage)
                .allocatedAt(LocalDate.now())
                .additionalFiles(new ArrayList<>())
                .build();

        allocations.add(alloc);
        budget.getAllocations().add(alloc);
        allocationFileStorage.put(alloc.getId(), new HashMap<>());
    }

    private BigDecimal totalActualExpense(BudgetDto budget) {
        return budget.getLineItems().stream()
                .filter(l -> l.getType() == IEnumLineType.Types.EXPENSE)
                .map(BudgetLineItemDto::getActualAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ==================================================================
    // Base helpers — budget / line construction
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

    // ==================================================================
    // Lookup helpers
    // ==================================================================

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