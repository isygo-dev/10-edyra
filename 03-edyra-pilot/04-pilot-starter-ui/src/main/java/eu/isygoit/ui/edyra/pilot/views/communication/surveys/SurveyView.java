package eu.isygoit.ui.edyra.pilot.views.communication.surveys;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.*;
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
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/surveys", layout = EdyraPilotMainLayout.class)
@PageTitle("Enquêtes")
@PermitAll
public class SurveyView extends ManagementVerticalView {

    private static final List<String> PROFILE_OPTIONS = List.of("FAMILY", "TEACHER", "STAFF");

    private final SurveyServiceApi service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("survey.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));

    private final ComboBox<IEnumSurveyStatus.Types> statusFilter = new ComboBox<>();
    private final ComboBox<String> profileFilter = new ComboBox<>();
    private final DatePicker fromDateFilter = new DatePicker();
    private final DatePicker toDateFilter = new DatePicker();
    private final ProgressBar loadingBar = new ProgressBar();

    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    private List<SurveyDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;   // 1-based in the UI
    private int totalPages = 0;
    private long totalElements = 0;

    private IEnumSurveyStatus.Types currentStatus = null;
    private String currentProfile = null;
    private LocalDateTime currentFrom = null;
    private LocalDateTime currentTo = null;

    @Autowired
    public SurveyView(SurveyServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("survey.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        buildStatsRow();
        add(statsContainer);

        add(buildToolbar());

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        statusFilter.setItems(IEnumSurveyStatus.Types.values());
        statusFilter.setItemLabelGenerator(s -> I18n.t("survey.status." + s.name().toLowerCase()));
        statusFilter.setPlaceholder(I18n.t("survey.filter.status.placeholder"));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> {
            currentStatus = e.getValue();
            resetPaginationAndLoad();
        });

        profileFilter.setItems(PROFILE_OPTIONS);
        profileFilter.setPlaceholder(I18n.t("survey.filter.profile.placeholder"));
        profileFilter.setClearButtonVisible(true);
        profileFilter.addValueChangeListener(e -> {
            currentProfile = e.getValue();
            resetPaginationAndLoad();
        });

        fromDateFilter.setPlaceholder(I18n.t("survey.filter.from"));
        fromDateFilter.addValueChangeListener(e -> {
            currentFrom = e.getValue() != null ? LocalDateTime.of(e.getValue(), LocalTime.MIN) : null;
            resetPaginationAndLoad();
        });

        toDateFilter.setPlaceholder(I18n.t("survey.filter.to"));
        toDateFilter.addValueChangeListener(e -> {
            currentTo = e.getValue() != null ? LocalDateTime.of(e.getValue(), LocalTime.MAX) : null;
            resetPaginationAndLoad();
        });

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadPage();
            }
        });
        nextButton.addClickListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadPage();
            }
        });

        resetPaginationAndLoad();
    }

    // ─── Stats ─────────────────────────────────────────────────────────

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
    }

    private void updateStats() {
        statsRow.removeAll();

        long total  = safeCount(() -> bodyOf(service.getCount()));
        long active = safeCount(() -> countByStatus(IEnumSurveyStatus.Types.ACTIVE));
        long closed = safeCount(() -> countByStatus(IEnumSurveyStatus.Types.CLOSED));
        long draft  = safeCount(() -> countByStatus(IEnumSurveyStatus.Types.DRAFT));

        statsRow.add(createStatCard(I18n.t("survey.stats.total"),
                String.valueOf(total), VaadinIcon.CLIPBOARD, "primary"));
        statsRow.add(createStatCard(I18n.t("survey.stats.active"),
                String.valueOf(active), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("survey.stats.closed"),
                String.valueOf(closed), VaadinIcon.FOLDER, "contrast"));
        statsRow.add(createStatCard(I18n.t("survey.stats.draft"),
                String.valueOf(draft), VaadinIcon.EDIT, "warning"));
    }

    /** Unwraps a ResponseEntity<Long>, returning 0 when the body is missing. */
    private static long bodyOf(ResponseEntity<Long> r) {
        return (r != null && r.getBody() != null) ? r.getBody() : 0L;
    }

    private long countByStatus(IEnumSurveyStatus.Types status) {
        ResponseEntity<PaginatedResponseDto<SurveyDto>> resp =
                service.findAllFilteredByCriteria("status = " + status.name(), 0, 1);
        PaginatedResponseDto<SurveyDto> body = resp != null ? resp.getBody() : null;
        return body != null ? body.getTotalElements() : 0L;
    }

    private long safeCount(java.util.function.LongSupplier supplier) {
        try { return supplier.getAsLong(); }
        catch (Exception e) { log.warn("Survey stat failed", e); return 0L; }
    }

    private Div createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        if (theme != null) card.addClassName("stat-card-" + theme);

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }

    // ─── Toolbar ───────────────────────────────────────────────────────

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("student-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);
        statusFilter.setWidth("140px");
        profileFilter.setWidth("150px");
        fromDateFilter.setWidth("140px");
        toDateFilter.setWidth("140px");
        leftGroup.add(statusFilter, profileFilter, fromDateFilter, toDateFilter);

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshButton, createButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
    }

    // ─── Loading / Pagination ──────────────────────────────────────────

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            String criteria = buildCriteria();
            PaginatedResponseDto<SurveyDto> result =
                    service.findAllFilteredByCriteria(criteria, currentPage - 1, pageSize).getBody();

            currentPageItems = result.getContent() != null ? result.getContent() : new ArrayList<>();
            totalElements = result.getTotalElements();
            totalPages    = result.getTotalPages();
            if (totalPages == 0) totalPages = 1;

            updatePaginationDisplay();
            renderCards();
            updateStats();

        } catch (Exception e) {
            log.error("Error loading surveys", e);
            Notification.show(I18n.t("survey.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildCriteria() {
        List<String> parts = new ArrayList<>();
        if (currentStatus != null) {
            parts.add("status = " + currentStatus.name());
        }
        if (currentProfile != null && !currentProfile.isBlank()) {
            parts.add("targetProfiles ~ " + currentProfile);
        }
        if (currentFrom != null) {
            parts.add("startDate >= " + currentFrom.toLocalDate());
        }
        if (currentTo != null) {
            parts.add("endDate <= " + currentTo.toLocalDate());
        }
        // Adapt the separator / operator syntax to whatever the backend parser expects.
        return String.join(", AND ", parts);
    }

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.CLIPBOARD.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("survey.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("survey.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (SurveyDto dto : currentPageItems) {
            cardsContainer.add(new SurveyCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("survey.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("survey.total.count", totalElements));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    // ─── Dialog helpers ────────────────────────────────────────────────

    private void openCreateDialog() {
        new CreateSurveyDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteSurvey(SurveyDto dto) {
        new DeleteSurveyDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(SurveyDto dto) {
        // Refresh DTO with the full payload before opening the details dialog
        try {
            SurveyDto full = service.findById(dto.getId()).getBody();
            new SurveyDetailsDialog(full).open();
        } catch (Exception e) {
            log.warn("Cannot load survey {} details", dto.getId(), e);
            new SurveyDetailsDialog(dto).open();
        }
    }

    public void openUpdateDialog(SurveyDto dto) {
        try {
            SurveyDto full = service.findById(dto.getId()).getBody();
            new UpdateSurveyDialog(this, service, full, this::resetPaginationAndLoad).open();
        } catch (Exception e) {
            log.warn("Cannot load survey {} for update", dto.getId(), e);
            new UpdateSurveyDialog(this, service, dto, this::resetPaginationAndLoad).open();
        }
    }

    public void openManageQuestionsDialog(SurveyDto survey) {
        try {
            SurveyDto full = service.findById(survey.getId()).getBody();
            new ManageQuestionsDialog(full, () -> {
                // Persist the mutated survey back through the base CRUD API
                try {
                    service.update(full.getId(), full);
                } catch (Exception e) {
                    log.error("Failed to persist survey {} after question changes", full.getId(), e);
                }
                resetPaginationAndLoad();
            }).open();
        } catch (Exception e) {
            log.warn("Cannot load survey {} for questions management", survey.getId(), e);
        }
    }
}