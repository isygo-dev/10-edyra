package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class RoomMockService {

    private final List<RoomDto> rooms = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    public RoomMockService() {
        initMockData();
    }

    private void initMockData() {
        rooms.add(RoomDto.builder().id(1L).name("Salle 101").code("R101").type(IEnumRoomType.Types.CLASSROOM).capacity(30)
                .floor("RDC").building("Bâtiment A")
                .description("Salle standard").hasProjector(true).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(2L).name("Salle 102").code("R102").type(IEnumRoomType.Types.CLASSROOM).capacity(28)
                .floor("RDC").building("Bâtiment A")
                .description("Audiovisuel").hasProjector(true).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(3L).name("Amphithéâtre A").code("AMPH-A").type(IEnumRoomType.Types.AMPHITHEATER).capacity(150)
                .floor("1er").building("Bâtiment B")
                .description("Grand amphithéâtre").hasProjector(true).hasWhiteboard(false).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(4L).name("Labo Chimie").code("LAB-CHIM").type(IEnumRoomType.Types.LABORATORY).capacity(20)
                .floor("2ème").building("Bâtiment C")
                .description("TP chimie").hasProjector(false).hasWhiteboard(true).hasWiFi(false)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(5L).name("Salle info 1").code("INFO-1").type(IEnumRoomType.Types.COMPUTER_LAB).capacity(20)
                .floor("1er").building("Bâtiment A")
                .description("20 postes").hasProjector(true).hasWhiteboard(false).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(6L).name("Salle 103").code("R103").type(IEnumRoomType.Types.CLASSROOM).capacity(25)
                .floor("RDC").building("Bâtiment A")
                .description("Petite salle").hasProjector(false).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.UNDER_MAINTENANCE).build());
        rooms.add(RoomDto.builder().id(7L).name("Salle 201").code("R201").type(IEnumRoomType.Types.CLASSROOM).capacity(32)
                .floor("1er").building("Bâtiment B")
                .description("Vue sur parc").hasProjector(true).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(8L).name("Salle 202").code("R202").type(IEnumRoomType.Types.CLASSROOM).capacity(30)
                .floor("1er").building("Bâtiment B")
                .description("Salle lumineuse").hasProjector(true).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(9L).name("Salle 104").code("R104").type(IEnumRoomType.Types.CLASSROOM).capacity(26)
                .floor("RDC").building("Bâtiment A")
                .description("Tableau noir").hasProjector(false).hasWhiteboard(true).hasWiFi(false)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(10L).name("Salle 203").code("R203").type(IEnumRoomType.Types.CLASSROOM).capacity(28)
                .floor("1er").building("Bâtiment B")
                .description("Salle de musique").hasProjector(false).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(11L).name("Salle 204").code("R204").type(IEnumRoomType.Types.CLASSROOM).capacity(30)
                .floor("1er").building("Bâtiment B")
                .description("Arts plastiques").hasProjector(true).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        rooms.add(RoomDto.builder().id(12L).name("Salle 301").code("R301").type(IEnumRoomType.Types.CLASSROOM).capacity(32)
                .floor("2ème").building("Bâtiment C")
                .description("Vue sur cour").hasProjector(true).hasWhiteboard(true).hasWiFi(true)
                .status(IEnumRoomStatus.Types.AVAILABLE).build());
        idGenerator.set(13L);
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
                dto.setStatus(IEnumRoomStatus.Types.AVAILABLE);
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

    public RoomDto changeStatus(Long id, IEnumRoomStatus.Types newStatus) {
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
                    .status(IEnumRoomStatus.Types.AVAILABLE)
                    .build();
            return save(copy);
        }
        throw new RuntimeException("Impossible de dupliquer la salle avec l'id : " + id);
    }
}