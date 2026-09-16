package eu.isygoit.service.edyra;

import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Profile("test")
@Service
public class ResourceMockService implements ResourceServiceApi {

    /** Devise par défaut des mocks — à terme fournie par le tenant courant. */
    private static final String DEFAULT_CURRENCY = "EUR";

    private final List<ResourceDto> resources = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public ResourceMockService() {
        initMockData();
    }

    // ==================================================================
    // Mock data — 25 ressources couvrant toutes les catégories
    // ==================================================================

    private void initMockData() {
        long id = 1L;

        // ═══════════════════════════════════════════════════════════════
        // LOCAUX — 3 salles / bâtiments
        // ═══════════════════════════════════════════════════════════════
        resources.add(room(id++, "SAL-101", "Salle 101",
                "Salle de classe 30 places, tableau blanc, vidéoprojecteur",
                IEnumResourceStatus.Types.AVAILABLE,
                30, 10L /* Bâtiment A */, 1L /* service pédagogique */));

        resources.add(room(id++, "SAL-305", "Salle 305 — Audiovisuel",
                "Salle spécialisée 24 places, équipée son et image",
                IEnumResourceStatus.Types.AVAILABLE,
                24, 10L, 3L /* service audiovisuel */));

        resources.add(room(id++, "LAB-SVT", "Laboratoire SVT",
                "Laboratoire sciences de la vie et de la terre, 16 paillasses",
                IEnumResourceStatus.Types.AVAILABLE,
                16, 12L /* Bâtiment C */, 2L /* service sciences */));

        // ═══════════════════════════════════════════════════════════════
        // EQUIPEMENT_PEDAGOGIQUE — 5 équipements durables
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "TBI-001", "Tableau blanc interactif Promethean",
                "Tableau tactile 86 pouces avec stylet et socle",
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE, "Tableau interactif",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 9, 1), 5, "2500.00", "Promethean France",
                "PROM-2023-001", 1L /* Salle 101 */, 1L, null,
                "Livré avec stylet et socle mural"));

        resources.add(equipment(id++, "MIC-008", "Microscope binoculaire Leica",
                "Grossissement x10 à x100, éclairage LED",
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE, "Microscope",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2022, 9, 1), 8, "450.00", "Leica Microsystems",
                "LEI-2022-008", 3L /* Labo SVT */, 2L, null,
                "Lot de 10 microscopes"));

        resources.add(equipment(id++, "TBI-024", "Tableau blanc classique 240x120",
                "Tableau blanc à marqueur, cadre aluminium",
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE, "Tableau blanc",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2024, 8, 20), 10, "180.00", "Clenit Fournitures",
                "CLN-2024-024", 2L /* Salle 305 */, 1L, null,
                "Installé en salle 305"));

        resources.add(equipment(id++, "MIC-025", "Microscope optique ancien modèle",
                "Modèle 2015, remplacé par les Leica 2022",
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE, "Microscope",
                IEnumResourceStatus.Types.MAINTENANCE,
                LocalDate.of(2015, 9, 1), 8, "320.00", "Leica Microsystems",
                "LEI-2015-025", 3L, 2L, null,
                "Hors service — pièce en attente"));

        resources.add(equipment(id++, "VIS-026", "Vidéoprojecteur portable BenQ",
                "Projecteur LED 3000 lumens, HDMI + VGA",
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE, "Projecteur portable",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2024, 5, 1), 4, "650.00", "BenQ France",
                "BEN-2024-026", null, 3L, null,
                "Disponible en prêt pour interventions ponctuelles"));

        // ═══════════════════════════════════════════════════════════════
        // MATERIEL_PEDAGOGIQUE — 3 lots
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "GLO-011", "Globe terrestre lumineux",
                "Globe 30 cm, éclairage LED intégré, support bois",
                IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE, "Globe terrestre",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 4, 10), 15, "75.00", "Nathan Matériel Éducatif",
                null, null, 2L, null,
                "Lot de 4 globes pour la salle de géographie"));

        resources.add(equipment(id++, "KIT-012", "Kit de géométrie collective",
                "Compas, équerre, rapporteur géant pour tableau",
                IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE, "Kit géométrie",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 4, 10), 15, "120.00", "Nathan Matériel Éducatif",
                null, null, 2L, null,
                "2 kits disponibles, un par salle de maths"));

        resources.add(equipment(id++, "CAR-027", "Cartes murales de France",
                "Série de 6 cartes plastifiées 120x90",
                IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE, "Carte murale",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2022, 9, 1), 20, "220.00", "Nathan Matériel Éducatif",
                null, null, 2L, null,
                "Série complète, historique et géographie"));

        // ═══════════════════════════════════════════════════════════════
        // INFORMATIQUE — 5 équipements
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "ORD-002", "Ordinateur portable Dell Latitude 7430",
                "Core i7, 16 Go RAM, 512 Go SSD, écran 14 pouces",
                IEnumResourceCategory.Types.INFORMATIQUE, "Ordinateur portable",
                IEnumResourceStatus.Types.ASSIGNED,
                LocalDate.of(2024, 1, 15), 3, "1350.00", "Dell France",
                "DL-2024-002", null, 4L, 42L /* M. Dupont */,
                "Sous garantie jusqu'en 2027"));

        resources.add(equipment(id++, "PCF-009", "Poste fixe Lenovo ThinkCentre",
                "Core i5, 8 Go RAM, 256 Go SSD, écran 24 pouces",
                IEnumResourceCategory.Types.INFORMATIQUE, "Poste fixe",
                IEnumResourceStatus.Types.ASSIGNED,
                LocalDate.of(2024, 2, 1), 4, "850.00", "Lenovo France",
                "LEN-2024-009", 5L /* Salle info */, 4L, null,
                "Windows 11, suite Office installée"));

        resources.add(equipment(id++, "IMP-007", "Imprimante multifonction Xerox",
                "Impression, scan, copie, recto verso, réseau",
                IEnumResourceCategory.Types.INFORMATIQUE, "Imprimante",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 11, 1), 5, "800.00", "Xerox France",
                "XER-2023-007", 6L /* Bureau direction */, 4L, null,
                "Consommables : toner noir et couleurs"));

        resources.add(equipment(id++, "SER-016", "Serveur NAS Synology RS1221+",
                "12 baies, 32 To utiles, sauvegarde quotidienne",
                IEnumResourceCategory.Types.INFORMATIQUE, "Serveur",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 6, 1), 6, "3200.00", "Synology France",
                "SYN-2023-016", 7L /* Local technique */, 4L, null,
                "Réseau redondé, onduleur dédié"));

        resources.add(equipment(id++, "SWI-028", "Switch réseau HP Aruba 24 ports",
                "Switch manageable gigabit, PoE+ 370W",
                IEnumResourceCategory.Types.INFORMATIQUE, "Switch réseau",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 6, 1), 8, "680.00", "HP Enterprise",
                "HPE-2023-028", 7L, 4L, null,
                "Alimente les bornes WiFi du bâtiment A"));

        // ═══════════════════════════════════════════════════════════════
        // AUDIOVISUEL — 3 équipements
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "PROJ-003", "Vidéoprojecteur Epson EB-2250U",
                "Projecteur HD, 5000 lumens, compatible HDMI",
                IEnumResourceCategory.Types.AUDIOVISUEL, "Projecteur",
                IEnumResourceStatus.Types.MAINTENANCE,
                LocalDate.of(2022, 6, 20), 4, "1200.00", "Epson France",
                "EPS-2022-003", 2L /* Salle 305 */, 3L, null,
                "Lentille défectueuse — réparation en cours"));

        resources.add(equipment(id++, "TV-013", "Téléviseur Samsung 55\" QLED",
                "4K, 3 entrées HDMI, mode affichage dynamique",
                IEnumResourceCategory.Types.AUDIOVISUEL, "Téléviseur",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2024, 3, 15), 7, "890.00", "Samsung Pro",
                "SAM-2024-013", 8L /* Hall d'accueil */, 3L, null,
                "Utilisé pour l'affichage du tableau numérique"));

        resources.add(equipment(id++, "CAM-014", "Caméra de surveillance Axis P3245",
                "Caméra IP 1080p, vision nocturne, PoE",
                IEnumResourceCategory.Types.AUDIOVISUEL, "Caméra surveillance",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2022, 10, 1), 6, "540.00", "Axis Communications",
                "AXI-2022-014", 9L /* Entrée principale */, 4L, null,
                "Flux intégré au système de sécurité"));

        // ═══════════════════════════════════════════════════════════════
        // MOBILIER — 3 équipements
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "CHA-005", "Chaise ergonomique Steelcase",
                "Chaise à roulettes, hauteur réglable, dossier inclinable",
                IEnumResourceCategory.Types.MOBILIER, "Chaise",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2024, 3, 10), 8, "150.00", "Steelcase France",
                "STC-2024-005", 6L, 5L /* service logistique */, null,
                "Garantie 5 ans"));

        resources.add(equipment(id++, "TAB-006", "Table pliante en bois",
                "Table rectangulaire 120x70 cm, extensible",
                IEnumResourceCategory.Types.MOBILIER, "Table",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 5, 15), 10, "120.00", "Ikea Pro",
                "IKE-2023-006", 10L /* Entrepôt B */, 5L, null,
                "Lot de 20 tables disponibles"));

        resources.add(equipment(id++, "ARM-015", "Armoire métallique 2 portes",
                "Armoire à rideaux, 180x90x45 cm, serrure clé",
                IEnumResourceCategory.Types.MOBILIER, "Armoire",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2022, 9, 1), 15, "310.00", "Manutan Collectivités",
                "MAN-2022-015", 10L, 5L, null,
                "Stockée, prête à être déployée"));

        // ═══════════════════════════════════════════════════════════════
        // VEHICULE — 2 véhicules
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "BUS-004", "Bus scolaire Renault Master",
                "Bus 18 places, climatisé, moteur diesel",
                IEnumResourceCategory.Types.VEHICULE, "Bus scolaire",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2020, 8, 15), 10, "35000.00", "Renault Véhicules",
                "VF1-2020-004", 11L /* Garage A */, 6L /* service transport */, null,
                "Plaque AB-123-CD"));

        resources.add(equipment(id++, "MIN-021", "Minibus scolaire Mercedes Sprinter",
                "Minibus 9 places, boîte automatique",
                IEnumResourceCategory.Types.VEHICULE, "Minibus",
                IEnumResourceStatus.Types.MAINTENANCE,
                LocalDate.of(2021, 9, 1), 8, "28000.00", "Mercedes-Benz Pro",
                "MB-2021-021", 11L, 6L, null,
                "Révision des 40 000 km en cours"));

        // ═══════════════════════════════════════════════════════════════
        // RESTAURATION — 2 équipements
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "FRI-019", "Four professionnel Rational",
                "Four mixte 10 niveaux, vapeur + convection",
                IEnumResourceCategory.Types.RESTAURATION, "Four professionnel",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2022, 7, 1), 12, "9800.00", "Rational France",
                "RAT-2022-019", 12L /* Cuisine centrale */, 7L /* service restauration */, null,
                "Contrat de maintenance annuel souscrit"));

        resources.add(equipment(id++, "CHA-020", "Chariot de service inox",
                "Chariot 3 niveaux avec roues freinées",
                IEnumResourceCategory.Types.RESTAURATION, "Chariot",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2023, 1, 10), 10, "280.00", "Matfer Bourgeat",
                "MAT-2023-020", 12L, 7L, null,
                "Lot de 4 chariots disponibles"));

        // ═══════════════════════════════════════════════════════════════
        // FOURNITURES — 3 consommables (avec quantité)
        // ═══════════════════════════════════════════════════════════════
        resources.add(consumable(id++, "FOU-017", "Ramette papier A4 80g",
                "Ramette 500 feuilles, papier blanc standard",
                IEnumResourceStatus.Types.AVAILABLE,
                500, "ramette", 5L, null,
                "Seuil de réapprovisionnement : 100 ramettes"));

        resources.add(consumable(id++, "TON-018", "Toner HP 26X noir",
                "Cartouche toner haute capacité pour LaserJet Pro",
                IEnumResourceStatus.Types.AVAILABLE,
                30, "cartouche", 4L, null,
                "Compatible avec les imprimantes du parc"));

        resources.add(consumable(id++, "ENT-029", "Produit d'entretien multi-surfaces",
                "Bidon 5L concentré, norme EN 1276",
                IEnumResourceStatus.Types.AVAILABLE,
                60, "bidon", 8L /* service entretien */, null,
                "Utilisé par les agents d'entretien"));

        // ═══════════════════════════════════════════════════════════════
        // AUTRE — 1 licence logicielle
        // ═══════════════════════════════════════════════════════════════
        resources.add(equipment(id++, "LIC-023", "Licence Microsoft 365 Éducation",
                "Abonnement annuel A3 pour 500 utilisateurs",
                IEnumResourceCategory.Types.AUTRE, "Licence logicielle",
                IEnumResourceStatus.Types.AVAILABLE,
                LocalDate.of(2024, 9, 1), 1, "12500.00", "Microsoft Éducation",
                "MS-EDU-2024-023", null, 4L, null,
                "Renouvellement automatique le 1er septembre"));

        idGenerator.set(id);
        log.info("ResourceServiceApi initialised with {} resources", resources.size());
    }

    // ─── Helpers de construction ────────────────────────────────────

    /** Salle / local. */
    private ResourceDto room(long id, String code, String name, String description,
                             IEnumResourceStatus.Types status,
                             Integer capacity, Long roomId, Long serviceId) {
        return ResourceDto.builder()
                .id(id)
                .code(code)
                .name(name)
                .description(description)
                .category(IEnumResourceCategory.Types.LOCAUX)
                .subCategory("Salle")
                .status(status)
                .quantity(capacity)          // capacité de la salle
                .unit("places")
                .serviceId(serviceId)
                .classId(null)
                .roomId(roomId)
                .responsibleId(serviceId)
                .purchaseCost(BigDecimal.ZERO)
                .currency(DEFAULT_CURRENCY)
                .build();
    }

    /** Équipement durable (immobilisation). */
    private ResourceDto equipment(long id, String code, String name, String description,
                                  IEnumResourceCategory.Types category, String subCategory,
                                  IEnumResourceStatus.Types status,
                                  LocalDate acquisitionDate, Integer lifetimeYears,
                                  String purchaseCost, String supplierName, // string → supplierId résolu plus bas
                                  String serialNumber, Long roomId, Long serviceId, Long assignedToId,
                                  String notes) {
        return ResourceDto.builder()
                .id(id)
                .code(code)
                .name(name)
                .description(description)
                .category(category)
                .subCategory(subCategory)
                .status(status)
                .quantity(1)                 // 1 équipement par ligne
                .unit("unité")
                .serviceId(serviceId)
                .classId(null)
                .roomId(roomId)
                .assignedToId(assignedToId)
                .responsibleId(serviceId)
                .acquisitionDate(acquisitionDate)
                .lifetimeYears(lifetimeYears)
                .purchaseCost(new BigDecimal(purchaseCost))
                .currency(DEFAULT_CURRENCY)
                .supplierId(mockSupplierId(supplierName))
                .serialNumber(serialNumber)
                .notes(notes)
                .build();
    }

    /** Consommable (fourniture, toner…). */
    private ResourceDto consumable(long id, String code, String name, String description,
                                   IEnumResourceStatus.Types status,
                                   Integer quantity, String unit,
                                   Long serviceId, Long assignedToId,
                                   String notes) {
        return ResourceDto.builder()
                .id(id)
                .code(code)
                .name(name)
                .description(description)
                .category(IEnumResourceCategory.Types.FOURNITURES)
                .subCategory("Consommable")
                .status(status)
                .quantity(quantity)
                .unit(unit)
                .serviceId(serviceId)
                .classId(null)
                .assignedToId(assignedToId)
                .responsibleId(serviceId)
                .purchaseCost(BigDecimal.ZERO)
                .currency(DEFAULT_CURRENCY)
                .notes(notes)
                .build();
    }

    /**
     * Mapping transitoire nom fournisseur → id.
     * En production, le référentiel fournisseurs fournira directement l'id.
     */
    private Long mockSupplierId(String supplierName) {
        if (supplierName == null) return null;
        return switch (supplierName) {
            case "Promethean France"           -> 1001L;
            case "Leica Microsystems"          -> 1002L;
            case "Clenit Fournitures"          -> 1003L;
            case "BenQ France"                 -> 1004L;
            case "Nathan Matériel Éducatif"    -> 1005L;
            case "Dell France"                 -> 1006L;
            case "Lenovo France"               -> 1007L;
            case "Xerox France"                -> 1008L;
            case "Synology France"             -> 1009L;
            case "HP Enterprise"               -> 1010L;
            case "Epson France"                -> 1011L;
            case "Samsung Pro"                 -> 1012L;
            case "Axis Communications"         -> 1013L;
            case "Steelcase France"            -> 1014L;
            case "Ikea Pro"                    -> 1015L;
            case "Manutan Collectivités"       -> 1016L;
            case "Renault Véhicules"           -> 1017L;
            case "Mercedes-Benz Pro"           -> 1018L;
            case "Rational France"             -> 1019L;
            case "Matfer Bourgeat"             -> 1020L;
            case "Microsoft Éducation"         -> 1021L;
            default                            -> 1099L;
        };
    }

    // ==================================================================
    // IMappedCrudFetchApi
    // ==================================================================

    @Override
    public ResponseEntity<List<ResourceMinDto>> findAllList() {
        return ResponseEntity.ok(resources.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<ResourceDto>> findAllListFull() {
        return ResponseEntity.ok(resources.stream()
                .map(this::copy)
                .collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ResourceMinDto>> findAll(Integer page, Integer size) {
        List<ResourceMinDto> list = resources.stream()
                .map(this::toMinDto)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ResourceDto>> findAllFull(Integer page, Integer size) {
        List<ResourceDto> list = resources.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(list, page, size);
    }

    @Override
    public ResponseEntity<ResourceDto> findById(Long id) {
        return resources.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .map(r -> ResponseEntity.ok(copy(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return ResponseEntity.ok((long) resources.size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<ResourceDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        // Mock: ignore criteria — return everything
        List<ResourceDto> filtered = resources.stream()
                .map(this::copy)
                .collect(Collectors.toList());
        return buildPaginatedResponse(filtered, page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        Map<String, String> criteria = new LinkedHashMap<>();
        criteria.put("category", "Enum — " + Arrays.toString(IEnumResourceCategory.Types.values()));
        criteria.put("subCategory", "String (exact match)");
        criteria.put("status", "Enum — " + Arrays.toString(IEnumResourceStatus.Types.values()));
        criteria.put("code", "String (exact or prefix, e.g. 'ORD-*')");
        criteria.put("name", "String (contains, case-insensitive)");
        criteria.put("serviceId", "Long (exact match)");
        criteria.put("classId", "Long (exact match)");
        criteria.put("roomId", "Long (exact match)");
        criteria.put("supplierId", "Long (exact match)");
        criteria.put("acquisitionDate", "Date (>= comparison)");
        criteria.put("quantity", "Integer (<= comparison, for stock alerts)");
        return ResponseEntity.ok(criteria);
    }

    // ==================================================================
    // IMappedCrudPersistApi
    // ==================================================================

    @Override
    public ResponseEntity<ResourceDto> create(ResourceDto object) {
        if (object.getId() != null && existsById(object.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        if (!isInternallyConsistent(object)) {
            return ResponseEntity.badRequest().build();
        }
        object.setId(idGenerator.getAndIncrement());
        if (object.getStatus() == null) {
            object.setStatus(IEnumResourceStatus.Types.AVAILABLE);
        }
        if (object.getCurrency() == null) {
            object.setCurrency(DEFAULT_CURRENCY);
        }
        resources.add(object);
        log.info("Resource created: code={} category={} status={}",
                object.getCode(), object.getCategory(), object.getStatus());
        return ResponseEntity.status(HttpStatus.CREATED).body(copy(object));
    }

    @Override
    public ResponseEntity<List<ResourceDto>> createBatch(List<ResourceDto> objects) {
        if (objects == null || objects.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        List<ResourceDto> created = new ArrayList<>();
        for (ResourceDto dto : objects) {
            if (dto.getId() != null && existsById(dto.getId())) continue;
            if (!isInternallyConsistent(dto)) continue;
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) {
                dto.setStatus(IEnumResourceStatus.Types.AVAILABLE);
            }
            if (dto.getCurrency() == null) {
                dto.setCurrency(DEFAULT_CURRENCY);
            }
            resources.add(dto);
            created.add(copy(dto));
        }
        if (created.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        log.info("Resource batch created: {} record(s)", created.size());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<ResourceDto> update(Long id, ResourceDto object) {
        int index = indexOf(id);
        if (index == -1) {
            return ResponseEntity.notFound().build();
        }
        // Identity is immutable
        ResourceDto existing = resources.get(index);
        object.setId(id);
        object.setCode(existing.getCode());
        object.setCategory(existing.getCategory());
        if (!isInternallyConsistent(object)) {
            return ResponseEntity.badRequest().build();
        }
        resources.set(index, object);
        log.info("Resource updated: id={} code={}", id, object.getCode());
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
        resources.removeIf(r -> r.getId().equals(id));
        log.info("Resource deleted: id={}", id);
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
                resources.removeIf(r -> r.getId().equals(id));
                anyRemoved = true;
            }
        }
        log.info("Resource batch deleted: requested={} removed={}", ids.size(), anyRemoved);
        return anyRemoved ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ==================================================================
    // Extra convenience methods (not part of the API contract)
    // ==================================================================

    public List<ResourceMinDto> findByCategory(IEnumResourceCategory.Types category) {
        return resources.stream()
                .filter(r -> r.getCategory() == category)
                .map(this::toMinDto)
                .collect(Collectors.toList());
    }

    public List<ResourceMinDto> findByStatus(IEnumResourceStatus.Types status) {
        return resources.stream()
                .filter(r -> r.getStatus() == status)
                .map(this::toMinDto)
                .collect(Collectors.toList());
    }

    public List<ResourceMinDto> search(String query) {
        String lower = query == null ? "" : query.toLowerCase();
        return resources.stream()
                .filter(r -> containsIgnoreCase(r.getName(), lower)
                        || containsIgnoreCase(r.getCode(), lower)
                        || containsIgnoreCase(r.getDescription(), lower)
                        || containsIgnoreCase(r.getSerialNumber(), lower))
                .map(this::toMinDto)
                .collect(Collectors.toList());
    }

    // ==================================================================
    // Helper methods
    // ==================================================================

    private boolean existsById(Long id) {
        return resources.stream().anyMatch(r -> r.getId().equals(id));
    }

    private int indexOf(Long id) {
        for (int i = 0; i < resources.size(); i++) {
            if (resources.get(i).getId().equals(id)) return i;
        }
        return -1;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    /**
     * Invariants croisés — validés avant persistance.
     * <ul>
     *     <li>{@code code} et {@code name} non vides</li>
     *     <li>{@code category} et {@code status} non nuls</li>
     *     <li>{@code quantity} ≥ 0 si renseigné</li>
     *     <li>{@code purchaseCost} ≥ 0 si renseigné</li>
     *     <li>{@code lifetimeYears} > 0 si renseigné</li>
     *     <li>{@code acquisitionDate} non future (sauf saisie prévisionnelle)</li>
     * </ul>
     */
    private boolean isInternallyConsistent(ResourceDto dto) {
        if (dto == null) return false;
        if (dto.getCode() == null || dto.getCode().isBlank()) return false;
        if (dto.getName() == null || dto.getName().isBlank()) return false;
        if (dto.getCategory() == null || dto.getStatus() == null) return false;
        if (dto.getQuantity() != null && dto.getQuantity() < 0) return false;
        if (dto.getPurchaseCost() != null && dto.getPurchaseCost().signum() < 0) return false;
        if (dto.getLifetimeYears() != null && dto.getLifetimeYears() <= 0) return false;
        return true;
    }

    /** Minimal projection for list endpoints. */
    private ResourceMinDto toMinDto(ResourceDto full) {
        return ResourceMinDto.builder()
                .id(full.getId())
                .code(full.getCode())
                .name(full.getName())
                .category(full.getCategory())
                .subCategory(full.getSubCategory())
                .status(full.getStatus())
                .quantity(full.getQuantity())
                .unit(full.getUnit())
                .serviceId(full.getServiceId())
                .classId(full.getClassId())
                .build();
    }

    /** Deep copy — callers cannot mutate internal state. */
    private ResourceDto copy(ResourceDto src) {
        if (src == null) return null;
        return ResourceDto.builder()
                .id(src.getId())
                .code(src.getCode())
                .name(src.getName())
                .category(src.getCategory())
                .subCategory(src.getSubCategory())
                .status(src.getStatus())
                .quantity(src.getQuantity())
                .unit(src.getUnit())
                .serviceId(src.getServiceId())
                .classId(src.getClassId())
                .description(src.getDescription())
                .acquisitionDate(src.getAcquisitionDate())
                .lifetimeYears(src.getLifetimeYears())
                .purchaseCost(src.getPurchaseCost())
                .currency(src.getCurrency())
                .supplierId(src.getSupplierId())
                .serialNumber(src.getSerialNumber())
                .roomId(src.getRoomId())
                .responsibleId(src.getResponsibleId())
                .assignedToId(src.getAssignedToId())
                .notes(src.getNotes())
                .build();
    }

    private <T> ResponseEntity<PaginatedResponseDto<T>> buildPaginatedResponse(
            List<T> fullList, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;
        int total = fullList.size();
        int fromIndex = Math.min(pageNum * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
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
}