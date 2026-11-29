package eu.isygoit.ui.edyra.studio.views.communication.surveys;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EDYRA Studio — Enquêtes (pagination côté serveur).
 * <p>
 * Metadata-driven filter bar. The single enum criterion ({@code status})
 * is resolved through a per-field hint; {@code startDate} and
 * {@code endDate} render as DateTimePickers.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/surveys", layout = EdyraStudioMainLayout.class)
@PermitAll
public class SurveyView extends AbstractPaginatedView<SurveyMinDto> {

    private final SurveyServiceApi service;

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
    protected PaginatedResponseDto<? extends SurveyMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = service.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception e) {
            log.warn("Cannot load criteria metadata", e);
        }
        return new LinkedHashMap<>();
    }

    @Override
    protected Component renderItem(SurveyMinDto item) {
        return new SurveyCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<SurveyMinDto> grid) {
        grid.addColumn(SurveyMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(SurveyMinDto::getTitle).setHeader(I18n.t("grid.col.title")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        grid.addColumn(s -> StudioGridColumns.dateTime(s.getStartDate())).setHeader(I18n.t("grid.col.start"))
                .setAutoWidth(true);
        grid.addColumn(s -> StudioGridColumns.dateTime(s.getEndDate())).setHeader(I18n.t("grid.col.end"))
                .setAutoWidth(true);
        grid.addColumn(SurveyMinDto::getTotalResponses).setHeader(I18n.t("grid.col.responses")).setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), SurveyMinDto::getStatus, "survey.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(SurveyMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getTitle(), lower) || contains(s.getCode(), lower);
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
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "status", IEnumSurveyStatus.Types.class
                ));
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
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
        // NOTE: figures are page-level — replace with a /stats endpoint for real totals.
        long total = currentItems.size();
        long active = currentItems.stream()
                .filter(s -> s.getStatus() == IEnumSurveyStatus.Types.ACTIVE).count();
        long closed = currentItems.stream()
                .filter(s -> s.getStatus() == IEnumSurveyStatus.Types.CLOSED).count();
        long draft = currentItems.stream()
                .filter(s -> s.getStatus() == IEnumSurveyStatus.Types.DRAFT).count();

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

    @Override
    protected String getTitleKey() {
        return "survey.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "survey.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "survey.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "survey.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "survey.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "survey.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CLIPBOARD;
    }

    @Override
    protected String getLoadErrorKey() {
        return "survey.load.error";
    }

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
        SurveyDto full = fetchFull(dto);
        if (full != null) {
            openDetailsDialogInternal(full);
        }
    }

    /**
     * Opens the details dialog with the "Manage questions" button wired to
     * {@link #openManageFromDetails(SurveyDto)}. After the manage dialog
     * closes (OK or Cancel), the details dialog is reopened with fresh data.
     */
    private void openDetailsDialogInternal(SurveyDto full) {
        new SurveyDetailsDialog(full, () -> openManageFromDetails(full)).open();
    }

    /**
     * Opens the manage dialog. On OK, the survey (with its questions) is
     * saved. When the manage dialog closes — whether or not the user saved —
     * the details dialog is reopened with fresh data from the backend.
     */
    private void openManageFromDetails(SurveyDto full) {
        ManageQuestionsDialog manage = new ManageQuestionsDialog(full, () -> {
            try {
                var response = service.update(full.getId(), full);
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    log.error("Failed to persist survey {} after question changes: {}",
                            full.getId(),
                            response == null ? "no response" : "HTTP " + response.getStatusCode());
                } else {
                    refresh();
                }
            } catch (Exception e) {
                log.error("Failed to persist survey {} after question changes", full.getId(), e);
            }
        });
        // Reopen the details dialog whenever the manage dialog closes,
        // regardless of save or cancel — the user always lands back on the
        // details view instead of a bare grid.
        manage.addOpenedChangeListener(e -> {
            if (!e.isOpened()) {
                openDetailsDialogInternal(fetchFull(full));
            }
        });
        manage.open();
    }

    public void openUpdateDialog(SurveyMinDto dto) {
        new UpdateSurveyDialog(this, service, fetchFull(dto), this::refresh).open();
    }

    public void openManageQuestionsDialog(SurveyMinDto survey) {
        try {
            SurveyDto full = fetchFull(survey);
            if (full == null) {
                log.warn("Cannot load survey {} for questions management", survey.getId());
                return;
            }
            new ManageQuestionsDialog(full, () -> {
                try {
                    // Save the survey with its questions in one request — same
                    // save action as the create/update dialog. The backend
                    // cascade persists questions first, then the survey.
                    var response = service.update(full.getId(), full);
                    if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                        log.error("Failed to persist survey {} after question changes: {}",
                                full.getId(),
                                response == null ? "no response" : "HTTP " + response.getStatusCode());
                    } else {
                        refresh();
                    }
                } catch (Exception e) {
                    log.error("Failed to persist survey {} after question changes",
                            full.getId(), e);
                }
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