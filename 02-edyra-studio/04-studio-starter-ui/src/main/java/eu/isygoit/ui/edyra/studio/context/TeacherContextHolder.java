package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Who the signed-in user is as a teacher, resolved once per browser session through PILOT (US-002).
 *
 * <p>STUDIO keeps no teacher or assignment data of its own: this holder only remembers PILOT's last definitive
 * answer for the lifetime of the Vaadin session, so that every screen can ask "who am I" without a new remote call.
 * A failure is never cached, so a retry really retries. Call {@link #refresh()} after the school fixed the link.
 */
@Slf4j
@SpringComponent
@VaadinSessionScope
public class TeacherContextHolder {

    private final TeacherContextServiceApi teacherContextService;
    private volatile TeacherContextResult cached;

    @Autowired
    public TeacherContextHolder(TeacherContextServiceApi teacherContextService) {
        this.teacherContextService = teacherContextService;
    }

    /**
     * The cached answer, or a fresh one when none is cached. Runs the remote call off the UI thread, with the
     * caller's request context propagated.
     */
    public CompletableFuture<TeacherContextResult> load() {
        TeacherContextResult known = cached;
        if (known != null) {
            return CompletableFuture.completedFuture(known);
        }
        return fetch();
    }

    /**
     * Forgets the cached answer and asks PILOT again.
     */
    public CompletableFuture<TeacherContextResult> refresh() {
        cached = null;
        return fetch();
    }

    /**
     * The cached answer if one is known, without any remote call.
     */
    public TeacherContextResult current() {
        return cached;
    }

    private CompletableFuture<TeacherContextResult> fetch() {
        return ContextAwareAsync.supplyAsync(teacherContextService::getMyContext)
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
