package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResourceService {

    private final List<ResourceDto> resources = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public ResourceService() {
        initMockData();
    }

    private void initMockData() {
        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("TBI-001")
                .name("Tableau blanc interactif Promethean")
                .description("Tableau tactile avec stylet, 86 pouces")
                .category(IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE)
                .subCategory("Tableau interactif")
                .status(IEnumResourceStatus.Types.AVAILABLE)
                .acquisitionDate(LocalDate.of(2023, 9, 1))
                .lifetimeYears(5)
                .purchaseCost(2500.0)
                .supplier("Promethean France")
                .serialNumber("PROM-2023-001")
                .location("Bâtiment A - Salle 101")
                .responsible("Service pédagogique")
                .assignedTo(null)
                .notes("Livré avec stylet et socle")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("ORD-002")
                .name("Ordinateur portable Dell Latitude 7430")
                .description("Core i7, 16 Go RAM, 512 Go SSD, écran 14 pouces")
                .category(IEnumResourceCategory.Types.INFORMATIQUE)
                .subCategory("Ordinateur portable")
                .status(IEnumResourceStatus.Types.ASSIGNED)
                .acquisitionDate(LocalDate.of(2024, 1, 15))
                .lifetimeYears(3)
                .purchaseCost(1350.0)
                .supplier("Dell France")
                .serialNumber("DL-2024-002")
                .location("Bâtiment B - Bureau 201")
                .responsible("Service informatique")
                .assignedTo("M. Dupont - Enseignant")
                .notes("Sous garantie jusqu'en 2027")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("PROJ-003")
                .name("Vidéoprojecteur Epson EB-2250U")
                .description("Projecteur HD, 5000 lumens, compatible HDMI")
                .category(IEnumResourceCategory.Types.AUDIOVISUEL)
                .subCategory("Projecteur")
                .status(IEnumResourceStatus.Types.MAINTENANCE)
                .acquisitionDate(LocalDate.of(2022, 6, 20))
                .lifetimeYears(4)
                .purchaseCost(1200.0)
                .supplier("Epson France")
                .serialNumber("EPS-2022-003")
                .location("Bâtiment C - Salle 305")
                .responsible("Service audiovisuel")
                .assignedTo(null)
                .notes("Lentille défectueuse - réparation en cours")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("BUS-004")
                .name("Bus scolaire Renault Master")
                .description("Bus 18 places, climatisé, moteur diesel")
                .category(IEnumResourceCategory.Types.VEHICULE)
                .subCategory("Bus scolaire")
                .status(IEnumResourceStatus.Types.AVAILABLE)
                .acquisitionDate(LocalDate.of(2020, 8, 15))
                .lifetimeYears(10)
                .purchaseCost(35000.0)
                .supplier("Renault Véhicules")
                .serialNumber("VF1-2020-004")
                .location("Parking - Garage A")
                .responsible("Service transport")
                .assignedTo(null)
                .notes("Plaque d'immatriculation : AB-123-CD")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("CHA-005")
                .name("Chaise ergonomique Steelcase")
                .description("Chaise à roulettes, hauteur réglable, dossier inclinable")
                .category(IEnumResourceCategory.Types.MOBILIER)
                .subCategory("Chaise")
                .status(IEnumResourceStatus.Types.AVAILABLE)
                .acquisitionDate(LocalDate.of(2024, 3, 10))
                .lifetimeYears(8)
                .purchaseCost(150.0)
                .supplier("Steelcase France")
                .serialNumber("STC-2024-005")
                .location("Bâtiment A - Salle 102")
                .responsible("Service logistique")
                .assignedTo(null)
                .notes("Garantie 5 ans")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("TAB-006")
                .name("Table pliante en bois")
                .description("Table rectangulaire 120x70 cm, extensible")
                .category(IEnumResourceCategory.Types.MOBILIER)
                .subCategory("Table")
                .status(IEnumResourceStatus.Types.AVAILABLE)
                .acquisitionDate(LocalDate.of(2023, 5, 15))
                .lifetimeYears(10)
                .purchaseCost(120.0)
                .supplier("Ikea Pro")
                .serialNumber("IKE-2023-006")
                .location("Stock - Entrepôt B")
                .responsible("Service logistique")
                .assignedTo(null)
                .notes("Lot de 20 tables disponibles")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("IMP-007")
                .name("Imprimante multifonction Xerox")
                .description("Impression, scan, copie, recto verso, réseau")
                .category(IEnumResourceCategory.Types.INFORMATIQUE)
                .subCategory("Imprimante")
                .status(IEnumResourceStatus.Types.AVAILABLE)
                .acquisitionDate(LocalDate.of(2023, 11, 1))
                .lifetimeYears(5)
                .purchaseCost(800.0)
                .supplier("Xerox France")
                .serialNumber("XER-2023-007")
                .location("Bâtiment A - Bureau direction")
                .responsible("Service informatique")
                .assignedTo(null)
                .notes("Consommables : toner noir et couleurs")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("LAB-008")
                .name("Microscope binoculaire Leica")
                .description("Grossissement x10 à x100, éclairage LED")
                .category(IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE)
                .subCategory("Microscope")
                .status(IEnumResourceStatus.Types.AVAILABLE)
                .acquisitionDate(LocalDate.of(2022, 9, 1))
                .lifetimeYears(8)
                .purchaseCost(450.0)
                .supplier("Leica Microsystems")
                .serialNumber("LEI-2022-008")
                .location("Bâtiment C - Labo SVT")
                .responsible("Enseignant SVT")
                .assignedTo(null)
                .notes("Lot de 10 microscopes")
                .build());

        resources.add(ResourceDto.builder()
                .id(idGenerator.getAndIncrement())
                .code("PC-009")
                .name("Poste fixe Lenovo ThinkCentre")
                .description("Core i5, 8 Go RAM, 256 Go SSD, écran 24 pouces")
                .category(IEnumResourceCategory.Types.INFORMATIQUE)
                .subCategory("Poste fixe")
                .status(IEnumResourceStatus.Types.ASSIGNED)
                .acquisitionDate(LocalDate.of(2024, 2, 1))
                .lifetimeYears(4)
                .purchaseCost(850.0)
                .supplier("Lenovo France")
                .serialNumber("LEN-2024-009")
                .location("Bâtiment B - Salle info")
                .responsible("Service informatique")
                .assignedTo("Salle informatique 1")
                .notes("Windows 11, suite Office installée")
                .build());

        idGenerator.set(10L);
    }

    public List<ResourceDto> findAll() {
        return new ArrayList<>(resources);
    }

    public Optional<ResourceDto> findById(Long id) {
        return resources.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public ResourceDto save(ResourceDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) {
                dto.setStatus(IEnumResourceStatus.Types.AVAILABLE);
            }
            resources.add(dto);
        } else {
            Optional<ResourceDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = resources.indexOf(existing.get());
                resources.set(index, dto);
            } else {
                throw new RuntimeException("Ressource non trouvée avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        resources.removeIf(r -> r.getId().equals(id));
    }

    public List<ResourceDto> findByCategory(IEnumResourceCategory.Types category) {
        return resources.stream()
                .filter(r -> r.getCategory() == category)
                .collect(Collectors.toList());
    }

    public List<ResourceDto> findByStatus(IEnumResourceStatus.Types status) {
        return resources.stream()
                .filter(r -> r.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<ResourceDto> search(String query) {
        String lower = query.toLowerCase();
        return resources.stream()
                .filter(r -> r.getName().toLowerCase().contains(lower) ||
                        r.getCode().toLowerCase().contains(lower) ||
                        r.getDescription().toLowerCase().contains(lower) ||
                        r.getSerialNumber().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public ResourceDto changeStatus(Long id, IEnumResourceStatus.Types newStatus) {
        Optional<ResourceDto> existing = findById(id);
        if (existing.isPresent()) {
            ResourceDto dto = existing.get();
            dto.setStatus(newStatus);
            return save(dto);
        }
        throw new RuntimeException("Ressource non trouvée avec l'id : " + id);
    }

    public ResourceDto assignTo(Long id, String assignedTo) {
        Optional<ResourceDto> existing = findById(id);
        if (existing.isPresent()) {
            ResourceDto dto = existing.get();
            dto.setAssignedTo(assignedTo);
            dto.setStatus(IEnumResourceStatus.Types.ASSIGNED);
            return save(dto);
        }
        throw new RuntimeException("Ressource non trouvée avec l'id : " + id);
    }
}