package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.RoomDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class RoomService {

    private final List<RoomDto> rooms = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public RoomService() {
        initMockData();
    }

    private void initMockData() {
        rooms.add(RoomDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Salle 101")
                .code("R101")
                .type("Classe")
                .capacity(30)
                .floor("RDC")
                .building("Bâtiment A")
                .description("Salle de cours standard avec tableau blanc")
                .hasProjector(true)
                .hasWhiteboard(true)
                .hasWiFi(true)
                .status(RoomDto.RoomStatus.AVAILABLE)
                .build()
        );

        rooms.add(RoomDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Salle 102")
                .code("R102")
                .type("Classe")
                .capacity(28)
                .floor("RDC")
                .building("Bâtiment A")
                .description("Salle de cours avec équipement audiovisuel")
                .hasProjector(true)
                .hasWhiteboard(true)
                .hasWiFi(true)
                .status(RoomDto.RoomStatus.AVAILABLE)
                .build()
        );

        rooms.add(RoomDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Amphithéâtre A")
                .code("AMPH-A")
                .type("Amphithéâtre")
                .capacity(150)
                .floor("1er étage")
                .building("Bâtiment B")
                .description("Grand amphithéâtre pour conférences et cours magistraux")
                .hasProjector(true)
                .hasWhiteboard(false)
                .hasWiFi(true)
                .status(RoomDto.RoomStatus.AVAILABLE)
                .build()
        );

        rooms.add(RoomDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Laboratoire de chimie")
                .code("LAB-CHIM")
                .type("Laboratoire")
                .capacity(20)
                .floor("2ème étage")
                .building("Bâtiment C")
                .description("Laboratoire équipé pour les travaux pratiques de chimie")
                .hasProjector(false)
                .hasWhiteboard(true)
                .hasWiFi(false)
                .status(RoomDto.RoomStatus.AVAILABLE)
                .build()
        );

        rooms.add(RoomDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Salle informatique 1")
                .code("INFO-1")
                .type("Salle informatique")
                .capacity(20)
                .floor("1er étage")
                .building("Bâtiment A")
                .description("Salle avec 20 postes informatiques")
                .hasProjector(true)
                .hasWhiteboard(false)
                .hasWiFi(true)
                .status(RoomDto.RoomStatus.AVAILABLE)
                .build()
        );
    }

    public List<RoomDto> findAll() {
        return new ArrayList<>(rooms);
    }

    public Optional<RoomDto> findById(Long id) {
        return rooms.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public RoomDto save(RoomDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            if (dto.getStatus() == null) {
                dto.setStatus(RoomDto.RoomStatus.AVAILABLE);
            }
            rooms.add(dto);
        } else {
            Optional<RoomDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = rooms.indexOf(existing.get());
                rooms.set(index, dto);
            } else {
                throw new RuntimeException("Salle non trouvée avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        rooms.removeIf(r -> r.getId().equals(id));
    }

    public RoomDto changeStatus(Long id, RoomDto.RoomStatus newStatus) {
        Optional<RoomDto> existing = findById(id);
        if (existing.isPresent()) {
            RoomDto dto = existing.get();
            dto.setStatus(newStatus);
            return save(dto);
        }
        throw new RuntimeException("Salle non trouvée avec l'id : " + id);
    }

    public RoomDto duplicate(Long id) {
        Optional<RoomDto> original = findById(id);
        if (original.isPresent()) {
            RoomDto src = original.get();
            RoomDto copy = RoomDto.builder()
                    .name(src.getName() + " (copie)")
                    .code(src.getCode() + "_copy")
                    .type(src.getType())
                    .capacity(src.getCapacity())
                    .floor(src.getFloor())
                    .building(src.getBuilding())
                    .description(src.getDescription() + " (copie)")
                    .hasProjector(src.getHasProjector())
                    .hasWhiteboard(src.getHasWhiteboard())
                    .hasWiFi(src.getHasWiFi())
                    .status(RoomDto.RoomStatus.AVAILABLE)
                    .build();
            return save(copy);
        }
        throw new RuntimeException("Impossible de dupliquer la salle avec l'id : " + id);
    }
}