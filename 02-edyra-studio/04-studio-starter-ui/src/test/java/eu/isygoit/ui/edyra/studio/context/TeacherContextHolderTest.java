package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.shared.Registration;
import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.async.AsyncTestSupport;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeacherContextHolderTest {

    private final AtomicInteger calls = new AtomicInteger();
    private ResponseEntity<TeacherContextDto> answer;
    private RuntimeException failure;
    private TeacherContextHolder holder;

    @BeforeEach
    void setUp() {
        AsyncTestSupport.useDirectExecutor();
        TeacherContextServiceApi api = () -> {
            calls.incrementAndGet();
            if (failure != null) {
                throw failure;
            }
            return answer;
        };
        holder = new TeacherContextHolder(api);
    }

    @Test
    void linkedAnswerIsCachedForTheSession() {
        answer = ok(IEnumTeacherLinkStatus.Types.LINKED);

        TeacherContextResult first = holder.load().join();
        TeacherContextResult second = holder.load().join();

        assertEquals(TeacherContextResult.Status.LINKED, first.status());
        assertTrue(first.isLinked());
        assertEquals(first, second);
        assertEquals(1, calls.get(), "second load must not call PILOT again");
        assertEquals(first, holder.current());
    }

    @Test
    void businessOutcomesAreCachedToo() {
        answer = ok(IEnumTeacherLinkStatus.Types.NOT_LINKED);

        holder.load().join();
        holder.load().join();

        assertEquals(1, calls.get());
        assertFalse(holder.current().isLinked());
    }

    @Test
    void transportFailureIsUnavailableNotCachedAndCarriesAReference() {
        failure = new IllegalStateException("connection refused");

        TeacherContextResult result = holder.load().join();

        assertEquals(TeacherContextResult.Status.UNAVAILABLE, result.status());
        assertNull(result.context());
        assertNotNull(result.reference());
        assertNull(holder.current());

        failure = null;
        answer = ok(IEnumTeacherLinkStatus.Types.LINKED);
        assertEquals(TeacherContextResult.Status.LINKED, holder.load().join().status(), "a retry really retries");
        assertEquals(2, calls.get());
    }

    @Test
    void emptyOrUnsuccessfulResponseIsUnavailable() {
        answer = ResponseEntity.status(HttpStatus.NO_CONTENT).build();

        assertEquals(TeacherContextResult.Status.UNAVAILABLE, holder.load().join().status());
        assertNull(holder.current());
    }

    @Test
    void refreshForgetsTheCachedAnswer() {
        answer = ok(IEnumTeacherLinkStatus.Types.NOT_LINKED);
        holder.load().join();

        answer = ok(IEnumTeacherLinkStatus.Types.LINKED);
        TeacherContextResult refreshed = holder.refresh().join();

        assertEquals(TeacherContextResult.Status.LINKED, refreshed.status());
        assertEquals(2, calls.get());
    }

    @Test
    void listenersReceiveRetryResultsAndCanBeRemoved() {
        List<TeacherContextResult.Status> results = new ArrayList<>();
        Registration registration = holder.addResultListener(result -> results.add(result.status()));

        failure = new IllegalStateException("connection refused");
        holder.load().join();
        failure = null;
        answer = ok(IEnumTeacherLinkStatus.Types.LINKED);
        holder.refresh().join();

        assertEquals(List.of(TeacherContextResult.Status.UNAVAILABLE, TeacherContextResult.Status.LINKED), results);

        registration.remove();
        holder.refresh().join();
        assertEquals(2, results.size());
    }

    @Test
    void everyPilotOutcomeMapsToItsOwnStatus() {
        for (IEnumTeacherLinkStatus.Types pilot : IEnumTeacherLinkStatus.Types.values()) {
            TeacherContextResult result = TeacherContextResult.of(
                    TeacherContextDto.builder().status(pilot).build());

            assertEquals(pilot.name(), result.status().name());
            assertEquals(pilot == IEnumTeacherLinkStatus.Types.LINKED, result.isLinked());
        }
    }

    private static ResponseEntity<TeacherContextDto> ok(IEnumTeacherLinkStatus.Types status) {
        return ResponseEntity.ok(TeacherContextDto.builder().status(status).teacherCode("TCH000001").build());
    }
}
