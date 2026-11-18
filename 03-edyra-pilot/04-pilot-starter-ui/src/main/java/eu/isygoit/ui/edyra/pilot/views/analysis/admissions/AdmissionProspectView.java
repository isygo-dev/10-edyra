package eu.isygoit.ui.edyra.pilot.views.analysis.admissions;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.AdmissionProspectActivityServiceApi;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.dto.data.AdmissionProspectStatsDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.ManagementViewModeSwitch;
import eu.isygoit.ui.common.component.StatCard;
import eu.isygoit.ui.common.component.StatCardGrid;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.AdmissionProspectDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.ChangeProspectStageDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.ConvertProspectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.CreateAdmissionProspectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.DeleteAdmissionProspectDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.MarkProspectLostDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.admissions.dialog.UpdateAdmissionProspectDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EDYRA Pilot — admission prospects: the pipeline from first inquiry to enrollment (server-side pagination).
 *
 * <p>A strip above the list shows the counters of the pipeline (open, converted, lost, overdue follow-ups, and the
 * open prospects of each stage). The enum criteria {@code currentStage} and {@code status} are resolved through
 * per-field hints, so the filter bar offers combos for them. The stage and the status are moved by the workflow
 * dialogs only; the generic edit dialog never changes them. A board mode (Kanban) shows every prospect in one column
 * per stage, then converted and lost, and moves a prospect by drag and drop through the same dialogs.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/admissions", layout = EdyraPilotMainLayout.class)
public class AdmissionProspectView extends AbstractPaginatedView<AdmissionProspectMinDto> {

    private final AdmissionProspectServiceApi service;
    private final AdmissionProspectActivityServiceApi activityService;
    private final AdmissionLookups lookups;
    private final AdmissionProspectGroupServiceApi groupService;

    private final StatCard openCard = new StatCard(VaadinIcon.GROUP, StatCard.Variant.PRIMARY,
            I18n.t("admission.prospect.stats.open"), "-");
    private final StatCard convertedCard = new StatCard(VaadinIcon.ACADEMY_CAP, StatCard.Variant.SUCCESS,
            I18n.t("admission.prospect.stats.converted"), "-");
    private final StatCard lostCard = new StatCard(VaadinIcon.BAN, StatCard.Variant.NEUTRAL,
            I18n.t("admission.prospect.stats.lost"), "-");
    private final StatCard overdueCard = new StatCard(VaadinIcon.CLOCK, StatCard.Variant.WARNING,
            I18n.t("admission.prospect.stats.overdue"), "-");
    private final Map<IEnumAdmissionStage.Types, StatCard> stageCards = new EnumMap<>(IEnumAdmissionStage.Types.class);
    private AdmissionProspectBoard board;
    private boolean boardActive;

    @Autowired
    public AdmissionProspectView(AdmissionProspectServiceApi service,
                                 AdmissionProspectActivityServiceApi activityService,
                                 AdmissionProspectGroupServiceApi groupService,
                                 StaffServiceApi staffService,
                                 SchoolLevelServiceApi levelService) {
        this.service = service;
        this.activityService = activityService;
        this.groupService = groupService;
        this.lookups = AdmissionLookups.load(staffService, levelService, groupService);
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            stageCards.put(stage, new StatCard(VaadinIcon.FLAG, StatCard.Variant.NEUTRAL,
                    I18n.t("admission.stage." + stage.name()), "-"));
        }
        initPaginatedView();
    }

    public AdmissionLookups lookups() {
        return lookups;
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract — fetch / render / filter / create
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<AdmissionProspectMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends AdmissionProspectMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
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
    protected Component renderItem(AdmissionProspectMinDto item) {
        return new AdmissionProspectCard(this, item);
    }

    @Override
    protected boolean configureGrid(Grid<AdmissionProspectMinDto> grid) {
        grid.addColumn(AdmissionProspectMinDto::getFullName).setHeader(I18n.t("admission.prospect.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(AdmissionProspectMinDto::getCohort).setHeader(I18n.t("admission.prospect.col.cohort"))
                .setAutoWidth(true);
        grid.addColumn(AdmissionProspectMinDto::getSource).setHeader(I18n.t("admission.prospect.col.source"))
                .setAutoWidth(true);
        grid.addColumn(AdmissionProspectMinDto::getCampaign).setHeader(I18n.t("admission.prospect.col.campaign"))
                .setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("admission.prospect.col.stage"),
                AdmissionProspectMinDto::getCurrentStage, "admission.stage");
        PilotGridColumns.tagColumn(grid, I18n.t("admission.prospect.col.status"),
                AdmissionProspectMinDto::getStatus, "admission.prospect.status");
        grid.addColumn(prospect -> lookups.staffLabel(prospect.getOwner()))
                .setHeader(I18n.t("admission.prospect.col.owner")).setAutoWidth(true);
        grid.addColumn(prospect -> PilotGridColumns.date(prospect.getNextFollowUpDate()))
                .setHeader(I18n.t("admission.prospect.col.follow.up")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(AdmissionProspectMinDto prospect, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String lower = search.toLowerCase();
        return contains(prospect.getFullName(), lower)
                || contains(prospect.getContactEmail(), lower)
                || contains(prospect.getContactPhone(), lower)
                || contains(prospect.getCohort(), lower)
                || contains(prospect.getSource(), lower)
                || contains(prospect.getCampaign(), lower)
                || contains(lookups.staffLabel(prospect.getOwner()), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        lookups.reloadGroups(groupService);
        AdmissionDialogs.open(() -> new CreateAdmissionProspectDialog(this, service, lookups, this::refresh));
    }

    // ══════════════════════════════════════════════════════════════
    //  Pipeline strip + filter bar
    // ══════════════════════════════════════════════════════════════

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar(
                fetchCriteriaMetadata(),
                List.of(),
                Map.of(
                        "currentStage", IEnumAdmissionStage.Types.class,
                        "status", IEnumProspectStatus.Types.class,
                        "gender", IEnumGender.Types.class,
                        "lostReason", IEnumProspectLostReason.Types.class
                ));
        bar.setEnumLabelPrefix("currentStage", "admission.stage");
        bar.setEnumLabelPrefix("status", "admission.prospect.status");
        bar.setEnumLabelPrefix("gender", "student.gender");
        bar.setEnumLabelPrefix("lostReason", "admission.lost.reason");
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    /**
     * The counters of the pipeline, above the toolbar, in the one shared stat grid (it spans the whole width of the
     * panel): prospects per status, then open prospects per stage.
     */
    @Override
    protected Component buildPreToolbarContent() {
        List<StatCard> cards = new ArrayList<>(List.of(openCard, convertedCard, lostCard, overdueCard));
        cards.addAll(stageCards.values());
        return new StatCardGrid(cards.toArray(new StatCard[0]));
    }

    @Override
    protected void onPageLoaded() {
        loadStats();
        if (boardActive) {
            showBoard();
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  Board mode (Kanban): one column per stage, drag & drop to move a prospect
    // ══════════════════════════════════════════════════════════════

    @Override
    protected void configureViewModes(ManagementViewModeSwitch switchBar) {
        switchBar.addMode("board", VaadinIcon.TASKS, "common.view.board", this::toggleBoard);
    }

    private void toggleBoard(boolean on) {
        boardActive = on;
        customModeActive = on;
        if (on) {
            showBoard();
        } else {
            if (board != null) {
                board.setVisible(false);
            }
            applyLocalFilter();
            paginationBar.update(currentPage, totalPages, totalElements, pageSize);
        }
    }

    private void showBoard() {
        if (board == null) {
            board = new AdmissionProspectBoard(lookups, this::requestMove, this::convert, this::markAsLost,
                    this::openDetailsDialog, this::changeStage);
        }
        if (board.getParent().isEmpty()) {
            // right after the cards, inside the same panel
            cardsContainer.getParent().ifPresent(parent -> {
                var element = parent.getElement();
                element.insertChild(element.indexOfChild(cardsContainer.getElement()) + 1, board.getElement());
            });
        }
        cardsContainer.setVisible(false);
        grid.setVisible(false);
        paginationBar.setVisible(false);
        board.setVisible(true);
        loadBoard();
    }

    /**
     * The board shows every prospect (not one page), narrowed by the search field.
     */
    private void loadBoard() {
        try {
            var response = service.findAllList();
            List<AdmissionProspectMinDto> all = response == null || response.getBody() == null
                    ? List.of() : response.getBody();
            String search = searchField.getValue();
            board.setProspects(all.stream().filter(item -> matchesSearch(item, search)).toList());
        } catch (Exception failure) {
            log.warn("Cannot load the admission board", failure);
            AppNotifications.error(I18n.t(getLoadErrorKey(), extractErrorMessage(failure)));
        }
    }

    /**
     * A card was dropped on a later stage: ask for that move through the usual stage dialog.
     */
    private void requestMove(AdmissionProspectMinDto prospect, IEnumAdmissionStage.Types target) {
        AdmissionDialogs.open(() -> new ChangeProspectStageDialog(this, service, prospect, this::refresh, target));
    }

    @Override
    protected void onSearchChanged() {
        if (boardActive && board != null) {
            loadBoard();
        } else {
            super.onSearchChanged();
        }
    }

    private void loadStats() {
        try {
            AdmissionProspectStatsDto stats = service.stats();
            openCard.setValue(Long.toString(stats.getOpen()));
            convertedCard.setValue(Long.toString(stats.getConverted()));
            lostCard.setValue(Long.toString(stats.getLost()));
            overdueCard.setValue(Long.toString(stats.getOverdueFollowUps()));
            stageCards.forEach((stage, card) ->
                    card.setValue(Long.toString(stats.getOpenByStage().getOrDefault(stage, 0L))));
        } catch (Exception e) {
            // The counters are informative: the list stays usable when they cannot be loaded.
            log.warn("Cannot load the admission pipeline counters", e);
            for (StatCard card : List.of(openCard, convertedCard, lostCard, overdueCard)) {
                card.setValue("-");
            }
            stageCards.values().forEach(card -> card.setValue("-"));
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"admission-prospect-view"};
    }

    @Override
    protected String getTitleKey() {
        return "admission.prospect.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "admission.prospect.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "admission.prospect.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "admission.prospect.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "admission.prospect.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "admission.prospect.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USER_CHECK;
    }

    @Override
    protected String getLoadErrorKey() {
        return "admission.prospect.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("admission.prospect.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View-level actions (invoked from AdmissionProspectCard)
    // ══════════════════════════════════════════════════════════════

    public void openDetailsDialog(AdmissionProspectMinDto prospect) {
        try {
            var detail = service.detail(prospect.getId());
            AdmissionDialogs.open(() -> new AdmissionProspectDetailsViewDialog(detail, lookups, service, activityService,
                    () -> openDetailsDialog(prospect), this::refresh));
        } catch (Exception e) {
            log.warn("Cannot load the file of prospect {}", prospect.getId(), e);
            showLoadError(e);
        }
    }

    public void openUpdateDialog(AdmissionProspectMinDto prospect) {
        lookups.reloadGroups(groupService);
        AdmissionDialogs.open(() -> new UpdateAdmissionProspectDialog(this, service, lookups, fetchFull(prospect), this::refresh));
    }

    public void changeStage(AdmissionProspectMinDto prospect) {
        AdmissionDialogs.open(() -> new ChangeProspectStageDialog(this, service, prospect, this::refresh));
    }

    public void markAsLost(AdmissionProspectMinDto prospect) {
        AdmissionDialogs.open(() -> new MarkProspectLostDialog(this, service, prospect, this::refresh));
    }

    public void convert(AdmissionProspectMinDto prospect) {
        AdmissionDialogs.open(() -> new ConvertProspectDialog(this, service, prospect, this::refresh));
    }

    public void deleteProspect(AdmissionProspectMinDto prospect) {
        AdmissionDialogs.open(() -> new DeleteAdmissionProspectDialog(this, service, prospect, this::refresh));
    }

    private AdmissionProspectDto fetchFull(AdmissionProspectMinDto prospect) {
        try {
            var response = service.findById(prospect.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load prospect {} details", prospect.getId(), e);
        }
        return AdmissionProspectDto.builder()
                .id(prospect.getId())
                .groupId(prospect.getGroupId())
                .cohort(prospect.getCohort())
                .source(prospect.getSource())
                .campaign(prospect.getCampaign())
                .inquiryDate(prospect.getInquiryDate())
                .firstName(prospect.getFirstName())
                .lastName(prospect.getLastName())
                .contactEmail(prospect.getContactEmail())
                .contactPhone(prospect.getContactPhone())
                .currentStage(prospect.getCurrentStage())
                .status(prospect.getStatus())
                .owner(prospect.getOwner())
                .nextFollowUpDate(prospect.getNextFollowUpDate())
                .build();
    }

    private void showLoadError(Exception e) {
        com.vaadin.flow.component.notification.Notification
                .show(I18n.t("admission.prospect.view.load.error", e.getMessage()), 4000,
                        com.vaadin.flow.component.notification.Notification.Position.BOTTOM_END)
                .addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_ERROR);
    }
}
