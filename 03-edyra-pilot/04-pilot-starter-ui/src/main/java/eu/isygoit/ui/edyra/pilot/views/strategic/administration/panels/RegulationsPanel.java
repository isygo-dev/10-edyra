package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.i18n.I18n;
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

    // ─── Filter state — null means "no filter" ─────────────────────
    private IEnumRegulationCategory.Types filterCategory;
    private IEnumRegulationMode.Types     filterMode;
    private IEnumRegulationScopeType.Types filterScope;
    private StatusFilter                   filterStatus = StatusFilter.ALL;

    // ─── Filter UI ─────────────────────────────────────────────────
    private ComboBox<IEnumRegulationCategory.Types> categoryFilter;
    private ComboBox<IEnumRegulationMode.Types>     modeFilter;
    private ComboBox<IEnumRegulationScopeType.Types> scopeFilter;
    private ComboBox<StatusFilter>                   statusFilter;

    public RegulationsPanel(AdministrationView parentView,
                            RegulationServiceApi service,
                            Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override protected String getSearchPlaceholder() { return I18n.t("regulation.search.placeholder"); }
    @Override protected String getAddButtonLabel()    { return I18n.t("regulation.create.button"); }
    @Override protected String getLoadErrorMessage()  { return I18n.t("regulation.load.error"); }
    @Override protected String getStatusI18nPrefix()  { return "regulation.filter.status"; }
    @Override protected boolean isActive(RegulationMinDto item) {
        return Boolean.TRUE.equals(item.getActive());
    }

    @Override
    protected Component buildAdditionalFilters() {
        categoryFilter = buildEnumFilter(
                I18n.t("regulation.filter.category"),
                IEnumRegulationCategory.Types.values(),
                v -> filterCategory = v);

        modeFilter = buildEnumFilter(
                I18n.t("regulation.filter.mode"),
                IEnumRegulationMode.Types.values(),
                v -> filterMode = v);

        scopeFilter = buildEnumFilter(
                I18n.t("regulation.filter.scope"),
                IEnumRegulationScopeType.Types.values(),
                v -> filterScope = v);

        statusFilter = buildStatusFilter(v -> filterStatus = v);

        return buildFilterBar(
                categoryFilter, modeFilter, scopeFilter, statusFilter,
                buildClearFiltersButton(this::resetFilters));
    }

    private void resetFilters() {
        filterCategory = null;
        filterMode = null;
        filterScope = null;
        filterStatus = StatusFilter.ALL;

        if (categoryFilter != null) categoryFilter.clear();
        if (modeFilter != null)     modeFilter.clear();
        if (scopeFilter != null)    scopeFilter.clear();
        if (statusFilter != null)   statusFilter.setValue(StatusFilter.ALL);
    }

    // ==================================================================
    // Data
    // ==================================================================

    @Override
    protected List<RegulationMinDto> fetchItems() {
        ResponseEntity<PaginatedResponseDto<RegulationMinDto>> response =
                service.findAll(0, 1000);

        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getContent() == null) {
            return Collections.emptyList();
        }

        Predicate<RegulationMinDto> predicate = buildPredicate();
        return response.getBody().getContent().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    private Predicate<RegulationMinDto> buildPredicate() {
        return r -> {
            if (filterCategory != null && r.getCategory() != filterCategory) return false;
            if (filterMode != null && r.getMode() != filterMode) return false;
            if (filterScope != null && r.getScopeType() != filterScope) return false;
            if (filterStatus != StatusFilter.ALL) {
                boolean active = Boolean.TRUE.equals(r.getActive());
                if (active != (filterStatus == StatusFilter.ACTIVE)) return false;
            }
            return true;
        };
    }

    @Override protected String getSearchKey(RegulationMinDto item) {
        return item.getKey();
    }

    @Override protected Component createCard(RegulationMinDto item) {
        return new RegulationCard(parentView, item, this::refresh);
    }

    // ==================================================================
    // CRUD wiring
    // ==================================================================

    @Override protected void openCreateDialog() {
        new CreateRegulationDialog(this, service, this::refresh).open();
    }

    @Override public void deleteItem(RegulationMinDto minDto) {
        new DeleteRegulationDialog(this, service, minDto, this::refresh).open();
    }

    @Override public void updateItem(RegulationMinDto minDto) {
        RegulationDto fullDto = fetchFull(minDto);
        if (fullDto == null) return;
        new UpdateRegulationDialog(this, service, fullDto, this::refresh).open();
    }

    @Override public void viewItem(RegulationMinDto item) {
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