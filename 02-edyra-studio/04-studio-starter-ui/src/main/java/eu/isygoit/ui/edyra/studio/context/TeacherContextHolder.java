package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import com.vaadin.flow.shared.Registration;
import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Who the signed-in user is as a teacher, resolved once per browser session through PILOT (US-002).
 *
 * <p>STUDIO keeps no teacher or assignment data of its own: this holder only remembers PILOT's last definitive
 * answer for the lifetime of the Vaadin session, so that every screen can ask "who am I" without a new remote call.
 * A failure is never cached, so a retry really retries. Call {@link #refresh()} after the school fixed the link.
 */
@Slf4j
@Component
@VaadinSessionScope
public class TeacherContextHolder {

    private final TeacherContextServiceApi teacherContextService;
    private final List<Consumer<TeacherContextResult>> listeners = new CopyOnWriteArrayList<>();
    private volatile TeacherContextResult cached;
    private CompletableFuture<TeacherContextResult> inFlight;

    @Autowired
    public TeacherContextHolder(TeacherContextServiceApi teacherContextService) {
        this.teacherContextService = teacherContextService;
    }

    /**
     * The cached answer, or a fresh one when none is cached. Runs the remote call off the UI thread, with the
     * caller's request context propagated.
     */
    public synchronized CompletableFuture<TeacherContextResult> load() {
        TeacherContextResult known = cached;
        if (known != null) {
            return CompletableFuture.completedFuture(known);
        }
        return fetch();
    }

    /**
     * Forgets the cached answer and asks PILOT again.
     */
    public synchronized CompletableFuture<TeacherContextResult> refresh() {
        cached = null;
        return fetch();
    }

    /**
     * The cached answer if one is known, without any remote call.
     */
    public TeacherContextResult current() {
        return cached;
    }

    public Registration addResultListener(Consumer<TeacherContextResult> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    private synchronized CompletableFuture<TeacherContextResult> fetch() {
        if (inFlight != null) {
            return inFlight;
        }
        CompletableFuture<TeacherContextResult> request = ContextAwareAsync
                .supplyAsync(teacherContextService::getMyContext)
                .handle((response, failure) -> {
                    if (failure != null) {
                        return unavailable(failure);
                    }
                    TeacherContextResult result = toResult(response);
                    if (result.status() != TeacherContextResult.Status.UNAVAILABLE) {
                        cached = result;
                    }
                    return result;
                });
        inFlight = request;
        request.whenComplete((result, failure) -> {
            synchronized (this) {
                if (inFlight == request) {
                    inFlight = null;
                }
            }
            if (failure == null) {
                notifyListeners(result);
            }
        });
        return request;
    }

    private void notifyListeners(TeacherContextResult result) {
        for (Consumer<TeacherContextResult> listener : listeners) {
            try {
                listener.accept(result);
            } catch (RuntimeException failure) {
                log.error("Failed to notify a teacher-context listener", failure);
            }
        }
    }

    private TeacherContextResult toResult(ResponseEntity<eu.isygoit.dto.data.TeacherContextDto> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return unavailable(new IllegalStateException("Teacher context response was empty or unsuccessful"));
        }
        return TeacherContextResult.of(response.getBody());
    }

    private TeacherContextResult unavailable(Throwable failure) {
        String reference = UUID.randomUUID().toString().substring(0, 8);
        log.error("Teacher context unavailable (reference {})", reference, failure);
        return TeacherContextResult.unavailable(reference);
    }
}
