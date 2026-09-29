package eu.isygoit.edyra.mock;

import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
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
                e.setTargetProfiles(m.getTargetProfiles());
                e.setTargetLevels(m.getTargetLevels());
                e.setTargetClasses(m.getTargetClasses());
                e.setTotalRecipients(m.getTotalRecipients());
                e.setReadCount(m.getReadCount());
                e.setAttachments(m.getAttachments());
                e.setReceipts(m.getReceipts());
            });
        }
        return m;
    }

    // ===== IMappedCrudFetchApi =====
    @Override public ResponseEntity<List<MessageMinDto>> findAllList() {
        return MockResponses.listCast(store.getMessages());
    }

    @Override public ResponseEntity<List<MessageDto>> findAllListFull() {
        return MockResponses.list(store.getMessages());
    }

    @Override public ResponseEntity<PaginatedResponseDto<MessageMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getMessages(), page, size);
    }

    @Override public ResponseEntity<PaginatedResponseDto<MessageDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getMessages(), page, size);
    }

    @Override public ResponseEntity<MessageDto> findById(Long id) {
        return store.findMessage(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getMessages().size());
    }

    @Override public ResponseEntity<PaginatedResponseDto<MessageDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getMessages(), page, size);
    }

    @Override public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override public ResponseEntity<MessageDto> create(MessageDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override public ResponseEntity<List<MessageDto>> createBatch(List<MessageDto> objects) {
        List<MessageDto> created = new ArrayList<>();
        for (MessageDto o : objects) { o.setId(null); created.add(saveInternal(o)); }
        return MockResponses.created(created);
    }

    @Override public ResponseEntity<MessageDto> update(Long id, MessageDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override public ResponseEntity<?> delete(Long id) {
        store.getMessages().removeIf(m -> Objects.equals(m.getId(), id));
        return MockResponses.noContent();
    }

    @Override public ResponseEntity<?> deleteBatch(List<Long> ids) {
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

    public long getTotalMessages()    { return store.getMessages().size(); }
    public long getSentMessages()     { return store.getMessages().stream().filter(m -> "SENT".equals(m.getStatus())).count(); }
    public long getDraftMessages()    { return store.getMessages().stream().filter(m -> "DRAFT".equals(m.getStatus())).count(); }
    public long getArchivedMessages() { return store.getMessages().stream().filter(m -> "ARCHIVED".equals(m.getStatus())).count(); }

    public double getAverageReadRate() {
        return store.getMessages().stream()
                .filter(m -> "SENT".equals(m.getStatus()))
                .mapToDouble(MessageDto::getReadRate).average().orElse(0);
    }

    public List<String> getAvailableStatuses()   { return List.of("DRAFT", "SENT", "ARCHIVED"); }
    public List<String> getAvailablePriorities() { return List.of("HIGH", "MEDIUM", "LOW"); }
    public List<String> getAvailableTypes()      { return List.of("INFO", "ALERT", "ANNOUNCEMENT"); }
    public List<String> getAvailableProfiles()   { return List.of("FAMILY", "TEACHER", "STAFF"); }
    public List<String> getAvailableLevels()     { return List.of("6A", "6B", "5D", "4C", "3A", "3B", "Seconde 1", "Terminale A"); }
    public List<String> getAvailableClasses()    { return getAvailableLevels(); }
}