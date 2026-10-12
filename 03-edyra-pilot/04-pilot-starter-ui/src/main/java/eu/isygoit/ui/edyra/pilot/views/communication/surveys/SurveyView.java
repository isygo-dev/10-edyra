package eu.isygoit.ui.edyra.pilot.views.communication.surveys;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.DateRangeFilter;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * EDYRA Pilot — Enquêtes (pagination côté serveur).
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/surveys", layout = EdyraPilotMainLayout.class)
@PermitAll
public class SurveyView extends AbstractPaginatedView<SurveyMinDto> {

    private final SurveyServiceApi service;

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumSurveyStatus.Types currentStatus;
    private LocalDateTime currentFrom;
    private LocalDateTime currentTo;

    // ─── Filter handle owned by the FilterBar ──────────────────────
    // DateRangeFilter is a top-level class (see eu.isygoit.ui.common.filters).
    private DateRangeFilter periodFilter;

    // ─── Stats ─────────────────────────────────────────────────────
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    @Autowired
    public SurveyView(SurveyServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<SurveyMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(SurveyMinDto item) {
        return new SurveyCard(this, item, this::refresh);
    }

    @Override
    protected boolean matchesSearch(SurveyMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getTitle(), lower) || contains(s.getCode(), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(SurveyMinDto s) {
        if (currentStatus != null && s.getStatus() != currentStatus) return false;
        if (currentFrom != null && (s.getStartDate() == null || s.getStartDate().isBefore(currentFrom))) return false;
        if (currentTo   != null && (s.getEndDate()   == null || s.getEndDate().isAfter(currentTo)))     return false;
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSurveyDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks — stats + filter bar
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"survey-view"};
    }

    @Override
    protected Component buildPreToolbarContent() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
        return statsContainer;
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.addEnumFilter("survey.filter.status",
                IEnumSurveyStatus.Types.values(),
                s -> I18n.t("survey.status." + s.name()),
                v -> { currentStatus = v; applyLocalFilter(); });

        periodFilter = bar.addDateRangeFilter(
                "survey.filter.period",
                "survey.filter.period.from",
                "survey.filter.period.to",
                (from, to) -> {
                    currentFrom = from != null ? LocalDateTime.of(from, LocalTime.MIN) : null;
                    currentTo   = to   != null ? LocalDateTime.of(to,   LocalTime.MAX) : null;
                    applyLocalFilter();
                });

        return bar;
    }

    @Override
    protected void onPageLoaded() {
        updateStats();
    }

    // ══════════════════════════════════════════════════════════════
    //  Stats row
    // ══════════════════════════════════════════════════════════════

    private void updateStats() {
        statsRow.removeAll();
        // NOTE: figures are page‑level — replace with a /stats endpoint for real totals.
        long total  = currentItems.size();
        long active = currentItems.stream().filter(s -> s.getStatus() == IEnumSurveyStatus.Types.ACTIVE).count();
        long closed = currentItems.stream().filter(s -> s.getStatus() == IEnumSurveyStatus.Types.CLOSED).count();
        long draft  = currentItems.stream().filter(s -> s.getStatus() == IEnumSurveyStatus.Types.DRAFT).count();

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

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override protected String getTitleKey()             { return "survey.view.title"; }
    @Override protected String getSubtitleKey()          { return "survey.view.subtitle"; }
    @Override protected String getCreateButtonKey()      { return "survey.view.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "survey.search.placeholder"; }
    @Override protected String getEmptyTitleKey()        { return "survey.empty.title"; }
    @Override protected String getEmptyDescriptionKey()  { return "survey.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon()        { return VaadinIcon.CLIPBOARD; }

    @Override protected String getLoadErrorKey()         { return "survey.load.error"; }

    @Override
    public String getPageTitle() {
        return I18n.t("survey.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteSurvey(SurveyMinDto dto) {
        new DeleteSurveyDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(SurveyMinDto dto) {
        new SurveyDetailsDialog(fetchFull(dto)).open();
    }

    public void openUpdateDialog(SurveyMinDto dto) {
        new UpdateSurveyDialog(this, service, fetchFull(dto), this::refresh).open();
    }

    public void openManageQuestionsDialog(SurveyMinDto survey) {
        try {
            SurveyDto full = fetchFull(survey);
            new ManageQuestionsDialog(full, () -> {
                try {
                    service.update(full.getId(), full);
                } catch (Exception e) {
                    log.error("Failed to persist survey {} after question changes", full.getId(), e);
                }
                refresh();
            }).open();
        } catch (Exception e) {
            log.warn("Cannot load survey {} for questions management", survey.getId(), e);
        }
    }

    private SurveyDto fetchFull(SurveyMinDto dto) {
        if (dto == null) return null;
        try {
            SurveyDto full = service.findById(dto.getId()).getBody();
            if (full != null) return full;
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
}