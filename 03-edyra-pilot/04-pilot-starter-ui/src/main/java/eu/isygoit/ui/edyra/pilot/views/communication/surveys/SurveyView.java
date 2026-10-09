package eu.isygoit.ui.edyra.pilot.views.communication.surveys;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * EDYRA Pilot — Enquêtes.
 *
 * <p>Structure alignée sur {@code ResourcesView} :
 * <ul>
 *     <li>{@code administration-header} → titre + sous-titre</li>
 *     <li>{@code admin-panel} → stats + toolbar + FilterBar + pagination + contenu</li>
 *     <li>{@code administration-toolbar} → searchField à gauche, createButton à droite</li>
 *     <li>{@code FilterBar} → composant partagé ; période d'enquête dans la FilterBar</li>
 *     <li>Pagination seule dans une fine ligne secondaire</li>
 * </ul>
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/surveys", layout = EdyraPilotMainLayout.class)
@PermitAll
public class SurveyView extends ManagementVerticalView implements HasDynamicTitle {

    private static final List<String> PROFILE_OPTIONS = List.of("FAMILY", "TEACHER", "STAFF");

    private final SurveyServiceApi service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(
            I18n.t("survey.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final ProgressBar loadingBar = new ProgressBar();

    // ─── Period filter handle (owned by FilterBar) ─────────────────
    private FilterBar.DateRangeFilter periodFilter;

    // ─── Pagination ────────────────────────────────────────────────
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    // ─── Stats ─────────────────────────────────────────────────────
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // ─── State ─────────────────────────────────────────────────────
    private List<SurveyMinDto> allSurveys = new ArrayList<>();
    private List<SurveyMinDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;

    private String currentSearch = null;
    private IEnumSurveyStatus.Types currentStatus = null;
    private LocalDateTime currentFrom = null;
    private LocalDateTime currentTo = null;

    @Autowired
    public SurveyView(SurveyServiceApi service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("survey-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("survey.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("survey.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        buildStatsRow();
        panel.add(statsContainer);

        panel.add(buildToolbar());
        panel.add(buildFilterBar());
        panel.add(buildPaginationBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        resetPaginationAndLoad();
    }

    // ════════════════════════════════════════════════════════════════
    // Toolbar — searchField (left) + createButton (right)
    // ════════════════════════════════════════════════════════════════

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("survey.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue();
            resetPaginationAndLoad();
        });

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createButton);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ════════════════════════════════════════════════════════════════
    // FilterBar — status + profile + période d'enquête
    // ════════════════════════════════════════════════════════════════

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::resetPaginationAndLoad);

        // Status — enum filter
        bar.addEnumFilter("survey.filter.status",
                IEnumSurveyStatus.Types.values(),
                s -> I18n.t("survey.status." + s.name()),
                v -> {
                    currentStatus = v;
                    resetPaginationAndLoad();
                });

        // Survey period — date-range filter, now inside the bar
        periodFilter = bar.addDateRangeFilter(
                "survey.filter.period",
                "survey.filter.period.from",
                "survey.filter.period.to",
                (from, to) -> {
                    currentFrom = from != null
                            ? LocalDateTime.of(from, LocalTime.MIN) : null;
                    currentTo = to != null
                            ? LocalDateTime.of(to, LocalTime.MAX) : null;
                    resetPaginationAndLoad();
                });

        return bar;
    }

    // ════════════════════════════════════════════════════════════════
    // Pagination bar — the only thing left outside FilterBar
    // ════════════════════════════════════════════════════════════════

    private Component buildPaginationBar() {
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.setWidth("120px");
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");

        prevButton.addClickListener(e -> {
            if (currentPage > 1) { currentPage--; loadPage(); }
        });
        nextButton.addClickListener(e -> {
            if (currentPage < totalPages) { currentPage++; loadPage(); }
        });

        HorizontalLayout row = new HorizontalLayout(
                prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);
        row.setWidthFull();
        row.setSpacing(true);
        row.setPadding(false);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        row.addClassName("pagination-bar");
        return row;
    }

    // ════════════════════════════════════════════════════════════════
    // Stats
    // ════════════════════════════════════════════════════════════════

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
    }

    private void updateStats() {
        statsRow.removeAll();

        long total = allSurveys.size();
        long active = allSurveys.stream().filter(s -> s.getStatus() == IEnumSurveyStatus.Types.ACTIVE).count();
        long closed = allSurveys.stream().filter(s -> s.getStatus() == IEnumSurveyStatus.Types.CLOSED).count();
        long draft = allSurveys.stream().filter(s -> s.getStatus() == IEnumSurveyStatus.Types.DRAFT).count();

        statsRow.add(createStatCard(I18n.t("survey.stats.total"),
                String.valueOf(total), VaadinIcon.CLIPBOARD, "primary"));
        statsRow.add(createStatCard(I18n.t("survey.stats.active"),
                String.valueOf(active), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("survey.stats.closed"),
                String.valueOf(closed), VaadinIcon.FOLDER, "contrast"));
        statsRow.add(createStatCard(I18n.t("survey.stats.draft"),
                String.valueOf(draft), VaadinIcon.EDIT, "warning"));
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
        layout.setAlignItems(FlexComponent.Alignment.START);
        card.add(layout);
        return card;
    }

    // ════════════════════════════════════════════════════════════════
    // Loading / Pagination
    // ════════════════════════════════════════════════════════════════

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            var response = service.findAllList();
            allSurveys = response != null && response.getBody() != null ? response.getBody() : new ArrayList<>();
            List<SurveyMinDto> filtered = allSurveys.stream().filter(this::matchesFilters).toList();
            totalElements = filtered.size();
            totalPages = Math.max((int) Math.ceil((double) totalElements / pageSize), 1);
            if (currentPage > totalPages) currentPage = totalPages;
            int start = Math.min((currentPage - 1) * pageSize, filtered.size());
            int end = Math.min(start + pageSize, filtered.size());
            currentPageItems = filtered.subList(start, end);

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

    private boolean matchesFilters(SurveyMinDto survey) {
        if (currentSearch != null && !currentSearch.isBlank()) {
            String lower = currentSearch.toLowerCase();
            boolean matches = (survey.getTitle() != null && survey.getTitle().toLowerCase().contains(lower))
                    || (survey.getCode() != null && survey.getCode().toLowerCase().contains(lower));
            if (!matches) return false;
        }
        if (currentStatus != null && survey.getStatus() != currentStatus) return false;
        if (currentFrom != null && (survey.getStartDate() == null || survey.getStartDate().isBefore(currentFrom)))
            return false;
        if (currentTo != null && (survey.getEndDate() == null || survey.getEndDate().isAfter(currentTo))) return false;
        return true;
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

        for (SurveyMinDto dto : currentPageItems) {
            cardsContainer.add(new SurveyCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("survey.page.info",
                currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("survey.total.count", totalElements));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setClassName("is-loading", show);
        createButton.setEnabled(!show);
        searchField.setEnabled(!show);
        if (periodFilter != null) periodFilter.setEnabled(!show);
    }

    // ════════════════════════════════════════════════════════════════
    // Dialog helpers
    // ════════════════════════════════════════════════════════════════

    private void openCreateDialog() {
        new CreateSurveyDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteSurvey(SurveyMinDto dto) {
        new DeleteSurveyDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(SurveyMinDto dto) {
        new SurveyDetailsDialog(fetchFull(dto)).open();
    }

    public void openUpdateDialog(SurveyMinDto dto) {
        new UpdateSurveyDialog(this, service, fetchFull(dto), this::resetPaginationAndLoad).open();
    }

    public void openManageQuestionsDialog(SurveyMinDto survey) {
        try {
            SurveyDto full = fetchFull(survey);
            new ManageQuestionsDialog(full, () -> {
                try {
                    service.update(full.getId(), full);
                } catch (Exception e) {
                    log.error("Failed to persist survey {} after question changes",
                            full.getId(), e);
                }
                resetPaginationAndLoad();
            }).open();
        } catch (Exception e) {
            log.warn("Cannot load survey {} for questions management",
                    survey.getId(), e);
        }
    }

    private SurveyDto fetchFull(SurveyMinDto dto) {
        if (dto == null) {
            return null;
        }
        try {
            SurveyDto full = service.findById(dto.getId()).getBody();
            if (full != null) {
                return full;
            }
        } catch (Exception e) {
            log.warn("Cannot load survey {} details", dto.getId(), e);
        }
        return SurveyDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .title(dto.getTitle())
                .status(dto.getStatus())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .totalResponses(dto.getTotalResponses())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("survey.view.title");
    }
}