package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.RegulationCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.dialog.CreateRegulationDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.dialog.DeleteRegulationDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.dialog.RegulationDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.regulation.dialog.UpdateRegulationDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class RegulationsPanel extends BaseAdministrationPanel<RegulationMinDto> {

    private final RegulationServiceApi service;
    private final AdministrationView parentView;

    public RegulationsPanel(AdministrationView parentView,
                            RegulationServiceApi service,
                            Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Filters — metadata-driven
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
        // NB: RegulationMinDto.status is a Boolean — not an enum.
        // Leaving it out of the hints lets the filter bar pick a boolean
        // control based on the metadata entry ("Boolean" simple name).
        return Map.of(
                "category", IEnumRegulationCategory.Types.class,
                "mode", IEnumRegulationMode.Types.class,
                "scope", IEnumRegulationScopeType.Types.class);
    }

    @Override
    protected List<? extends RegulationMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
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
        return Boolean.TRUE.equals(item.getStatus());
    }

    @Override
    protected List<RegulationMinDto> fetchItems() {
        ResponseEntity<eu.isygoit.dto.common.PaginatedResponseDto<RegulationMinDto>> response =
                service.findAll(0, 1000);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getContent() == null) {
            return List.of();
        }
        return response.getBody().getContent();
    }

    @Override
    protected String getSearchKey(RegulationMinDto item) {
        return item.getKey();
    }

    @Override
    protected boolean configureTable(com.vaadin.flow.component.grid.Grid<RegulationMinDto> grid) {
        grid.addColumn(RegulationMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(RegulationMinDto::getKey).setHeader(I18n.t("grid.col.key")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.category"), RegulationMinDto::getCategory,
                "regulation.category");
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.mode"), RegulationMinDto::getMode, "regulation.mode");
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.scope"), RegulationMinDto::getScopeType,
                "regulation.scopeType");
        grid.addColumn(r -> StudioGridColumns.date(r.getEffectiveFrom())).setHeader(I18n.t("grid.col.start"))
                .setAutoWidth(true);
        StudioGridColumns.activeColumn(grid, I18n.t("grid.col.status"),
                r -> r.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
        table.cardActionsColumn(this::createCard);
        return true;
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