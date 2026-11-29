package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.enums.IEnumDepartmentType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.department.DepartmentCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog.CreateDepartmentDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog.DeleteDepartmentDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog.DepartmentDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog.UpdateDepartmentDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class DepartmentsPanel extends BaseAdministrationPanel<DepartmentMinDto> {

    private final AdministrationView parentView;
    private final DepartmentFacadeServiceApi service;
    private final ServiceFacadeServiceApi serviceService;
    private final SchoolSiteServiceApi schoolSiteService;

    public DepartmentsPanel(AdministrationView parentView,
                            DepartmentFacadeServiceApi service,
                            ServiceFacadeServiceApi serviceService,
                            SchoolSiteServiceApi schoolSiteService,
                            Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
        this.serviceService = serviceService;
        this.schoolSiteService = schoolSiteService;
    }

    // ──────────────────────────────────────────────────────────────
    // Filters
    // ──────────────────────────────────────────────────────────────

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar(fetchCriteriaMetadata(), List.of(), getEnumHints());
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
                "departmentType", IEnumDepartmentType.Types.class);
    }

    @Override
    protected List<? extends DepartmentMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
    }

    // ──────────────────────────────────────────────────────────────
    // Base contract
    // ──────────────────────────────────────────────────────────────

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("department.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("department.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("department.load.error");
    }

    @Override
    protected String getStatusI18nPrefix() {
        return "department.filter.status";
    }

    @Override
    protected boolean isActive(DepartmentMinDto item) {
        return item.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
    }

    @Override
    protected List<DepartmentMinDto> fetchItems() {
        ResponseEntity<List<DepartmentMinDto>> response = service.findAllList();
        List<DepartmentMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? java.util.Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();
        return items.stream()
                .sorted(Comparator.comparing(DepartmentMinDto::getName,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(DepartmentMinDto item) {
        return item.getName();
    }

    @Override
    protected boolean configureTable(Grid<DepartmentMinDto> grid) {
        grid.addColumn(DepartmentMinDto::getCode).setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);
        grid.addColumn(DepartmentMinDto::getName).setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(d -> I18n.t("department.type." + d.getDepartmentType()))
                .setHeader(I18n.t("grid.col.type")).setAutoWidth(true);
        grid.addColumn(DepartmentMinDto::getResponsibleStaffCode)
                .setHeader(I18n.t("grid.col.responsible")).setAutoWidth(true);
        StudioGridColumns.activeColumn(grid, I18n.t("grid.col.status"),
                d -> d.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
        table.cardActionsColumn(this::createCard);
        return true;
    }

    @Override
    protected Component createCard(DepartmentMinDto item) {
        return new DepartmentCard(parentView, this, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateDepartmentDialog(this, service, serviceService, schoolSiteService, this::refresh).open();
    }

    @Override
    public void deleteItem(DepartmentMinDto item) {
        new DeleteDepartmentDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(DepartmentMinDto item) {
        DepartmentDto full = fetchFull(item);
        if (full != null) {
            new UpdateDepartmentDialog(this, service, serviceService, schoolSiteService, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(DepartmentMinDto item) {
        DepartmentDto full = fetchFull(item);
        if (full != null) new DepartmentDetailsViewDialog(full, service).open();
    }

    public void toggleActive(DepartmentMinDto department) {
        if (department == null) return;
        DepartmentDto full = fetchFull(department);
        if (full == null) return;
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                ? IEnumEnabledBinaryStatus.Types.DISABLED
                : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<DepartmentDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("department.error.toggle", response.getStatusCode()));
    }

    /**
     * Opens the Services tab.
     */
    public void openServicesTab() {
        parentView.switchToServicesTab();
    }

    private DepartmentDto fetchFull(DepartmentMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<DepartmentDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }
}