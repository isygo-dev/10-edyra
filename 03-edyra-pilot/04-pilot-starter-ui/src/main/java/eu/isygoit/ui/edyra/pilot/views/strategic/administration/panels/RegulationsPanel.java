package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.filters.StatusFilter;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.RegulationCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.CreateRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.DeleteRegulationDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.RegulationDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog.UpdateRegulationDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Slf4j
public class RegulationsPanel extends BaseAdministrationPanel<RegulationMinDto> {

    private final RegulationServiceApi service;
    private final AdministrationView parentView;

    private IEnumRegulationCategory.Types filterCategory;
    private IEnumRegulationMode.Types filterMode;
    private IEnumRegulationScopeType.Types filterScope;
    private StatusFilter filterStatus = StatusFilter.ALL;

    public RegulationsPanel(AdministrationView parentView,
                            RegulationServiceApi service,
                            Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Filters
    // ==================================================================

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.<IEnumRegulationCategory.Types>addEnumFilter("regulation.filter.category",
                IEnumRegulationCategory.Types.values(), v -> filterCategory = v);
        bar.<IEnumRegulationMode.Types>addEnumFilter("regulation.filter.mode",
                IEnumRegulationMode.Types.values(), v -> filterMode = v);
        bar.<IEnumRegulationScopeType.Types>addEnumFilter("regulation.filter.scope",
                IEnumRegulationScopeType.Types.values(), v -> filterScope = v);
        bar.addStatusFilter(getStatusI18nPrefix(), v -> filterStatus = v);

        return bar;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("regulation.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("regulation.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("regulation.load.error");
    }

    @Override
    protected String getStatusI18nPrefix() {
        return "regulation.filter.status";
    }

    @Override
    protected boolean isActive(RegulationMinDto item) {
        return item.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
    }

    @Override
    protected List<RegulationMinDto> fetchItems() {
        ResponseEntity<PaginatedResponseDto<RegulationMinDto>> response = service.findAll(0, 1000);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getContent() == null) {
            return Collections.emptyList();
        }
        Predicate<RegulationMinDto> predicate = buildPredicate();
        return response.getBody().getContent().stream().filter(predicate).collect(Collectors.toList());
    }

    private Predicate<RegulationMinDto> buildPredicate() {
        return r -> {
            if (filterCategory != null && r.getCategory() != filterCategory) return false;
            if (filterMode != null && r.getMode() != filterMode) return false;
            if (filterScope != null && r.getScopeType() != filterScope) return false;
            if (filterStatus != StatusFilter.ALL) {
                boolean active = Boolean.TRUE.equals(r.getStatus());
                if (active != (filterStatus == StatusFilter.ACTIVE)) return false;
            }
            return true;
        };
    }

    @Override
    protected String getSearchKey(RegulationMinDto item) {
        return item.getKey();
    }

    @Override
    protected Component createCard(RegulationMinDto item) {
        return new RegulationCard(parentView, item, this::refresh);
    }

    // ==================================================================
    // CRUD wiring
    // ==================================================================

    @Override
    protected void openCreateDialog() {
        new CreateRegulationDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(RegulationMinDto minDto) {
        new DeleteRegulationDialog(this, service, minDto, this::refresh).open();
    }

    @Override
    public void updateItem(RegulationMinDto minDto) {
        RegulationDto fullDto = fetchFull(minDto);
        if (fullDto == null) return;
        new UpdateRegulationDialog(this, service, fullDto, this::refresh).open();
    }

    @Override
    public void viewItem(RegulationMinDto item) {
        RegulationDto full = fetchFull(item);
        if (full == null) return;
        new RegulationDetailsViewDialog(full).open();
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private RegulationDto fetchFull(RegulationMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<RegulationDto> response = service.findById(min.getId());
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            return response.getBody();
        }
        log.warn("Unable to fetch full regulation for id={}", min.getId());
        return null;
    }
}