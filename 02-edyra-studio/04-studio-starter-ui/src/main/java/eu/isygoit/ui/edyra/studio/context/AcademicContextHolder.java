package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.shared.Registration;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import eu.isygoit.api.AcademicContextServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.AcademicContextDto;
import eu.isygoit.dto.data.AcademicPeriodContextDto;
import eu.isygoit.dto.data.AcademicYearContextDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * The school year and period the teacher works in, for the whole browser session (US-003).
 *
 * <p>The list of years and periods and the default to propose come from PILOT (STUDIO owns no calendar). This holder
 * remembers them, and the teacher's choice, for the lifetime of the Vaadin session so that every screen scopes its
 * queries the same way and reacts when the choice changes. A failed load is never cached, so a retry really retries;
 * a refresh keeps the teacher's choice when it still exists.
 *
 * <p>{@link #select} and {@link #selectYear} are meant to be called from the UI thread; listeners are notified
 * synchronously on the calling thread, after the state has changed.
 */
@Slf4j
@SpringComponent
@VaadinSessionScope
public class AcademicContextHolder {

    private final AcademicContextServiceApi academicContextService;
    private final List<Consumer<AcademicSelection>> listeners = new CopyOnWriteArrayList<>();

    private volatile AcademicContextResult cached;
    private volatile AcademicSelection selection;

    @Autowired
    public AcademicContextHolder(AcademicContextServiceApi academicContextService) {
        this.academicContextService = academicContextService;
    }

    /**
     * The period of {@code year} to propose on {@code today}: containing it, else upcoming, else last past, else
     * {@code null} (whole year).
     */
    public static AcademicPeriodContextDto defaultPeriodOf(AcademicYearContextDto year, LocalDate today) {
        List<AcademicPeriodContextDto> periods = year.getPeriods() == null ? List.of() : year.getPeriods();
        return periods.stream()
                .filter(p -> !today.isBefore(p.getStartDate()) && !today.isAfter(p.getEndDate()))
                .max(Comparator.comparing(AcademicPeriodContextDto::getStartDate))
                .or(() -> periods.stream()
                        .filter(p -> p.getStartDate().isAfter(today))
                        .min(Comparator.comparing(AcademicPeriodContextDto::getStartDate)))
                .or(() -> periods.stream()
                        .filter(p -> p.getEndDate().isBefore(today))
                        .max(Comparator.comparing(AcademicPeriodContextDto::getEndDate)))
                .orElse(null);
    }

    private static AcademicYearContextDto findYear(AcademicContextDto dto, String yearCode) {
        if (yearCode == null) {
            return null;
        }
        return dto.getYears().stream()
                .filter(y -> yearCode.equalsIgnoreCase(y.getCode()))
                .findFirst()
                .orElse(null);
    }

    private static AcademicSelection resolve(AcademicContextDto dto, String yearCode, String periodCode) {
        AcademicYearContextDto year = findYear(dto, yearCode);
        if (year == null) {
            return null;
        }
        if (periodCode == null) {
            return new AcademicSelection(year, null);
        }
        return (year.getPeriods() == null ? List.<AcademicPeriodContextDto>of() : year.getPeriods()).stream()
                .filter(p -> periodCode.equalsIgnoreCase(p.getCode()))
                .findFirst()
                .map(p -> new AcademicSelection(year, p))
                .orElse(null);
    }

    /**
     * The cached answer, or a fresh one when none is cached. The remote call runs off the UI thread with the caller's
     * request context propagated. On the first successful load the selection becomes PILOT's default.
     */
    public CompletableFuture<AcademicContextResult> load() {
        AcademicContextResult known = cached;
        return known != null ? CompletableFuture.completedFuture(known) : fetch();
    }

    /**
     * Asks PILOT again. The teacher's current choice is kept when it still exists, otherwise the default applies.
     */
    public CompletableFuture<AcademicContextResult> refresh() {
        cached = null;
        return fetch();
    }

    public AcademicContextResult current() {
        return cached;
    }

    /**
     * The current choice, or {@code null} until a successful load (or when no school year exists).
     */
    public AcademicSelection selection() {
        return selection;
    }

    /**
     * Server date used for the default, to compare periods with "today" consistently with PILOT.
     */
    public LocalDate today() {
        AcademicContextResult result = cached;
        return result != null && result.context() != null && result.context().getToday() != null
                ? result.context().getToday() : LocalDate.now();
    }

    /**
     * Chooses a year and a period ({@code periodCode == null} for the whole year).
     *
     * @throws IllegalArgumentException when the year or the period does not exist in the loaded context
     * @throws IllegalStateException    when nothing is loaded yet
     */
    public void select(String yearCode, String periodCode) {
        AcademicSelection next = resolve(requireContext(), yearCode, periodCode);
        if (next == null) {
            throw new IllegalArgumentException("Unknown school year or period: " + yearCode + "/" + periodCode);
        }
        change(next);
    }

    // ------------------------------------------------------------------ internals

    /**
     * Chooses a year and lets the context pick its period: the one that contains today, else the next to start,
     * else the last one, else the whole year.
     */
    public void selectYear(String yearCode) {
        AcademicYearContextDto year = findYear(requireContext(), yearCode);
        if (year == null) {
            throw new IllegalArgumentException("Unknown school year: " + yearCode);
        }
        change(new AcademicSelection(year, defaultPeriodOf(year, today())));
    }

    /**
     * Registers a listener called whenever the selection changes (including the first one set by a load).
     */
    public Registration addSelectionListener(Consumer<AcademicSelection> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    private CompletableFuture<AcademicContextResult> fetch() {
        return ContextAwareAsync.supplyAsync(academicContextService::getAcademicContext)
                .handle((response, failure) -> {
                    if (failure != null) {
                        return unavailable(failure);
                    }
                    AcademicContextResult result = toResult(response);
                    if (result.status() != AcademicContextResult.Status.UNAVAILABLE) {
                        cached = result;
                        applyAfterLoad(result);
                    }
                    return result;
                });
    }

    private void applyAfterLoad(AcademicContextResult result) {
        AcademicContextDto dto = result.context();
        AcademicSelection previous = selection;
        AcademicSelection next = null;
        if (previous != null) {
            next = resolve(dto, previous.yearCode(), previous.periodCode());
        }
        if (next == null) {
            next = resolve(dto, dto.getDefaultYearCode(), dto.getDefaultPeriodCode());
        }
        if (next == null && !dto.getYears().isEmpty()) {
            AcademicYearContextDto first = dto.getYears().get(0);
            next = new AcademicSelection(first, defaultPeriodOf(first, today()));
        }
        if (next == null) {
            selection = null;
            if (previous != null) {
                listeners.forEach(l -> l.accept(null));
            }
            return;
        }
        change(next);
    }

    private void change(AcademicSelection next) {
        AcademicSelection previous = selection;
        selection = next;
        if (previous == null || !previous.sameAs(next)) {
            listeners.forEach(l -> l.accept(next));
        }
    }

    private AcademicContextDto requireContext() {
        AcademicContextResult result = cached;
        if (result == null || result.context() == null) {
            throw new IllegalStateException("The academic context is not loaded");
        }
        return result.context();
    }

    private AcademicContextResult toResult(ResponseEntity<AcademicContextDto> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return unavailable(new IllegalStateException("Academic context response was empty or unsuccessful"));
        }
        return AcademicContextResult.of(response.getBody());
    }

    private AcademicContextResult unavailable(Throwable failure) {
        String reference = UUID.randomUUID().toString().substring(0, 8);
        log.error("Academic context unavailable (reference {})", reference, failure);
        return AcademicContextResult.unavailable(reference);
    }
}
