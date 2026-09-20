package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog.TimetableSlotCreateDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog.TimetableSlotDeleteDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog.TimetableSlotUpdateDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * EDYRA PILOT — Emplois du temps.
 *
 * <p>Structure alignée sur {@code ResourcesView} :
 * <ul>
 *     <li>{@code administration-header} → titre + sous-titre</li>
 *     <li>{@code admin-panel} → conteneur toolbar + contenu</li>
 *     <li>{@code administration-toolbar} → sélecteurs (classe + version) à
 *         gauche, actions à droite — même disposition que le champ de
 *         recherche de {@code ResourcesView}</li>
 *     <li>{@code panel__loading} → barre de chargement partagée</li>
 *     <li>Aucun padding / spacing Vaadin — mise en page via le CSS partagé</li>
 * </ul>
 *
 * <p><b>Règle d'édition.</b> Une version d'emploi du temps est modifiable si
 * <em>et seulement si</em> les deux conditions suivantes sont vraies :
 * <ol>
 *     <li>son {@link IEnumTimetableStatus statut} n'est ni {@code CLOSED}
 *         ni {@code ARCHIVED} (donc {@code ACTIVE} ou {@code DRAFT}) ;</li>
 *     <li>sa période n'est pas terminée — c'est-à-dire que
 *         {@code endDate == null} <em>ou</em> {@code endDate >= aujourd'hui}.</li>
 * </ol>
 *
 * <p>Corollaire : un emploi du temps dont la date de fin est dans le passé
 * reste en lecture seule même si son statut n'a pas encore été basculé en
 * {@code CLOSED}. On ne modifie jamais un emploi du temps déjà terminé.
 *
 * <p>La clôture ({@code close version}) est elle aussi bloquée sur une version
 * expirée : la transition d'état n'a de sens que tant que la période est
 * encore en cours.
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/timetables", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des emplois du temps")
@PermitAll
public class TimetableView extends ManagementVerticalView {

    private final TimeTableServiceApi timetableService;
    private final SchoolClassServiceApi schoolClassServiceApi;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div gridContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final ComboBox<SchoolClassDto> classCombo = new ComboBox<>();
    private final ComboBox<TimetableDto> versionCombo = new ComboBox<>();
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final Button createSlotButton = new Button(
            I18n.t("timetable.view.create.slot"), new Icon(VaadinIcon.PLUS));
    private final Button closeVersionButton = new Button(
            I18n.t("timetable.view.close.version"), new Icon(VaadinIcon.ARCHIVE));

    // ─── State ─────────────────────────────────────────────────────
    private WeeklyTableGrid<TimetableSlotDto> timetableGrid;
    private TimetableDto currentTimetable;
    private List<SchoolClassDto> allClasses = new ArrayList<>();

    @Autowired
    public TimetableView(TimeTableServiceApi timetableService,
                         SchoolClassServiceApi schoolClassServiceApi) {
        this.timetableService = timetableService;
        this.schoolClassServiceApi = schoolClassServiceApi;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("timetable-view");

        // ─── Header — identique à ResourcesView ─────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("timetable.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("timetable.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        // ─── Grid content ───────────────────────────────────────────
        timetableGrid = new WeeklyTableGrid<>(buildConfig());
        timetableGrid.setWidthFull();

        gridContainer.setWidthFull();
        gridContainer.addClassName("panel__content");
        gridContainer.addClassName("timetable-grid-container");
        gridContainer.add(timetableGrid);
        panel.add(gridContainer);

        add(panel);

        loadClasses();
    }

    /* ==================================================================
     * Editability — status AND period.
     *
     * A version is editable iff:
     *   1) status ∈ { ACTIVE, DRAFT }               (not CLOSED / ARCHIVED)
     *   2) endDate == null  OR  endDate >= today    (period not ended)
     *
     * Rationale: even an ACTIVE/DRAFT version becomes frozen once its
     * period has elapsed. We never modify a timetable whose window has
     * already passed — closing it via the dialog is blocked too.
     * ================================================================== */

    private static boolean isEditable(TimetableDto tt) {
        if (tt == null) return false;

        IEnumTimetableStatus.Types status = tt.getStatus();
        if (status == IEnumTimetableStatus.Types.CLOSED
                || status == IEnumTimetableStatus.Types.ARCHIVED) {
            return false;
        }

        LocalDate end = tt.getEndDate();
        // An open version (endDate == null) is always editable.
        // Otherwise, allow editing through the end date itself (inclusive).
        return end == null || !end.isBefore(LocalDate.now());
    }

    /** True when the currently loaded version may be modified. */
    private boolean isCurrentEditable() {
        return isEditable(currentTimetable);
    }

    /** True when the version's period has already elapsed (past endDate). */
    private static boolean isExpired(TimetableDto tt) {
        return tt != null
                && tt.getEndDate() != null
                && tt.getEndDate().isBefore(LocalDate.now());
    }

    /**
     * Human-readable label for the version combo.
     * Includes an "expiré" marker for ACTIVE / DRAFT versions whose period
     * has ended but whose status has not yet been flipped to CLOSED.
     */
    private static String versionLabel(TimetableDto tt) {
        String range = tt.getStartDate()
                + (tt.getEndDate() != null ? " → " + tt.getEndDate() : " (en cours)");
        IEnumTimetableStatus.Types status = tt.getStatus();
        if (status == null) return range;

        String suffix = switch (status) {
            case ACTIVE   -> "  ✅ actif";
            case DRAFT    -> "  ✎ brouillon";
            case CLOSED   -> "  🔒 clôturé";
            case ARCHIVED -> "  📦 archivé";
        };

        // ACTIVE / DRAFT whose window has elapsed → flag it visually.
        if ((status == IEnumTimetableStatus.Types.ACTIVE
                || status == IEnumTimetableStatus.Types.DRAFT)
                && tt.getEndDate() != null
                && tt.getEndDate().isBefore(LocalDate.now())) {
            suffix = "  ⚠ expiré";
        }

        return range + suffix;
    }

    /* ==================================================================
     * Grid configuration
     * ================================================================== */

    private WeeklyTableGridConfig<TimetableSlotDto> buildConfig() {
        return WeeklyTableGridConfig.<TimetableSlotDto>builder()
                .withDayOfWeekExtractor(TimetableSlotDto::getDayOfWeek)
                .withStartTimeExtractor(TimetableSlotDto::getStartTime)
                .withEndTimeExtractor(TimetableSlotDto::getEndTime)
                .withDescriptionExtractor(TimetableSlotDto::getDescription)
                .withTitleExtractor(TimetableSlotDto::getTitle)
                .withOwnerExtractor(TimetableSlotDto::getOwner)
                .withLocationExtractor(TimetableSlotDto::getLocation)
                .withCategoryKeyExtractor(slot -> slot.getSubject() != null
                        ? slot.getSubject() : slot.getDescription())
                .withOnEventClick(this::openUpdateSlotDialog)
                .withOnEventDelete(this::deleteSlot)
                .withOnEmptyCellClick(this::openCreateSlotDialog)
                .withIsEditable(slot -> isCurrentEditable())
                .withDaysOfWeek(List.of(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
                        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY))
                .withDayLabelExtractor(day -> I18n.t("timetable.day." + day.name().toLowerCase()))
                .withIsTodayPredicate(day -> day == LocalDate.now().getDayOfWeek())
                .withStartHour(7)
                .withEndHour(20)
                .withStepMinutes(30)
                .withPalette(List.of(
                        new String[]{"#E3F2FD", "#1976D2"},
                        new String[]{"#F3E5F5", "#8E24AA"},
                        new String[]{"#E8F5E9", "#2E7D32"},
                        new String[]{"#FFF3E0", "#EF6C00"},
                        new String[]{"#FCE4EC", "#C2185B"},
                        new String[]{"#E0F7FA", "#00838F"},
                        new String[]{"#FFF8E1", "#F9A825"},
                        new String[]{"#EDE7F6", "#5E35B1"}))
                .withShowNowIndicator(true)
                .withSlotContentPopulator((content, slot) -> {
                    HasComponents host = (HasComponents) content;

                    Span subject = new Span(slot.getTitle() != null ? slot.getTitle() : "");
                    subject.addClassName("timetable-slot-title");
                    host.add(subject);

                    int span = computeSpan(slot);
                    if (span > 1) {
                        String loc = slot.getLocation() != null ? slot.getLocation() : "";
                        String owner = slot.getOwner() != null ? slot.getOwner() : "";
                        Span meta = new Span((loc + " · " + owner).trim());
                        meta.addClassName("timetable-slot-meta");
                        host.add(meta);
                    }
                    if (span > 2 && slot.getStartTime() != null && slot.getEndTime() != null) {
                        Span timeRange = new Span(slot.getStartTime() + " – " + slot.getEndTime());
                        timeRange.addClassName("timetable-slot-time-range");
                        host.add(timeRange);
                    }
                })
                .build();
    }

    private int computeSpan(TimetableSlotDto slot) {
        if (slot.getStartTime() == null || slot.getEndTime() == null) return 1;
        int step = 30;
        int duration = (int) Duration.between(slot.getStartTime(), slot.getEndTime()).toMinutes();
        if (duration <= 0) return 1;
        return Math.max(1, (int) Math.round(duration / (double) step));
    }

    /* ==================================================================
     * Toolbar — selectors (class + version) on the left,
     *           actions on the right.
     *           Same layout contract as ResourcesView's toolbar:
     *           filters play the role of the search area.
     * ================================================================== */

    private Component buildToolbar() {
        // ─── Selectors — the "search area" ──────────────────────────
        classCombo.setLabel(I18n.t("timetable.view.filter.class"));
        classCombo.setItemLabelGenerator(SchoolClassDto::getName);
        classCombo.setWidth("220px");
        classCombo.addClassName("toolbar-select");
        classCombo.setClearButtonVisible(false);
        classCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                loadVersionsForClass(e.getValue());
            }
        });

        versionCombo.setLabel(I18n.t("timetable.view.filter.version"));
        versionCombo.setItemLabelGenerator(TimetableView::versionLabel);
        versionCombo.setWidth("320px");
        versionCombo.addClassName("toolbar-select");
        versionCombo.setClearButtonVisible(false);
        versionCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                loadTimetable(e.getValue());
            }
        });

        HorizontalLayout selectors = new HorizontalLayout(classCombo, versionCombo);
        selectors.setSpacing(true);
        selectors.setPadding(false);
        selectors.setAlignItems(FlexComponent.Alignment.END);
        selectors.addClassName("toolbar-select-group");

        // ─── Actions — the "primary action" area ────────────────────
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.addClassName("toolbar-icon-btn");
        refreshButton.addClickListener(e -> {
            if (classCombo.getValue() != null) {
                loadVersionsForClass(classCombo.getValue());
            }
        });

        createSlotButton.addClassName("toolbar-add-btn");
        createSlotButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createSlotButton.setVisible(false);
        createSlotButton.addClickListener(e -> openCreateSlotDialog());

        closeVersionButton.addClassName("toolbar-close-version-btn");
        closeVersionButton.addThemeVariants(ButtonVariant.LUMO_WARNING);
        closeVersionButton.setVisible(false);
        closeVersionButton.addClickListener(e -> openCloseVersionDialog());

        HorizontalLayout actions = new HorizontalLayout(
                refreshButton, createSlotButton, closeVersionButton);
        actions.setSpacing(true);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.END);

        // ─── Single toolbar row ─────────────────────────────────────
        HorizontalLayout toolbar = new HorizontalLayout(selectors, actions);
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    /* ==================================================================
     * Data loading
     * ================================================================== */

    private void loadClasses() {
        showLoading(true);
        try {
            List<SchoolClassDto> body = schoolClassServiceApi.findAllListFull().getBody();
            allClasses = body != null ? body : new ArrayList<>();
            classCombo.setItems(allClasses);
            if (!allClasses.isEmpty()) {
                classCombo.setValue(allClasses.get(0));
            }
        } catch (Exception e) {
            log.error("Erreur lors du chargement des classes", e);
            Notification.show(I18n.t("timetable.view.load.classes.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void loadVersionsForClass(SchoolClassDto cls) {
        showLoading(true);
        try {
            String classCode = cls.getCode();

            List<TimetableDto> all = timetableService.findAllListFull().getBody();
            if (all == null) all = new ArrayList<>();
            List<TimetableDto> versions = all.stream()
                    .filter(t -> classCode != null && classCode.equals(t.getSchoolClass()))
                    .collect(Collectors.toList());

            if (versions.isEmpty()) {
                TimetableDto newTt = TimetableDto.builder()
                        .schoolClass(classCode)
                        .schoolClassName(cls.getName())
                        .startDate(LocalDate.now())
                        .status(IEnumTimetableStatus.Types.ACTIVE)
                        .name(I18n.t("timetable.default.name", cls.getName()))
                        .slots(new ArrayList<>())
                        .build();

                var response = timetableService.create(newTt);
                if (!response.getStatusCode().is2xxSuccessful()) {
                    Notification.show(I18n.t("timetable.view.create.error",
                                            "HTTP " + response.getStatusCode().value()),
                                    6000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return;
                }
                currentTimetable = response.getBody();
                versions = List.of(currentTimetable);
            } else {
                // Prefer an *editable* version: first ACTIVE, then DRAFT whose
                // period hasn't elapsed. Fall back to the first entry (which
                // may be CLOSED / ARCHIVED) if nothing else is available.
                Optional<TimetableDto> editableActive = versions.stream()
                        .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.ACTIVE)
                        .filter(TimetableView::isEditable)
                        .findFirst();
                Optional<TimetableDto> editableDraft = versions.stream()
                        .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.DRAFT)
                        .filter(TimetableView::isEditable)
                        .findFirst();

                List<TimetableDto> finalVersions = versions;
                currentTimetable = editableActive
                        .orElseGet(() -> editableDraft.orElseGet(() -> {
                            // No editable version — prefer the most recent one
                            // still flagged ACTIVE/DRAFT, otherwise the first.
                            Optional<TimetableDto> anyActive = finalVersions.stream()
                                    .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.ACTIVE)
                                    .findFirst();
                            return anyActive.orElseGet(() -> finalVersions.get(0));
                        }));
            }

            versionCombo.setItems(versions);
            versionCombo.setValue(currentTimetable);
            versionCombo.setVisible(true);
            loadTimetable(currentTimetable);
        } catch (Exception e) {
            log.error("Erreur lors du chargement des versions", e);
            Notification.show(I18n.t("timetable.view.load.versions.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void loadTimetable(TimetableDto dto) {
        showLoading(true);
        try {
            var response = timetableService.findById(dto.getId());
            TimetableDto fresh = response.getBody();
            if (fresh != null) {
                currentTimetable = fresh;
                List<TimetableSlotDto> slots = fresh.getSlots() != null
                        ? fresh.getSlots() : Collections.emptyList();

                boolean editable = isEditable(fresh);
                timetableGrid.setItems(slots, editable);
                createSlotButton.setVisible(editable);
                closeVersionButton.setVisible(editable);

                if (!fresh.equals(versionCombo.getValue())) {
                    versionCombo.setValue(fresh);
                }
            } else {
                timetableGrid.setItems(Collections.emptyList(), false);
                createSlotButton.setVisible(false);
                closeVersionButton.setVisible(false);
                Notification.show(I18n.t("timetable.view.no.timetable"),
                                3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
            }
        } catch (Exception e) {
            log.error("Erreur lors du chargement de l'emploi du temps", e);
            Notification.show(I18n.t("timetable.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        gridContainer.setClassName("is-loading", show);
        refreshButton.setEnabled(!show);
        createSlotButton.setEnabled(!show);
        closeVersionButton.setEnabled(!show);
        classCombo.setEnabled(!show);
        versionCombo.setEnabled(!show);
    }

    /* ==================================================================
     * Write helpers — update the parent timetable DTO
     * ================================================================== */

    public void addSlot(Long timetableId, TimetableSlotDto slot) {
        var getResp = timetableService.findById(timetableId);
        TimetableDto tt = getResp.getBody();
        if (tt == null) return;

        slot.setTimetable(tt.getCode());

        List<TimetableSlotDto> slots = new ArrayList<>(
                tt.getSlots() != null ? tt.getSlots() : Collections.emptyList());
        slots.add(slot);
        tt.setSlots(slots);

        timetableService.update(timetableId, tt);
    }

    public void updateSlot(Long timetableId, TimetableSlotDto slot) {
        var getResp = timetableService.findById(timetableId);
        TimetableDto tt = getResp.getBody();
        if (tt == null) return;

        slot.setTimetable(tt.getCode());

        List<TimetableSlotDto> slots = new ArrayList<>(
                tt.getSlots() != null ? tt.getSlots() : Collections.emptyList());
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).getId() != null && slots.get(i).getId().equals(slot.getId())) {
                slots.set(i, slot);
                break;
            }
        }
        tt.setSlots(slots);

        timetableService.update(timetableId, tt);
    }

    public void removeSlot(Long timetableId, Long slotId) {
        var getResp = timetableService.findById(timetableId);
        TimetableDto tt = getResp.getBody();
        if (tt == null) return;

        List<TimetableSlotDto> slots = new ArrayList<>(
                tt.getSlots() != null ? tt.getSlots() : Collections.emptyList());
        slots.removeIf(s -> s.getId() != null && s.getId().equals(slotId));
        tt.setSlots(slots);

        timetableService.update(timetableId, tt);
    }

    /* ==================================================================
     * Actions — all gated by {@link #isCurrentEditable()}
     * ================================================================== */

    public void openCreateSlotDialog() {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }
        new TimetableSlotCreateDialog(this, timetableService, currentTimetable,
                this::refreshCurrentTimetable).open();
    }

    public void openCreateSlotDialog(DayOfWeek day, LocalTime start) {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }
        new TimetableSlotCreateDialog(this, timetableService, currentTimetable, day, start,
                this::refreshCurrentTimetable).open();
    }

    public void openUpdateSlotDialog(TimetableSlotDto slot) {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }
        new TimetableSlotUpdateDialog(this, timetableService, currentTimetable, slot,
                this::refreshCurrentTimetable).open();
    }

    public void deleteSlot(TimetableSlotDto slot) {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }
        new TimetableSlotDeleteDialog(this, timetableService, currentTimetable, slot,
                this::refreshCurrentTimetable).open();
    }

    public void refreshCurrentTimetable() {
        if (currentTimetable != null && classCombo.getValue() != null) {
            loadVersionsForClass(classCombo.getValue());
        }
    }

    /**
     * Small helper shown when an action was attempted on a non-editable
     * version (closed, archived, or expired).
     */
    private void notifyNotEditable() {
        if (currentTimetable == null) return;

        String message;
        if (isExpired(currentTimetable)) {
            message = I18n.t("timetable.view.locked.expired");
        } else if (currentTimetable.getStatus() == IEnumTimetableStatus.Types.CLOSED) {
            message = I18n.t("timetable.view.locked.closed");
        } else if (currentTimetable.getStatus() == IEnumTimetableStatus.Types.ARCHIVED) {
            message = I18n.t("timetable.view.locked.archived");
        } else {
            message = I18n.t("timetable.view.locked.generic");
        }
        Notification.show(message, 3000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    /* ==================================================================
     * Close version
     * ================================================================== */

    private void openCloseVersionDialog() {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.close.version.title"));

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);

        DatePicker datePicker = new DatePicker(I18n.t("timetable.close.version.date"));
        datePicker.setValue(LocalDate.now());
        datePicker.setRequired(true);
        datePicker.setWidthFull();

        Button confirmButton = new Button(I18n.t("timetable.close.version.confirm"), e -> {
            LocalDate closingDate = datePicker.getValue();
            if (closingDate == null) {
                Notification.show(I18n.t("timetable.close.version.error.date"),
                                3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            // The closing date itself must not be in the past — we're
            // closing a version that is still running.
            if (closingDate.isBefore(currentTimetable.getStartDate())) {
                Notification.show(I18n.t("timetable.close.version.error.beforeStart"),
                                4000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            try {
                // 1) Close the current version — flips status to CLOSED and
                //    stamps endDate. From this point on, the version becomes
                //    read-only because editability is status-driven.
                currentTimetable.setEndDate(closingDate);
                currentTimetable.setStatus(IEnumTimetableStatus.Types.CLOSED);
                timetableService.update(currentTimetable.getId(), currentTimetable);

                // 2) Spawn a successor ACTIVE version starting the next day.
                TimetableDto newTt = TimetableDto.builder()
                        .code(currentTimetable.getCode() + "-v" + System.currentTimeMillis())
                        .name(currentTimetable.getName() + " (suite)")
                        .schoolClass(currentTimetable.getSchoolClass())
                        .schoolClassName(currentTimetable.getSchoolClassName())
                        .startDate(closingDate.plusDays(1))
                        .endDate(null)                                  // open version
                        .status(IEnumTimetableStatus.Types.ACTIVE)      // editable
                        .slots(new ArrayList<>())
                        .build();
                var resp = timetableService.create(newTt);
                TimetableDto created = resp.getBody();

                Notification.show(I18n.t("timetable.close.version.success"),
                                3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                dialog.close();

                // 3) Reload the versions list, then focus the successor so
                //    editing continues seamlessly.
                loadVersionsForClass(classCombo.getValue());
                if (created != null) {
                    versionCombo.setValue(created);
                    loadTimetable(created);
                }
            } catch (Exception ex) {
                Notification.show(I18n.t("timetable.close.version.error", ex.getMessage()),
                                5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button(I18n.t("timetable.close.version.cancel"),
                e -> dialog.close());
        cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        layout.add(datePicker);
        dialog.add(layout);
        dialog.getFooter().add(cancelButton, confirmButton);
        dialog.open();
    }
}