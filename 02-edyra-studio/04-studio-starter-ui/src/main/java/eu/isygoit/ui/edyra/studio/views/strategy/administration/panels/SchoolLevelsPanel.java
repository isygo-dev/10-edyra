package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog.UpdateSchoolLevelDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class SchoolLevelsPanel extends BaseAdministrationPanel<SchoolLevelMinDto> {

    private final SchoolLevelFacadeServiceApi service;
    private final AdministrationView parentView;

    public SchoolLevelsPanel(AdministrationView parentView,
                             SchoolLevelFacadeServiceApi service,
                             Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Filters — metadata bar only (group and cycle come from the criteria metadata)
    // ==================================================================

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar(
                fetchCriteriaMetadata(),
                List.of(),
                getEnumHints());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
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
    protected Map<String, Class<? extends Enum<?>>> getEnumHints() {
        return Map.of(
                "status", IEnumEnabledBinaryStatus.Types.class,
                "cycle", IEnumSchoolCycle.Types.class,
                "group", IEnumSchoolCycle.Group.class);
    }

    @Override
    protected List<? extends SchoolLevelMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("school.level.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("school.level.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("school.level.load.error");
    }

    @Override
    protected String getStatusI18nPrefix() {
        return "school.level.filter.status";
    }

    @Override
    protected boolean isActive(SchoolLevelMinDto item) {
        return item.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
    }

    @Override
    protected List<SchoolLevelMinDto> fetchItems() {
        ResponseEntity<List<SchoolLevelMinDto>> response = service.findAllList();
        List<SchoolLevelMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        return items.stream()
                .sorted(java.util.Comparator.comparing(
                        SchoolLevelMinDto::getOrderIndex,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    @Override
    protected String getSearchKey(SchoolLevelMinDto item) {
        return item.getName();
    }

    @Override
    protected boolean configureTable(com.vaadin.flow.component.grid.Grid<SchoolLevelMinDto> grid) {
        grid.addColumn(SchoolLevelMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(SchoolLevelMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.cycle"), SchoolLevelMinDto::getCycle, "school.cycle");
        grid.addColumn(SchoolLevelMinDto::getOrderIndex).setHeader(I18n.t("grid.col.order")).setAutoWidth(true);
        StudioGridColumns.activeColumn(grid, I18n.t("grid.col.status"),
                l -> l.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
        table.cardActionsColumn(this::createCard);
        return true;
    }

    @Override
    protected Component createCard(SchoolLevelMinDto item) {
        return new SchoolLevelCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolLevelDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolLevelMinDto item) {
        new DeleteSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolLevelMinDto item) {
        SchoolLevelDto full = fetchFull(item);
        if (full != null) {
            new UpdateSchoolLevelDialog(this, service, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(SchoolLevelMinDto item) {
        SchoolLevelDto full = fetchFull(item);
        if (full != null) {
            new SchoolLevelDetailsViewDialog(full, service).open();
        }
    }

    public void toggleActive(SchoolLevelMinDto level) {
        if (level == null) return;
        SchoolLevelDto full = fetchFull(level);
        if (full == null) return;
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                ? IEnumEnabledBinaryStatus.Types.DISABLED
                : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<SchoolLevelDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("school.level.error.toggle", response.getStatusCode()));
    }

    private SchoolLevelDto fetchFull(SchoolLevelMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<SchoolLevelDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }

    private String translateGroup(IEnumSchoolCycle.Group group) {
        return I18n.t("school.cycle.group." + group.name());
    }

    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String cycleKey = "school.cycle." + cycle.name();
        return I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
    }
}