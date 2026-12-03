package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.*;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.time.WeeklyTableGrid;
import eu.isygoit.ui.common.time.WeeklyTableGridConfig;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.dialog.*;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogTabs;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.util.UriUtils;

import com.vaadin.flow.component.contextmenu.ContextMenu;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Emplois du temps.
 *
 * <p>Dedicated planning workspace with a timetable-specific panel and toolbar:
 * <ul>
 *     <li>{@code administration-header} → titre + sous-titre</li>
 *     <li>{@code timetable-panel} → conteneur dédié à la grille et sa toolbar</li>
 *     <li>{@code timetable-toolbar} → sélecteurs (année scolaire +
 *         classe + version) à gauche, actions à droite — même disposition
 *         que le champ de recherche de {@code ResourcesView}</li>
 *     <li>{@code panel__loading} → barre de chargement partagée</li>
 *     <li>Aucun padding / spacing Vaadin — mise en page via le CSS partagé</li>
 * </ul>
 *
 * <p><b>Cascade des filtres.</b>
 * <ol>
 *     <li>Sélection d'une <b>année scolaire</b> → la liste des classes est
 *         restreinte à celles rattachées à cette année.</li>
 *     <li>Sélection d'une <b>classe</b> → la liste des versions d'emploi du
 *         temps est restreinte à celles de cette classe.</li>
 *     <li>Sélection d'une <b>version</b> → l'emploi du temps est chargé.</li>
 * </ol>
 *
 * <p><b>Cycle de vie d'une version.</b>
 * <pre>
 *   DRAFT  --(Publier)-->  ACTIVE  --(Clôturer)-->  CLOSED
 *                                                        │
 *                                                        └──>  ARCHIVED (hors UI)
 * </pre>
 * <ul>
 *     <li><b>Publier</b> : visible <em>uniquement</em> sur une version
 *         {@code DRAFT}. Bascule le statut en {@code ACTIVE} et sauvegarde.</li>
 *     <li><b>Clôturer</b> : visible <em>uniquement</em> sur une version
 *         {@code ACTIVE} dont la période n'est pas terminée. Un brouillon
 *         doit d'abord être publié avant de pouvoir être clôturé.</li>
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
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/timetables", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TimetableView extends ManagementVerticalView implements HasDynamicTitle {

    private final TimeTableServiceApi timetableService;
    private final SchoolClassServiceApi schoolClassServiceApi;
    private final SchoolYearServiceApi schoolYearServiceApi;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div gridContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final ComboBox<SchoolYearMinDto> schoolYearCombo = new ComboBox<>();
    private final ComboBox<SchoolClassMinDto> classCombo = new ComboBox<>();
    private final ComboBox<TimetableMinDto> versionCombo = new ComboBox<>();
    private final Button createSlotButton = new Button(
            I18n.t("timetable.view.create.slot"), new Icon(VaadinIcon.PLUS));
    private final Button publishButton = new Button(
            I18n.t("timetable.view.publish"), new Icon(VaadinIcon.CHECK_CIRCLE));
    private final Button closeVersionButton = new Button(
            I18n.t("timetable.view.close.version"), new Icon(VaadinIcon.ARCHIVE));
    private final Button requestReplacementButton = new Button(
            I18n.t("timetable.replacement.request.button"), new Icon(VaadinIcon.EXCHANGE));
    private final Button reviewReplacementsButton = new Button(
            I18n.t("timetable.replacement.review.button"), new Icon(VaadinIcon.CLIPBOARD_CHECK));
    private final Button publicationHistoryButton = new Button(
            I18n.t("timetable.view.publication.history"), new Icon(VaadinIcon.CLOCK));
    private final Button reoptimizeButton = new Button(
            I18n.t("timetable.view.reoptimize"), new Icon(VaadinIcon.REFRESH));
    private final Button configureTimeTableButton = new Button(
            I18n.t("timetable.configuration.open"), new Icon(VaadinIcon.COG));
    private final Div summaryBar = new Div();
    private final Span gridHeading = new Span(I18n.t("timetable.view.grid.heading"));
    private final Span headingChip = new Span(I18n.t("timetable.view.grid.chip"));
    private final Div sidePanel = new Div();
    private final Div summaryCard = new Div();
    private final Span headerStatusBadge = new Span();
    private final Span publishedAtLabel = new Span();
    private final Span pendingBadge = new Span();
    private final Button refreshButton = new Button(
            I18n.t("timetable.view.refresh"), new Icon(VaadinIcon.REFRESH));
    private final Button printButton = new Button(
            I18n.t("timetable.view.print"), new Icon(VaadinIcon.PRINT));
    private final Button downloadButton = new Button(
            I18n.t("timetable.view.download"), new Icon(VaadinIcon.DOWNLOAD));
    private final Button newVersionButton = new Button(
            I18n.t("timetable.view.new.version"), new Icon(VaadinIcon.PLUS));
    private int pendingReplacements;
    private Instant lastPublishedAt;
    private static final DateTimeFormatter PUBLISHED_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());
    private final Button previousVersionButton = new Button(new Icon(VaadinIcon.ANGLE_LEFT));
    private final Button nextVersionButton = new Button(new Icon(VaadinIcon.ANGLE_RIGHT));
    private final HorizontalLayout primaryActionsBar = new HorizontalLayout();
    // ─── State ─────────────────────────────────────────────────────
    private WeeklyTableGrid<TimetableSlotDto> timetableGrid;
    private TimetableAgendaView agendaView;
    private TimetableDto currentTimetable;
    private List<SchoolYearMinDto> allSchoolYears = new ArrayList<>();
    private final FloatingRefreshButton refreshFab = new FloatingRefreshButton(this::reloadFromFilters);
    private List<SchoolClassMinDto> allClasses = new ArrayList<>();
    private String requestedSchoolYear;
    @Autowired
    public TimetableView(TimeTableServiceApi timetableService,
                         SchoolClassServiceApi schoolClassServiceApi,
                         SchoolYearServiceApi schoolYearServiceApi) {
        this.timetableService = timetableService;
        this.schoolClassServiceApi = schoolClassServiceApi;
        this.schoolYearServiceApi = schoolYearServiceApi;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("timetable-view");

        // ─── Header — identique à ResourcesView ─────────────────────
        PageHeader headerBlock = new PageHeader("timetable.view.title", "timetable.view.subtitle");
        headerStatusBadge.addClassName("timetable-header-status");
        headerStatusBadge.setVisible(false);
        headerBlock.add(headerStatusBadge);
        add(headerBlock);

        // ─── 1. Context card: year / class / version + secondary actions
        VerticalLayout filtersCard = new VerticalLayout();
        filtersCard.setPadding(false);
        filtersCard.setSpacing(false);
        filtersCard.setWidthFull();
        filtersCard.addClassNames("timetable-panel", "timetable-filters-card");
        filtersCard.add(buildToolbar());

        // ─── 2. KPI tiles (status/period, sessions, hours, teachers, rooms)
        summaryBar.addClassName("timetable-summary");
        summaryBar.getElement().setAttribute("role", "status");
        summaryBar.getElement().setAttribute("aria-live", "polite");
        summaryBar.setVisible(false);

        // ─── 3. Schedule card: heading + primary actions + grid ─────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassNames("timetable-panel", "timetable-schedule-card");

        Icon headingIcon = VaadinIcon.CALENDAR.create();
        headingIcon.addClassName("timetable-schedule-card__icon");
        gridHeading.addClassName("timetable-schedule-card__title");
        publishedAtLabel.addClassName("timetable-schedule-card__published");
        publishedAtLabel.setVisible(false);
        Div headingGroup = new Div(headingIcon, gridHeading, headingChip, publishedAtLabel);
        headingGroup.addClassName("timetable-schedule-card__heading");
        headingChip.addClassName("timetable-schedule-card__chip");
        Div gridHeader = new Div(headingGroup, primaryActionsBar);
        gridHeader.addClassName("timetable-schedule-card__header");
        panel.add(gridHeader);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        // ─── Grid content ───────────────────────────────────────────
        timetableGrid = new WeeklyTableGrid<>(buildConfig());
        timetableGrid.setWidthFull();
        timetableGrid.getElement().setAttribute("tabindex", "0");
        timetableGrid.getElement().setAttribute("role", "region");
        timetableGrid.getElement().setAttribute("aria-label", I18n.t("timetable.view.title"));

        gridContainer.setWidthFull();
        gridContainer.addClassName("timetable-grid-container");
        agendaView = new TimetableAgendaView(
                buildConfig().getDaysOfWeek(),
                PilotUiPalette.calendarEventPalette(),
                this::openUpdateSlotDialog,
                this::deleteSlot,
                this::openCreateSlotForDay);
        gridContainer.add(timetableGrid, agendaView);

        // Body: grid on the start side, version info side panel on the end side.
        sidePanel.addClassName("timetable-side-panel");
        sidePanel.setVisible(false);
        Div body = new Div(gridContainer, sidePanel);
        body.addClassName("timetable-schedule-card__body");
        panel.add(body);

        // ─── 4. Summary strip (below the schedule) ──────────────────
        Span summaryTitle = new Span(I18n.t("timetable.view.summary.title"));
        summaryTitle.addClassName("timetable-summary-card__title");
        summaryCard.add(summaryTitle, summaryBar);
        summaryCard.addClassNames("timetable-panel", "timetable-summary-card");
        summaryCard.setVisible(false);
        summaryBar.setVisible(true);

        add(filtersCard, panel, summaryCard, refreshFab);

    }

    private static boolean isEditable(TimetableMinDto tt) {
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

    /**
     * True when the version's period has already elapsed (past endDate).
     */
    private static boolean isExpired(TimetableMinDto tt) {
        return tt != null
                && tt.getEndDate() != null
                && tt.getEndDate().isBefore(LocalDate.now());
    }

    /**
     * Human-readable label for the version combo.
     * Includes an "expiré" marker for ACTIVE / DRAFT versions whose period
     * has ended but whose status has not yet been flipped to CLOSED.
     */
    private static String versionLabel(TimetableMinDto tt) {
        String start = tt.getStartDate() != null
                ? BidiLtr.wrap(LocaleAwareDateFormat.format(tt.getStartDate()))
                : "-";
        String range = start
                + (tt.getEndDate() != null
                ? " → " + BidiLtr.wrap(LocaleAwareDateFormat.format(tt.getEndDate()))
                : " (" + I18n.t("timetable.version.period.ongoing") + ")");
        IEnumTimetableStatus.Types status = tt.getStatus();
        if (status == null) return range;

        String suffix = switch (status) {
            case ACTIVE -> "  ✅ " + I18n.t("timetable.version.status.ACTIVE");
            case DRAFT -> "  ✎ " + I18n.t("timetable.version.status.DRAFT");
            case CLOSED -> "  🔒 " + I18n.t("timetable.version.status.CLOSED");
            case ARCHIVED -> "  📦 " + I18n.t("timetable.version.status.ARCHIVED");
        };

        // ACTIVE / DRAFT whose window has elapsed → flag it visually.
        if ((status == IEnumTimetableStatus.Types.ACTIVE
                || status == IEnumTimetableStatus.Types.DRAFT)
                && tt.getEndDate() != null
                && tt.getEndDate().isBefore(LocalDate.now())) {
            suffix = "  ⚠ " + I18n.t("timetable.version.status.EXPIRED");
        }

        return range + suffix;
    }

    private static String count(Object value) {
        return value instanceof Number number ? Long.toString(number.longValue()) : "0";
    }

    /**
     * True when the currently loaded version may be modified.
     */
    private boolean isCurrentEditable() {
        return isEditable(currentTimetable);
    }

    /**
     * True when the currently loaded version may be <b>published</b> —
     * i.e. it is still a {@code DRAFT} and its period hasn't elapsed.
     */
    private boolean isCurrentPublishable() {
        return currentTimetable != null
                && currentTimetable.getStatus() == IEnumTimetableStatus.Types.DRAFT
                && isEditable(currentTimetable);
    }

    /**
     * True when the currently loaded version may be <b>closed</b>.
     * <p>Only an {@code ACTIVE} version whose period hasn't elapsed may be
     * closed. A {@code DRAFT} must first be published.
     */
    private boolean isCurrentClosable() {
        return currentTimetable != null
                && currentTimetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE
                && isEditable(currentTimetable);
    }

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
                .withDayLabelExtractor(day -> I18n.t("timetable.day." + day.name()))
                .withIsTodayPredicate(day -> day == LocalDate.now().getDayOfWeek())
                .withStartHour(7)
                .withEndHour(20)
                .withStepMinutes(5)
                .withPalette(PilotUiPalette.calendarEventPalette())
                .withShowNowIndicator(true)
                .withSlotContentPopulator((content, slot) -> {
                    HasComponents host = (HasComponents) content;

                    Span subject = new Span(slot.getTitle() != null ? slot.getTitle() : "");
                    subject.addClassName("timetable-slot-title");
                    host.add(subject);

                    if (slot.getWeekPattern() != null && !"DEFAULT".equalsIgnoreCase(slot.getWeekPattern())) {
                        Span weekPattern = new Span(I18n.t(
                                "timetable.planning.profile.weekPattern." + slot.getWeekPattern()));
                        weekPattern.addClassName("timetable-slot-meta");
                        host.add(weekPattern);
                    }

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
     * Editability — status AND period.
     *
     * A version is editable iff:
     *   1) status ∈ { ACTIVE, DRAFT }               (not CLOSED / ARCHIVED)
     *   2) endDate == null  OR  endDate >= today    (period not ended)
     *
     * Rationale: even an ACTIVE/DRAFT version becomes frozen once its
     * period has elapsed. We never modify a timetable whose window has
     * already passed.
     * ================================================================== */

    private Component buildToolbar() {
        // ─── School year selector ───────────────────────────────────
        schoolYearCombo.setLabel(I18n.t("timetable.view.filter.schoolYear"));
        schoolYearCombo.setItemLabelGenerator(sy -> {
            String label = sy.getName() != null ? sy.getName() : sy.getCode();
            if (sy.getStatus() == IEnumSchoolYearStatus.Type.OPEN) label += "  ✅";
            return label;
        });
        schoolYearCombo.addClassName("toolbar-select");
        schoolYearCombo.addClassName("timetable-toolbar__filter");
        schoolYearCombo.setClearButtonVisible(false);
        schoolYearCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                onSchoolYearChanged(e.getValue());
            }
        });

        // ─── Class selector — filtered by school year ───────────────
        classCombo.setLabel(I18n.t("timetable.view.filter.class"));
        classCombo.setItemLabelGenerator(SchoolClassMinDto::getName);
        classCombo.addClassName("toolbar-select");
        classCombo.addClassName("timetable-toolbar__filter");
        classCombo.setClearButtonVisible(false);
        classCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                loadVersionsForClass(e.getValue());
            }
        });

        // ─── Version selector — filtered by class ───────────────────
        versionCombo.setLabel(I18n.t("timetable.view.filter.version"));
        versionCombo.setItemLabelGenerator(TimetableView::versionLabel);
        versionCombo.addClassName("toolbar-select");
        versionCombo.addClassName("timetable-toolbar__filter");
        versionCombo.setClearButtonVisible(false);
        versionCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                loadTimetable(e.getValue());
            }
        });

        previousVersionButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextVersionButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        previousVersionButton.addClassNames("timetable-toolbar__nav-btn");
        nextVersionButton.addClassNames("timetable-toolbar__nav-btn");
        previousVersionButton.setTooltipText(I18n.t("timetable.view.nav.previous"));
        nextVersionButton.setTooltipText(I18n.t("timetable.view.nav.next"));
        previousVersionButton.getElement().setAttribute("aria-label", I18n.t("timetable.view.nav.previous"));
        nextVersionButton.getElement().setAttribute("aria-label", I18n.t("timetable.view.nav.next"));
        previousVersionButton.addClickListener(e -> shiftVersion(-1));
        nextVersionButton.addClickListener(e -> shiftVersion(1));

        refreshButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        refreshButton.addClassName("timetable-toolbar__refresh-btn");
        refreshButton.addClickListener(e -> reloadFromFilters());

        HorizontalLayout selectors = new HorizontalLayout(
                schoolYearCombo, classCombo, versionCombo, previousVersionButton, refreshButton,
                nextVersionButton);
        selectors.setSpacing(true);
        selectors.setPadding(false);
        selectors.setAlignItems(FlexComponent.Alignment.END);
        selectors.addClassName("toolbar-select-group");
        selectors.addClassName("timetable-toolbar__filters");

        // ─── Actions — the "primary action" area ────────────────────
        createSlotButton.addClassName("toolbar-add-btn");
        createSlotButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createSlotButton.setVisible(false);
        createSlotButton.addClickListener(e -> openCreateSlotDialog());

        // Publish button — visible only while the version is DRAFT.
        publishButton.addClassName("toolbar-publish-btn");
        publishButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        publishButton.setVisible(false);
        publishButton.addClickListener(e -> publishCurrentVersion());

        closeVersionButton.addClassName("toolbar-close-version-btn");
        closeVersionButton.addThemeVariants(ButtonVariant.LUMO_WARNING);
        closeVersionButton.setVisible(false);
        closeVersionButton.addClickListener(e -> openCloseVersionDialog());

        requestReplacementButton.setVisible(false);
        requestReplacementButton.addClickListener(e -> openReplacementRequestDialog());

        reviewReplacementsButton.setVisible(false);
        reviewReplacementsButton.addClickListener(e -> openReplacementReviewDialog());

        publicationHistoryButton.setVisible(false);
        publicationHistoryButton.addClickListener(event -> openPublicationHistoryDialog());

        reoptimizeButton.setVisible(false);
        reoptimizeButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        reoptimizeButton.addClickListener(event -> reoptimizeCurrentTimetable());

        configureTimeTableButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        configureTimeTableButton.addClickListener(event -> {
            SchoolYearMinDto selectedYear = schoolYearCombo.getValue();
            if (selectedYear == null || selectedYear.getCode() == null) {
                AppNotifications.error(I18n.t("timetable.configuration.selectSchoolYear"));
                return;
            }
            String year = UriUtils.encodeQueryParam(selectedYear.getCode(), StandardCharsets.UTF_8);
            getUI().ifPresent(ui -> ui.navigate("edyra-pilot/timetable-configuration?schoolYear=" + year));
        });

        // Secondary actions: quieter styling, text collapses to icon-only on
        // narrow screens (see SCSS) — tooltip + aria-label keep them accessible.
        for (Button secondary : List.of(requestReplacementButton, reviewReplacementsButton,
                publicationHistoryButton, reoptimizeButton, configureTimeTableButton)) {
            secondary.addClassName("timetable-toolbar__secondary-btn");
            if (secondary != reoptimizeButton && secondary != configureTimeTableButton) {
                secondary.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            }
            secondary.setTooltipText(secondary.getText());
            secondary.getElement().setAttribute("aria-label", secondary.getText());
        }

        // Primary actions live in the schedule card header (next to the grid
        // they act on); the context card only keeps filters + secondary actions.
        primaryActionsBar.setSpacing(false);
        primaryActionsBar.setPadding(false);
        printButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        printButton.addClickListener(e -> openPrintPreview());
        downloadButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        downloadButton.setVisible(false);
        downloadButton.setSuffixComponent(VaadinIcon.ANGLE_DOWN.create());
        ContextMenu downloadMenu = new ContextMenu(downloadButton);
        downloadMenu.setOpenOnClick(true);
        downloadMenu.addItem(I18n.t("timetable.view.download.pdf"), e -> downloadAs(true));
        downloadMenu.addItem(I18n.t("timetable.view.download.csv"), e -> downloadAs(false));

        newVersionButton.addClickListener(e -> confirmCreateVersion());

        pendingBadge.addClassName("timetable-toolbar__badge");
        pendingBadge.setVisible(false);
        reviewReplacementsButton.setSuffixComponent(pendingBadge);

        primaryActionsBar.add(createSlotButton, publishButton, closeVersionButton,
                printButton, downloadButton);
        primaryActionsBar.addClassName("timetable-toolbar__primary-actions");

        HorizontalLayout secondaryActions = new HorizontalLayout(
                requestReplacementButton, reviewReplacementsButton, publicationHistoryButton,
                reoptimizeButton, configureTimeTableButton);
        secondaryActions.setSpacing(false);
        secondaryActions.setPadding(false);
        secondaryActions.addClassName("timetable-toolbar__secondary-actions");

        HorizontalLayout actions = new HorizontalLayout(secondaryActions);
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.END);
        actions.addClassName("timetable-toolbar__actions");

        // ─── Single toolbar row ─────────────────────────────────────
        HorizontalLayout toolbar = new HorizontalLayout(selectors, actions);
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("timetable-toolbar");
        return toolbar;
    }

    private void loadSchoolYears() {
        showLoading(true);
        try {
            List<SchoolYearMinDto> years = schoolYearServiceApi.findAllList().getBody();

            // ✅ Always copy into a mutable list — REST responses are often immutable.
            allSchoolYears = years != null ? new ArrayList<>(years) : new ArrayList<>();

            // Newest first — the most recent school year is the usual target.
            allSchoolYears.sort(Comparator
                    .comparing(SchoolYearMinDto::getStartDate,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .reversed());

            schoolYearCombo.setItems(allSchoolYears);

            if (!allSchoolYears.isEmpty()) {
                SchoolYearMinDto defaultYear = allSchoolYears.stream()
                        .filter(sy -> requestedSchoolYear != null
                                && requestedSchoolYear.equals(sy.getCode()))
                        .findFirst()
                        .orElseGet(() -> allSchoolYears.stream()
                                .filter(sy -> sy.getStatus() == IEnumSchoolYearStatus.Type.OPEN)
                                .findFirst()
                                .orElse(allSchoolYears.get(0)));
                schoolYearCombo.setValue(defaultYear);
            }
        } catch (Exception e) {
            log.error("Erreur lors du chargement des années scolaires", e);
            AppNotifications.error(I18n.t("timetable.view.load.schoolYears.error", e.getMessage()));
        } finally {
            showLoading(false);
        }
    }

    /**
     * Rebuilds the class list for the selected school year and — if classes
     * exist — auto-selects the first one so the version list loads immediately.
     */
    private void onSchoolYearChanged(SchoolYearMinDto schoolYear) {
        showLoading(true);
        try {
            // Reset downstream state.
            currentTimetable = null;
            updateSummary();
            classCombo.clear();
            versionCombo.clear();
            versionCombo.setVisible(false);
            setGridItems(Collections.emptyList(), false);
            createSlotButton.setVisible(false);
            publishButton.setVisible(false);
            closeVersionButton.setVisible(false);
            requestReplacementButton.setVisible(false);
            reviewReplacementsButton.setVisible(false);

            // Reload the full class list once and filter by the selected year code.
            List<SchoolClassMinDto> body = schoolClassServiceApi.findAllList().getBody();
            allClasses = body != null ? body : new ArrayList<>();

            String yearCode = schoolYear.getCode();
            List<SchoolClassMinDto> classesForYear = allClasses.stream()
                    .filter(c -> yearCode != null && yearCode.equals(c.getSchoolYear()))
                    .sorted(Comparator.comparing(SchoolClassMinDto::getName,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList());

            classCombo.setItems(classesForYear);

            if (classesForYear.isEmpty()) {
                AppNotifications.warning(I18n.t("timetable.view.no.classes.forYear",
                        schoolYear.getName() != null ? schoolYear.getName() : schoolYear.getCode()));
                return;
            }

            classCombo.setValue(classesForYear.get(0)); // triggers loadVersionsForClass
        } catch (Exception e) {
            log.error("Erreur lors du filtrage des classes par année scolaire", e);
            Notification.show(I18n.t("timetable.view.load.classes.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void loadVersionsForClass(SchoolClassMinDto cls) {
        showLoading(true);
        try {
            String classCode = cls.getCode();

            List<TimetableMinDto> all = timetableService.findAllList().getBody();
            if (all == null) all = new ArrayList<>();
            List<TimetableMinDto> versions = all.stream()
                    .filter(t -> classCode != null && classCode.equals(t.getSchoolClass()))
                    .collect(Collectors.toList());

            TimetableMinDto selectedVersion;
            if (versions.isEmpty()) {
                // Create an initial DRAFT version seeded on the class's school year.
                // The author prepares the timetable and then explicitly publishes it.
                LocalDate start = LocalDate.now();
                SchoolYearMinDto year = allSchoolYears.stream()
                        .filter(sy -> sy.getCode() != null
                                && sy.getCode().equals(cls.getSchoolYear()))
                        .findFirst().orElse(null);
                if (year != null && year.getStartDate() != null
                        && year.getStartDate().isAfter(start)) {
                    start = year.getStartDate();
                }

                TimetableDto newTt = TimetableDto.builder()
                        .schoolClass(classCode)
                        .schoolClassName(cls.getName())
                        .startDate(start)
                        .status(IEnumTimetableStatus.Types.DRAFT)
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
                selectedVersion = currentTimetable;
            } else {
                // Prefer an *editable* version: first ACTIVE, then DRAFT whose
                // period hasn't elapsed. Fall back to the first entry (which
                // may be CLOSED / ARCHIVED) if nothing else is available.
                Optional<TimetableMinDto> editableActive = versions.stream()
                        .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.ACTIVE)
                        .filter(TimetableView::isEditable)
                        .findFirst();
                Optional<TimetableMinDto> editableDraft = versions.stream()
                        .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.DRAFT)
                        .filter(TimetableView::isEditable)
                        .findFirst();

                List<TimetableMinDto> finalVersions = versions;
                selectedVersion = editableActive
                        .orElseGet(() -> editableDraft.orElseGet(() -> {
                            // No editable version — prefer the most recent one
                            // still flagged ACTIVE/DRAFT, otherwise the first.
                            Optional<TimetableMinDto> anyActive = finalVersions.stream()
                                    .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.ACTIVE)
                                    .findFirst();
                            return anyActive.orElseGet(() -> finalVersions.get(0));
                        }));
            }

            versionCombo.setItems(versions);
            versionCombo.setValue(selectedVersion);
            versionCombo.setVisible(true);
            loadTimetable(selectedVersion);
        } catch (Exception e) {
            log.error("Erreur lors du chargement des versions", e);
            Notification.show(I18n.t("timetable.view.load.versions.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void loadTimetable(TimetableMinDto dto) {
        showLoading(true);
        try {
            var response = timetableService.findById(dto.getId());
            TimetableDto fresh = response.getBody();
            if (fresh != null) {
                currentTimetable = fresh;
                List<TimetableSlotDto> slots = fresh.getSlots() != null
                        ? fresh.getSlots() : Collections.emptyList();

                boolean editable = isEditable(fresh);
                setGridItems(slots, editable);

                // Button visibility — derived from the status/period rules.
                createSlotButton.setVisible(editable);
                publishButton.setVisible(isCurrentPublishable());
                closeVersionButton.setVisible(isCurrentClosable());
                requestReplacementButton.setVisible(isCurrentClosable());
                reviewReplacementsButton.setVisible(isCurrentClosable());
                publicationHistoryButton.setVisible(fresh.getSchoolClass() != null
                        && !fresh.getSchoolClass().isBlank());
                reoptimizeButton.setVisible(fresh.getPlanningRunId() != null
                        && fresh.getStatus() != IEnumTimetableStatus.Types.CLOSED
                        && fresh.getStatus() != IEnumTimetableStatus.Types.ARCHIVED);

                updateSummary();

                if (!fresh.equals(versionCombo.getValue())) {
                    versionCombo.setValue(fresh);
                }
            } else {
                currentTimetable = null;
                updateSummary();
                setGridItems(Collections.emptyList(), false);
                createSlotButton.setVisible(false);
                publishButton.setVisible(false);
                closeVersionButton.setVisible(false);
                requestReplacementButton.setVisible(false);
                reviewReplacementsButton.setVisible(false);
                publicationHistoryButton.setVisible(false);
                reoptimizeButton.setVisible(false);
                Notification.show(I18n.t("timetable.view.no.timetable"),
                                3000, Notification.Position.BOTTOM_END)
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

    /**
     * Rebuilds the at-a-glance summary strip (status, period, slot count,
     * read-only flag) shown between the toolbar and the grid.
     */
    private void updateSummary() {
        summaryBar.removeAll();
        sidePanel.removeAll();
        TimetableDto tt = currentTimetable;
        if (tt == null) {
            summaryCard.setVisible(false);
            sidePanel.setVisible(false);
            gridHeading.setText(I18n.t("timetable.view.grid.heading"));
            headerStatusBadge.setVisible(false);
            publishedAtLabel.setVisible(false);
            pendingBadge.setVisible(false);
            downloadButton.setVisible(false);
            return;
        }
        loadExtras(tt);

        // Header badge + published date + pending replacements badge.
        if (tt.getStatus() != null) {
            String key = isExpired(tt) ? "EXPIRED" : tt.getStatus().name();
            headerStatusBadge.setText(I18n.t("timetable.version.status." + key));
            headerStatusBadge.setClassName("timetable-header-status--" + key.toLowerCase(Locale.ROOT), true);
            headerStatusBadge.setVisible(true);
        }
        publishedAtLabel.setText(lastPublishedAt == null ? ""
                : I18n.t("timetable.view.published.at", PUBLISHED_FORMAT.format(lastPublishedAt)));
        publishedAtLabel.setVisible(lastPublishedAt != null);
        pendingBadge.setText(Integer.toString(pendingReplacements));
        pendingBadge.setVisible(pendingReplacements > 0);

        SchoolClassMinDto cls = classCombo.getValue();
        SchoolYearMinDto year = schoolYearCombo.getValue();
        String className = cls != null && cls.getName() != null ? cls.getName() : "";
        gridHeading.setText(className.isBlank()
                ? I18n.t("timetable.view.grid.heading")
                : I18n.t("timetable.view.grid.heading.class", className));

        // ── Side panel: version status card + information card ─────
        String start = tt.getStartDate() != null
                ? BidiLtr.wrap(LocaleAwareDateFormat.format(tt.getStartDate())) : "-";
        String end = tt.getEndDate() != null
                ? BidiLtr.wrap(LocaleAwareDateFormat.format(tt.getEndDate()))
                : I18n.t("timetable.version.period.ongoing");

        Div statusCard = sideCard(VaadinIcon.CHECK_CIRCLE, I18n.t("timetable.view.side.status"));
        if (tt.getStatus() != null) {
            String statusKey = isExpired(tt) ? "EXPIRED" : tt.getStatus().name();
            Span status = new Span(I18n.t("timetable.version.status." + statusKey));
            status.getElement().getThemeList().add("badge");
            status.addClassNames("timetable-summary__status",
                    "timetable-summary__status--" + statusKey.toLowerCase(Locale.ROOT));
            statusCard.add(status);
        }
        statusCard.add(sideRow(VaadinIcon.CALENDAR, start + " → " + end));
        if (!isEditable(tt)) {
            Span readOnly = new Span(new Icon(VaadinIcon.LOCK),
                    new Span(I18n.t("timetable.view.summary.readonly")));
            readOnly.addClassNames("timetable-summary__item", "timetable-summary__item--readonly");
            statusCard.add(readOnly);
        }

        Div infoCard = sideCard(VaadinIcon.INFO_CIRCLE, I18n.t("timetable.view.side.info"));
        if (!className.isBlank()) {
            infoCard.add(sideRow(VaadinIcon.ACADEMY_CAP,
                    I18n.t("timetable.view.filter.class") + " : " + className));
        }
        if (year != null) {
            infoCard.add(sideRow(VaadinIcon.CALENDAR_O,
                    I18n.t("timetable.view.filter.schoolYear") + " : "
                            + (year.getName() != null ? year.getName() : year.getCode())));
        }
        infoCard.add(sideRow(VaadinIcon.CODE,
                I18n.t("timetable.view.filter.version") + " : " + start));

        if (lastPublishedAt != null) {
            statusCard.add(sideRow(VaadinIcon.CLOCK, PUBLISHED_FORMAT.format(lastPublishedAt)));
        }

        Div quickCard = sideCard(VaadinIcon.FLASH, I18n.t("timetable.view.side.quick"));
        newVersionButton.addClassName("timetable-side-card__action");
        newVersionButton.setWidthFull();
        quickCard.add(newVersionButton);

        sidePanel.add(statusCard, infoCard, quickCard);
        sidePanel.setVisible(true);

        // ── Workload tiles, derived from the slots ──────────────────
        List<TimetableSlotDto> slots = tt.getSlots() != null ? tt.getSlots() : List.of();
        long minutes = slots.stream()
                .filter(s -> s.getStartTime() != null && s.getEndTime() != null
                        && s.getEndTime().isAfter(s.getStartTime()))
                .mapToLong(s -> Duration.between(s.getStartTime(), s.getEndTime()).toMinutes())
                .sum();
        String hours = minutes % 60 == 0
                ? Long.toString(minutes / 60)
                : String.format(Locale.ROOT, "%.1f", minutes / 60.0);
        long teachers = slots.stream().map(TimetableSlotDto::getOwner)
                .filter(o -> o != null && !o.isBlank()).distinct().count();
        long rooms = slots.stream().map(TimetableSlotDto::getLocation)
                .filter(l -> l != null && !l.isBlank()).distinct().count();

        int conflicts = countConflicts(slots);
        Div conflictTile = kpiTile(conflicts == 0 ? VaadinIcon.CHECK_CIRCLE : VaadinIcon.WARNING,
                I18n.t("timetable.view.kpi.conflicts"), Integer.toString(conflicts));
        conflictTile.addClassName(conflicts == 0 ? "timetable-kpi--ok" : "timetable-kpi--warn");
        Div pendingTile = kpiTile(VaadinIcon.EXCHANGE,
                I18n.t("timetable.view.kpi.pending"), Integer.toString(pendingReplacements));
        if (pendingReplacements > 0) pendingTile.addClassName("timetable-kpi--warn");

        summaryBar.add(
                kpiTile(VaadinIcon.TIME_FORWARD, I18n.t("timetable.view.kpi.sessions"),
                        Integer.toString(slots.size())),
                kpiTile(VaadinIcon.CLOCK, I18n.t("timetable.view.kpi.hours"), hours + " h"),
                kpiTile(VaadinIcon.USER, I18n.t("timetable.view.kpi.teachers"), Long.toString(teachers)),
                kpiTile(VaadinIcon.BUILDING, I18n.t("timetable.view.kpi.rooms"), Long.toString(rooms)),
                conflictTile, pendingTile);

        downloadButton.setVisible(true);
        summaryCard.setVisible(true);
    }

    private String currentTitle() {
        SchoolClassMinDto cls = classCombo.getValue();
        String className = cls != null && cls.getName() != null ? cls.getName() : "";
        return className.isBlank()
                ? I18n.t("timetable.view.grid.heading")
                : I18n.t("timetable.view.grid.heading.class", className);
    }

    private byte[] buildPdfBytes(TimetableDto tt) throws Exception {
        SchoolYearMinDto year = schoolYearCombo.getValue();
        String start = tt.getStartDate() != null ? LocaleAwareDateFormat.format(tt.getStartDate()) : "-";
        String end = tt.getEndDate() != null ? LocaleAwareDateFormat.format(tt.getEndDate())
                : I18n.t("timetable.version.period.ongoing");
        String subtitle = (year != null ? (year.getName() != null ? year.getName() : year.getCode()) + "  |  " : "")
                + start + " → " + end;
        return TimetablePdf.build(currentTitle(), subtitle,
                tt.getSlots() != null ? tt.getSlots() : List.of());
    }

    /** Builds the timetable PDF and shows it in a viewer dialog with a print button. */
    private void openPrintPreview() {
        TimetableDto tt = currentTimetable;
        if (tt == null) return;
        try {
            new TimetablePdfDialog(currentTitle(), buildPdfBytes(tt)).open();
        } catch (Exception ex) {
            log.error("Erreur lors de la génération du PDF de l'emploi du temps", ex);
            AppNotifications.error(I18n.t("timetable.pdf.error", ex.getMessage()));
        }
    }

    /** Downloads the current timetable as PDF or CSV (client-side blob download). */
    private void downloadAs(boolean pdf) {
        TimetableDto tt = currentTimetable;
        if (tt == null) return;
        try {
            byte[] bytes;
            String mime;
            if (pdf) {
                bytes = buildPdfBytes(tt);
                mime = "application/pdf";
            } else {
                StringBuilder csv = new StringBuilder("﻿day;start;end;title;owner;location\n");
                List<TimetableSlotDto> slots = tt.getSlots() != null ? tt.getSlots() : List.of();
                for (TimetableSlotDto s : slots) {
                    csv.append(csvCell(s.getDayOfWeek())).append(';')
                            .append(csvCell(s.getStartTime())).append(';')
                            .append(csvCell(s.getEndTime())).append(';')
                            .append(csvCell(s.getTitle())).append(';')
                            .append(csvCell(s.getOwner())).append(';')
                            .append(csvCell(s.getLocation())).append('\n');
                }
                bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
                mime = "text/csv;charset=utf-8";
            }
            SchoolClassMinDto cls = classCombo.getValue();
            String name = "timetable-" + (cls != null && cls.getName() != null ? cls.getName() : "export")
                    .replaceAll("[^\\p{L}\\p{N}_-]", "_") + (pdf ? ".pdf" : ".csv");
            UI.getCurrent().getPage().executeJs(
                    "const b = Uint8Array.from(atob($0), c => c.charCodeAt(0));"
                            + "const a = document.createElement('a');"
                            + "a.href = URL.createObjectURL(new Blob([b], {type: $1}));"
                            + "a.download = $2; document.body.appendChild(a); a.click(); a.remove();",
                    Base64.getEncoder().encodeToString(bytes), mime, name);
        } catch (Exception ex) {
            log.error("Erreur lors de l'export de l'emploi du temps", ex);
            AppNotifications.error(I18n.t("timetable.pdf.error", ex.getMessage()));
        }
    }

    private static String csvCell(Object value) {
        if (value == null) return "";
        return "\"" + value.toString().replace("\"", "\"\"") + "\"";
    }

    /** Pairs of slots on the same day that overlap and share a teacher or a room. */
    private static int countConflicts(List<TimetableSlotDto> slots) {
        int count = 0;
        for (int i = 0; i < slots.size(); i++) {
            TimetableSlotDto a = slots.get(i);
            if (a.getDayOfWeek() == null || a.getStartTime() == null || a.getEndTime() == null) continue;
            for (int j = i + 1; j < slots.size(); j++) {
                TimetableSlotDto b = slots.get(j);
                if (a.getDayOfWeek() != b.getDayOfWeek()
                        || b.getStartTime() == null || b.getEndTime() == null) continue;
                boolean overlap = a.getStartTime().isBefore(b.getEndTime())
                        && b.getStartTime().isBefore(a.getEndTime());
                boolean sameOwner = a.getOwner() != null && !a.getOwner().isBlank()
                        && a.getOwner().equals(b.getOwner());
                boolean sameRoom = a.getLocation() != null && !a.getLocation().isBlank()
                        && a.getLocation().equals(b.getLocation());
                if (overlap && (sameOwner || sameRoom)) count++;
            }
        }
        return count;
    }

    /** Pending replacement requests + latest publication date (best effort). */
    private void loadExtras(TimetableDto tt) {
        pendingReplacements = 0;
        lastPublishedAt = null;
        if (tt.getId() == null) return;
        try {
            List<TimetableReplacementRequestDto> requests = timetableService.replacementRequests(tt.getId());
            if (requests != null) {
                pendingReplacements = (int) requests.stream()
                        .filter(r -> r.getStatus() == eu.isygoit.enums.IEnumTimetableReplacementStatus.Types.PENDING_APPROVAL)
                        .count();
            }
        } catch (Exception e) {
            log.warn("Could not load replacement requests for timetable {}", tt.getId(), e);
        }
        try {
            List<TimetablePublicationDto> pubs = timetableService.publicationHistory(tt.getId());
            if (pubs != null) {
                lastPublishedAt = pubs.stream().map(TimetablePublicationDto::publishedAt)
                        .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
            }
        } catch (Exception e) {
            log.warn("Could not load publication history for timetable {}", tt.getId(), e);
        }
    }

    private void confirmCreateVersion() {
        SchoolClassMinDto cls = classCombo.getValue();
        if (cls == null) return;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.view.new.version"));
        dialog.add(new Span(I18n.t("timetable.view.new.version.confirm", cls.getName())));
        Button cancel = new Button(I18n.t("common.cancel"), e -> dialog.close());
        Button ok = new Button(I18n.t("timetable.view.new.version"), e -> {
            dialog.close();
            createDraftVersion(cls);
        });
        ok.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(cancel, ok);
        dialog.open();
    }

    private void createDraftVersion(SchoolClassMinDto cls) {
        try {
            TimetableDto draft = TimetableDto.builder()
                    .schoolClass(cls.getCode())
                    .schoolClassName(cls.getName())
                    .startDate(LocalDate.now())
                    .status(IEnumTimetableStatus.Types.DRAFT)
                    .name(I18n.t("timetable.default.name", cls.getName()))
                    .slots(new ArrayList<>())
                    .build();
            var response = timetableService.create(draft);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                AppNotifications.error(I18n.t("timetable.view.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return;
            }
            Long newId = response.getBody().getId();
            loadVersionsForClass(cls);
            versionCombo.getListDataView().getItems()
                    .filter(v -> Objects.equals(v.getId(), newId))
                    .findFirst().ifPresent(versionCombo::setValue);
        } catch (Exception e) {
            log.error("Erreur lors de la création de la version", e);
            AppNotifications.error(I18n.t("timetable.view.create.error", e.getMessage()));
        }
    }

    private static Div sideCard(VaadinIcon icon, String title) {
        Icon i = icon.create();
        i.addClassName("timetable-side-card__icon");
        Span t = new Span(title);
        t.addClassName("timetable-side-card__title");
        Div head = new Div(i, t);
        head.addClassName("timetable-side-card__head");
        Div card = new Div(head);
        card.addClassName("timetable-side-card");
        return card;
    }

    private static Div sideRow(VaadinIcon icon, String text) {
        Icon i = icon.create();
        Span s = new Span(text);
        Div row = new Div(i, s);
        row.addClassName("timetable-side-card__row");
        return row;
    }

    private static Div kpiTile(VaadinIcon icon, String label, String value) {
        Icon i = icon.create();
        i.addClassName("timetable-kpi__icon");
        Span labelSpan = new Span(label);
        labelSpan.addClassName("timetable-kpi__label");
        Span valueSpan = new Span(value);
        valueSpan.addClassName("timetable-kpi__value");
        Div text = new Div(labelSpan, valueSpan);
        text.addClassName("timetable-kpi__text");
        Div tile = new Div(i, text);
        tile.addClassName("timetable-kpi");
        return tile;
    }

    /** Selects the previous (-1) / next (+1) entry of the version combo, if any. */
    private void shiftVersion(int delta) {
        TimetableMinDto selected = versionCombo.getValue();
        if (selected == null) return;
        List<TimetableMinDto> items = versionCombo.getListDataView().getItems().toList();
        int idx = items.indexOf(selected);
        int target = idx + delta;
        if (idx >= 0 && target >= 0 && target < items.size()) {
            versionCombo.setValue(items.get(target));
        }
    }

    private void reloadFromFilters() {
        if (classCombo.getValue() != null) {
            loadVersionsForClass(classCombo.getValue());
        } else if (schoolYearCombo.getValue() != null) {
            onSchoolYearChanged(schoolYearCombo.getValue());
        }
    }

    /* ==================================================================
     * Grid configuration
     * ================================================================== */

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        gridContainer.setClassName("is-loading", show);
        refreshFab.setLoading(show);
        createSlotButton.setEnabled(!show);
        publishButton.setEnabled(!show);
        closeVersionButton.setEnabled(!show);
        requestReplacementButton.setEnabled(!show);
        reviewReplacementsButton.setEnabled(!show);
        publicationHistoryButton.setEnabled(!show);
        reoptimizeButton.setEnabled(!show);
        schoolYearCombo.setEnabled(!show);
        classCombo.setEnabled(!show);
        versionCombo.setEnabled(!show);
        previousVersionButton.setEnabled(!show);
        nextVersionButton.setEnabled(!show);
    }

    private void openPublicationHistoryDialog() {
        if (currentTimetable == null || currentTimetable.getId() == null) {
            return;
        }
        Long timetableId = currentTimetable.getId();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.publication.history.title"));
        dialog.setWidth("min(680px, 95vw)");
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.add(new Span(I18n.t("timetable.publication.history.loading")));
        dialog.add(content);
        dialog.open();

        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        ContextAwareAsync.supplyAsync(() -> timetableService.publicationHistory(timetableId))
                .whenComplete((records, failure) -> ui.access(() -> {
                    if (!isAttached()) {
                        return;
                    }
                    content.removeAll();
                    if (failure != null) {
                        log.error("Failed to load publication history for timetable {}", timetableId, failure);
                        content.add(new Span(I18n.t("timetable.view.load.error", failure.getMessage())));
                        return;
                    }
                    if (records == null || records.isEmpty()) {
                        content.add(new Span(I18n.t("timetable.publication.history.empty")));
                        return;
                    }
                    for (TimetablePublicationDto record : records) {
                        Map<String, Object> changes = record.changes() == null ? Map.of() : record.changes();
                        content.add(new Span(I18n.t("timetable.publication.history.entry",
                                Objects.toString(record.timetableCode(), ""),
                                Objects.toString(record.schoolYear(), ""),
                                Objects.toString(record.publishedAt(), ""),
                                Objects.toString(record.publishedBy(), ""),
                                count(changes.get("addedCount")),
                                count(changes.get("removedCount")),
                                count(changes.get("changedCount")),
                                Objects.toString(record.scenarioId(), "—"))));
                    }
                }));
    }

    /* ==================================================================
     * Toolbar — selectors (school year + class + version) on the left,
     *           actions on the right.
     *           Same layout contract as ResourcesView's toolbar:
     *           filters play the role of the search area.
     *
     * Cascade: school year → class → version.
     * Actions: refresh | add slot | publish (DRAFT only) | close (ACTIVE only).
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

    private void reoptimizeCurrentTimetable() {
        if (currentTimetable == null || currentTimetable.getId() == null
                || currentTimetable.getPlanningRunId() == null) {
            return;
        }
        showLoading(true);
        try {
            TimeTablePlanRunDto run = timetableService.reoptimizePlan(
                    currentTimetable.getId(), new TimetableReoptimizationRequestDto());
            if (run == null || run.getId() == null) {
                throw new IllegalStateException("Plan did not return the re-optimization run.");
            }
            AppNotifications.success(I18n.t("timetable.view.reoptimize.submitted", run.getId()));
            String year = schoolYearCombo.getValue() == null ? ""
                    : UriUtils.encodeQueryParam(schoolYearCombo.getValue().getCode(), StandardCharsets.UTF_8);
            getUI().ifPresent(ui -> ui.navigate("edyra-pilot/timetable-configuration?schoolYear="
                    + year + "&planRunId=" + run.getId()));
        } catch (Exception exception) {
            log.error("Failed to re-optimize timetable {}", currentTimetable.getId(), exception);
            AppNotifications.error(I18n.t("timetable.view.reoptimize.error", exception.getMessage()));
        } finally {
            showLoading(false);
        }
    }

    /* ==================================================================
     * Data loading — cascade
     * ================================================================== */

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

    /** Keeps the desktop grid and the mobile agenda in sync. */
    private void setGridItems(List<TimetableSlotDto> slots, boolean editable) {
        timetableGrid.setItems(slots, editable);
        agendaView.setItems(slots, editable);
    }

    /** Agenda "add" action: proposes the end of the day's last session (08:00 on an empty day). */
    private void openCreateSlotForDay(DayOfWeek day) {
        LocalTime start = currentTimetable == null || currentTimetable.getSlots() == null ? null
                : currentTimetable.getSlots().stream()
                .filter(s -> s.getDayOfWeek() == day && s.getEndTime() != null)
                .map(TimetableSlotDto::getEndTime)
                .max(Comparator.naturalOrder())
                .orElse(null);
        // Stay inside the grid's 07:00–20:00 window.
        if (start == null || start.isBefore(LocalTime.of(7, 0)) || start.isAfter(LocalTime.of(19, 0))) {
            start = LocalTime.of(8, 0);
        }
        openCreateSlotDialog(day, start);
    }

    public void openUpdateSlotDialog(TimetableSlotDto slot) {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }
        new TimetableSlotUpdateDialog(this, timetableService, currentTimetable, slot,
                this::refreshCurrentTimetable).open();
    }

    private void openReplacementRequestDialog() {
        if (!isCurrentClosable()) {
            notifyNotEditable();
            return;
        }
        new TimetableReplacementRequestDialog(timetableService, currentTimetable,
                this::refreshCurrentTimetable).open();
    }

    private void openReplacementReviewDialog() {
        if (!isCurrentClosable()) {
            notifyNotEditable();
            return;
        }
        new TimetableReplacementReviewDialog(timetableService, currentTimetable, this);
    }

    public void deleteSlot(TimetableSlotDto slot) {
        if (!isCurrentEditable()) {
            notifyNotEditable();
            return;
        }
        new TimetableSlotDeleteDialog(this, timetableService, currentTimetable, slot,
                this::refreshCurrentTimetable).open();
    }

    /* ==================================================================
     * Write helpers — update the parent timetable DTO
     * ================================================================== */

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
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    /**
     * Publishes the current draft version: flips its status to {@code ACTIVE}
     * and persists. Only valid while the version is still a
     * {@link IEnumTimetableStatus.Types#DRAFT} and its period hasn't elapsed.
     * <p>
     * After a successful publish the toolbar swaps {@code Publier} for
     * {@code Clôturer} because the state transition is
     * {@code DRAFT → ACTIVE → CLOSED}.
     */
    private void publishCurrentVersion() {
        if (!isCurrentPublishable()) {
            notifyNotPublishable();
            return;
        }

        showLoading(true);
        try {
            TimetableValidationDto validation = timetableService.validate(currentTimetable.getId());
            if (validation == null || !validation.isValid()) {
                String conflicts = validation == null ? I18n.t("timetable.publish.validation.unavailable")
                        : validation.getConflicts().stream()
                        .map(TimetableConflictDto::getDescription)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.joining("\n"));
                Notification.show(I18n.t("timetable.publish.validation.blocked", conflicts),
                                7000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            currentTimetable.setStatus(IEnumTimetableStatus.Types.ACTIVE);
            var response = timetableService.update(currentTimetable.getId(), currentTimetable);

            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                String code = response != null
                        ? "HTTP " + response.getStatusCode().value() : "no response";
                Notification.show(I18n.t("timetable.publish.error", code),
                                5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            Notification.show(I18n.t("timetable.publish.success"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            // Reload the versions list and re-focus the (now ACTIVE) version
            // so the toolbar reflects the new lifecycle state immediately.
            if (classCombo.getValue() != null) {
                loadVersionsForClass(classCombo.getValue());
            } else {
                loadTimetable(currentTimetable);
            }
        } catch (Exception ex) {
            log.error("Erreur lors de la publication de l'emploi du temps", ex);
            Notification.show(I18n.t("timetable.publish.error", ex.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /* ==================================================================
     * Actions — all gated by the status/period rules
     * ================================================================== */

    /**
     * Feedback shown when {@code Publier} was clicked on a version that is
     * not currently publishable (already ACTIVE, CLOSED, ARCHIVED, or expired).
     */
    private void notifyNotPublishable() {
        if (currentTimetable == null) return;

        String message;
        if (isExpired(currentTimetable)) {
            message = I18n.t("timetable.publish.notDraft.expired");
        } else if (currentTimetable.getStatus() != IEnumTimetableStatus.Types.DRAFT) {
            message = I18n.t("timetable.publish.notDraft");
        } else {
            message = I18n.t("timetable.view.locked.generic");
        }
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    private void openCloseVersionDialog() {
        if (!isCurrentClosable()) {
            notifyNotClosable();
            return;
        }

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18n.t("timetable.close.version.title"));

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);

        DatePicker datePicker = new DatePicker(I18n.t("timetable.close.version.date"));
        MaskedDatePicker.applyMask(datePicker);
        LocalDate proposedClosingDate = LocalDate.now();
        if (currentTimetable.getStartDate() != null
                && currentTimetable.getStartDate().plusDays(1).isAfter(proposedClosingDate)) {
            proposedClosingDate = currentTimetable.getStartDate().plusDays(1);
        }
        datePicker.setValue(proposedClosingDate);
        datePicker.setRequired(true);
        datePicker.setWidthFull();

        Button confirmButton = new Button(I18n.t("timetable.close.version.confirm"), e -> {
            LocalDate closingDate = datePicker.getValue();
            if (closingDate == null) {
                Notification.show(I18n.t("timetable.close.version.error.date"),
                                3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            // The closing date itself must not be in the past — we're
            // closing a version that is still running.
            if (closingDate.isBefore(currentTimetable.getStartDate())) {
                Notification.show(I18n.t("timetable.close.version.error.beforeStart"),
                                4000, Notification.Position.BOTTOM_END)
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

                // 2) Spawn a successor DRAFT version starting the next day.
                //    The author prepares it and publishes it when ready.
                String className = currentTimetable.getSchoolClassName();
                if (className == null || className.isBlank()) {
                    SchoolClassMinDto selectedClass = classCombo.getValue();
                    className = selectedClass == null
                            ? currentTimetable.getSchoolClass()
                            : selectedClass.getName();
                }
                TimetableDto newTt = TimetableDto.builder()
                        .name(I18n.t("timetable.default.name", className))
                        .schoolClass(currentTimetable.getSchoolClass())
                        .schoolClassName(className)
                        .startDate(closingDate.plusDays(1))
                        .endDate(null)                                  // open version
                        .status(IEnumTimetableStatus.Types.DRAFT)       // editable, publishable
                        .slots(copySlotsForSuccessor(currentTimetable.getSlots()))
                        .build();
                var resp = timetableService.create(newTt);
                TimetableDto created = resp.getBody();

                Notification.show(I18n.t("timetable.close.version.success"),
                                3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

                dialog.close();

                // 3) Reload the versions list, then focus the successor so
                //    the author can immediately start editing / publishing it.
                loadVersionsForClass(classCombo.getValue());
                if (created != null) {
                    versionCombo.setValue(created);
                    loadTimetable(created);
                }
            } catch (Exception ex) {
                Notification.show(I18n.t("timetable.close.version.error", ex.getMessage()),
                                5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button(I18n.t("timetable.close.version.cancel"),
                e -> dialog.close());
        cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        layout.add(datePicker);
        var tabs = PilotDialogTabs.create();
        PilotDialogTabs.addContent(tabs, layout, I18n.t("pilot.dialog.tab.confirmation"));
        dialog.add(tabs);
        dialog.getFooter().add(cancelButton, confirmButton);
        dialog.open();
    }

    // Omit slot IDs and the old timetable code so persistence creates new slots
    // linked to the successor version instead of moving the closed version's slots.
    private List<TimetableSlotDto> copySlotsForSuccessor(List<TimetableSlotDto> sourceSlots) {
        if (sourceSlots == null || sourceSlots.isEmpty()) {
            return new ArrayList<>();
        }
        return sourceSlots.stream()
                .map(slot -> TimetableSlotDto.builder()
                        .title(slot.getTitle())
                        .description(slot.getDescription())
                        .owner(slot.getOwner())
                        .location(slot.getLocation())
                        .dayOfWeek(slot.getDayOfWeek())
                        .startTime(slot.getStartTime())
                        .endTime(slot.getEndTime())
                        .weekPattern(slot.getWeekPattern())
                        .expectedHeadcount(slot.getExpectedHeadcount())
                        .status(slot.getStatus())
                        .subject(slot.getSubject())
                        .teachingRequirement(slot.getTeachingRequirement())
                        .teacher(slot.getTeacher())
                        .room(slot.getRoom())
                        .build())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Feedback shown when {@code Clôturer} was clicked on a version that
     * cannot be closed (DRAFT not yet published, CLOSED, ARCHIVED, or expired).
     */
    private void notifyNotClosable() {
        if (currentTimetable == null) return;

        String message;
        if (isExpired(currentTimetable)) {
            message = I18n.t("timetable.close.version.notActive.expired");
        } else if (currentTimetable.getStatus() == IEnumTimetableStatus.Types.DRAFT) {
            message = I18n.t("timetable.close.version.notActive.draft");
        } else {
            message = I18n.t("timetable.close.version.notActive.generic");
        }
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("timetable.view.title");
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        requestedSchoolYear = attachEvent.getUI().getInternals().getActiveViewLocation()
                .getQueryParameters().getSingleParameter("schoolYear").orElse(null);
        loadSchoolYears();
    }





    /* ==================================================================
     * Publish — DRAFT → ACTIVE
     * ================================================================== */





    /* ==================================================================
     * Close version — ACTIVE only
     * ================================================================== */


}