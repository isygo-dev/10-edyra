package eu.isygoit.service.mock;

import eu.isygoit.api.PaymentServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.dto.data.PaymentMinDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * In-memory payments for the test profile; the enrollment keeps its own copy through the enrollment update.
 */
@Service
@Profile("test")
@RequiredArgsConstructor
public class PaymentMockService implements PaymentServiceApi {

    private final MockStore store;

    private PaymentDto save(PaymentDto payment) {
        if (payment.getId() == null) {
            payment.setId(store.getPaymentIdGen().getAndIncrement());
            payment.setCode("PAY" + String.format("%06d", payment.getId()));
            store.getPayments().add(payment);
        } else {
            store.getPayments().removeIf(p -> Objects.equals(p.getId(), payment.getId()));
            store.getPayments().add(payment);
        }
        return payment;
    }

    @Override
    public ResponseEntity<List<PaymentMinDto>> findAllList() {
        return MockResponses.listCast(store.getPayments());
    }

    @Override
    public ResponseEntity<List<PaymentDto>> findAllListFull() {
        return MockResponses.list(store.getPayments());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<PaymentMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getPayments(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<PaymentDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getPayments(), page, size);
    }

    @Override
    public ResponseEntity<PaymentDto> findById(Long id) {
        return store.getPayments().stream().filter(p -> Objects.equals(p.getId(), id)).findFirst()
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getPayments().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<PaymentDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getPayments(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<PaymentDto> create(PaymentDto object) {
        object.setId(null);
        return MockResponses.created(save(object));
    }

    @Override
    public ResponseEntity<List<PaymentDto>> createBatch(List<PaymentDto> objects) {
        List<PaymentDto> created = new ArrayList<>();
        for (PaymentDto o : objects) {
            o.setId(null);
            created.add(save(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<PaymentDto> update(Long id, PaymentDto object) {
        object.setId(id);
        return ResponseEntity.ok(save(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getPayments().removeIf(p -> Objects.equals(p.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getPayments().removeIf(p -> ids.contains(p.getId()));
        return MockResponses.noContent();
    }
}
