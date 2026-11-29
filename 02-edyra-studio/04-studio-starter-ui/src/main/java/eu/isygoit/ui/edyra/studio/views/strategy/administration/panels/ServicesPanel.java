package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumServiceType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.service.ServiceCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog.CreateServiceDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog.DeleteServiceDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog.ServiceDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog.UpdateServiceDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.*;

@Slf4j
public class ServicesPanel extends BaseAdministrationPanel<ServiceMinDto> {

    private final AdministrationView parentView;
    private final ServiceFacadeServiceApi service;
    private final DepartmentFacadeServiceApi departmentService;

    public ServicesPanel(AdministrationView parentView,
                         ServiceFacadeServiceApi service,
                         DepartmentFacadeServiceApi departmentService,
                         Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
        this.departmentService = departmentService;
    }

    // ──────────────────────────────────────────────────────────────
    // Filters — department ComboBox + criteria FilterBar, in one row
    // ──────────────────────────────────────────────────────────────

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar(fetchCriteriaMetadata(), List.of(), getEnumHints());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);

        HorizontalLayout wrapper = new HorizontalLayout(bar);
        wrapper.setAlignItems(FlexComponent.Alignment.CENTER);
        wrapper.setSpacing(true);
        wrapper.setWidthFull();
        return wrapper;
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
                "serviceType", IEnumServiceType.Types.class);
    }

    @Override
    protected List<? extends ServiceMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
    }

    // ──────────────────────────────────────────────────────────────
    // Base contract
    // ──────────────────────────────────────────────────────────────

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("service.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("service.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("service.load.error");
    }

    @Override
    protected String getStatusI18nPrefix() {
        return "service.filter.status";
    }

    @Override
    protected boolean isActive(ServiceMinDto item) {
        return item.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
    }

    @Override
    protected List<ServiceMinDto> fetchItems() {
        ResponseEntity<List<ServiceMinDto>> response = service.findAllList();
        List<ServiceMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        return items.stream()
                .sorted(Comparator.comparing(ServiceMinDto::getName,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(ServiceMinDto item) {
        return item.getName();
    }

    @Override
    protected boolean configureTable(Grid<ServiceMinDto> grid) {
        grid.addColumn(ServiceMinDto::getCode).setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);
        grid.addColumn(ServiceMinDto::getName).setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(s -> I18n.t("service.type." + s.getServiceType()))
                .setHeader(I18n.t("grid.col.type")).setAutoWidth(true);
        grid.addColumn(s -> departmentName(s.getDepartmentCode()))
                .setHeader(I18n.t("grid.col.department")).setAutoWidth(true);
        StudioGridColumns.activeColumn(grid, I18n.t("grid.col.status"),
                s -> s.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
        table.cardActionsColumn(this::createCard);
        return true;
    }

    @Override
    protected Component createCard(ServiceMinDto item) {
        return new ServiceCard(parentView, this, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateServiceDialog(this, service, departmentService, this::refresh).open();
    }

    @Override
    public void deleteItem(ServiceMinDto item) {
        new DeleteServiceDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(ServiceMinDto item) {
        ServiceDto full = fetchFull(item);
        if (full != null) {
            new UpdateServiceDialog(this, service, departmentService, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(ServiceMinDto item) {
        ServiceDto full = fetchFull(item);
        if (full != null) new ServiceDetailsViewDialog(full, service).open();
    }

    public void toggleActive(ServiceMinDto svc) {
        if (svc == null) return;
        ServiceDto full = fetchFull(svc);
        if (full == null) return;
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                ? IEnumEnabledBinaryStatus.Types.DISABLED
                : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<ServiceDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("service.error.toggle", response.getStatusCode()));
    }

    private ServiceDto fetchFull(ServiceMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<ServiceDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }

    private String departmentName(String code) {
        if (code == null) return I18n.t("service.department.unassigned");
        var all = departmentService.findAllList();
        if (all.getStatusCode().is2xxSuccessful() && all.getBody() != null) {
            return all.getBody().stream()
                    .filter(d -> Objects.equals(d.getCode(), code))
                    .map(DepartmentMinDto::getName)
                    .findFirst().orElse(code);
        }
        return code;
    }
}