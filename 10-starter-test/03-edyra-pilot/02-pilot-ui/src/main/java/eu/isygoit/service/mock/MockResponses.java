package eu.isygoit.service.mock;

import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared ResponseEnvelope helpers for the mock services.
 * Keeps the interface-override boilerplate out of every mock.
 */
final class MockResponses {

    private MockResponses() {
    }

    static <T> ResponseEntity<List<T>> list(List<T> all) {
        return ResponseEntity.ok(new ArrayList<>(all));
    }

    /**
     * Raw-cast variant used when the interface expects List<MinDto> but the store holds List<FullDto>.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static <M, F> ResponseEntity<List<M>> listCast(List<F> all) {
        return ResponseEntity.ok((List) new ArrayList<>(all));
    }

    static <T> ResponseEntity<PaginatedResponseDto<T>> paginate(
            List<T> all, Integer page, Integer size) {
        int p = (page == null || page < 0) ? 0 : page;
        int s = (size == null || size <= 0) ? 20 : size;
        int total = all.size();
        int from = Math.min(p * s, total);
        int to = Math.min(from + s, total);
        return ResponseEntity.ok(PaginatedResponseDto.<T>builder()
                .content(new ArrayList<>(all.subList(from, to)))
                .pageNumber(p)
                .pageSize(s)
                .totalElements(total)
                .totalPages(s == 0 ? 0 : (int) Math.ceil((double) total / s))
                .build());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static <M, F> ResponseEntity<PaginatedResponseDto<M>> paginateCast(
            List<F> all, Integer page, Integer size) {
        int p = (page == null || page < 0) ? 0 : page;
        int s = (size == null || size <= 0) ? 20 : size;
        int total = all.size();
        int from = Math.min(p * s, total);
        int to = Math.min(from + s, total);
        PaginatedResponseDto<M> body = (PaginatedResponseDto) PaginatedResponseDto.<F>builder()
                .content(new ArrayList<>(all.subList(from, to)))
                .pageNumber(p)
                .pageSize(s)
                .totalElements(total)
                .totalPages(s == 0 ? 0 : (int) Math.ceil((double) total / s))
                .build();
        return ResponseEntity.ok(body);
    }

    static <T> ResponseEntity<T> created(T body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    static ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }

    static ResponseEntity<Long> count(long n) {
        return ResponseEntity.ok(n);
    }

    static ResponseEntity<List<CriteriaFieldDto>> emptyCriteria() {
        return ResponseEntity.ok(new ArrayList<>());
    }
}