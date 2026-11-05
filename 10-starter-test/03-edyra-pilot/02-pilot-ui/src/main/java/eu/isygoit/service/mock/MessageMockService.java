package eu.isygoit.service.mock;

import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.enums.IEnumMessageStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class MessageMockService implements MessageServiceApi {

    private final MockStore store;

    private MessageDto saveInternal(MessageDto m) {
        if (m.getId() == null) {
            m.setId(store.getMessageIdGen().getAndIncrement());
            store.getMessages().add(m);
        } else {
            store.findMessage(m.getId()).ifPresent(e -> {
                e.setTitle(m.getTitle());
                e.setContent(m.getContent());
                e.setSender(m.getSender());
                e.setSendDate(m.getSendDate());
                e.setExpiryDate(m.getExpiryDate());
                e.setPriority(m.getPriority());
                e.setType(m.getType());
                e.setStatus(m.getStatus());
                e.setAttachments(m.getAttachments());
            });
        }
        return m;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<MessageMinDto>> findAllList() {
        return MockResponses.listCast(store.getMessages());
    }

    @Override
    public ResponseEntity<List<MessageDto>> findAllListFull() {
        return MockResponses.list(store.getMessages());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<MessageMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getMessages(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<MessageDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getMessages(), page, size);
    }

    @Override
    public ResponseEntity<MessageDto> findById(Long id) {
        return store.findMessage(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> sendEmail(Long id) {
        MessageDto message = store.findMessage(id).orElse(null);
        if (message == null) {
            return ResponseEntity.notFound().build();
        }
        if (message.getStatus() != IEnumMessageStatus.Types.READY) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        message.setStatus(IEnumMessageStatus.Types.SENT);
        message.setSendDate(LocalDateTime.now());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getMessages().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<MessageDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getMessages(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<MessageDto> create(MessageDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<MessageDto>> createBatch(List<MessageDto> objects) {
        List<MessageDto> created = new ArrayList<>();
        for (MessageDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<MessageDto> update(Long id, MessageDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getMessages().removeIf(m -> Objects.equals(m.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getMessages().removeIf(m -> ids.contains(m.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<MessageDto> filter(String status, String priority, String type,
                                   LocalDateTime from, LocalDateTime to) {
        return store.getMessages().stream()
                .filter(m -> status == null || status.equals(m.getStatus()))
                .filter(m -> priority == null || priority.equals(m.getPriority()))
                .filter(m -> type == null || type.equals(m.getType()))
                .filter(m -> from == null || !m.getSendDate().isBefore(from))
                .filter(m -> to == null || !m.getSendDate().isAfter(to))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAvailableProfiles() {
        return List.of("FAMILY", "TEACHER", "STAFF");
    }

    @Override
    public List<String> getAvailableLevels() {
        return List.of("6A", "6B", "5D", "4C", "3A", "3B", "Seconde 1", "Terminale A");
    }

    @Override
    public List<String> getAvailableClasses() {
        return getAvailableLevels();
    }
}