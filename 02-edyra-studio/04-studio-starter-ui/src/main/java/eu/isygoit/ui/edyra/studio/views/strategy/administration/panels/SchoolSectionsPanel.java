package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.enums.IEnumSectionStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.SchoolSectionCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog.CreateSchoolSectionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog.DeleteSchoolSectionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog.SchoolSectionDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog.UpdateSchoolSectionDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class SchoolSectionsPanel extends BaseAdministrationPanel<SchoolSectionMinDto> {

    private final SchoolSectionServiceApi service;
    private final AdministrationView parentView;

    public SchoolSectionsPanel(AdministrationView parentView,
                               SchoolSectionServiceApi service,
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
        return Map.of("status", IEnumSectionStatus.Types.class);
    }

    @Override
    protected List<? extends SchoolSectionMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("school.section.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("school.section.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("school.section.load.error");
    }

    @Override
    protected String getStatusI18nPrefix() {
        return "school.section.filter.status";
    }

    @Override
    protected boolean isActive(SchoolSectionMinDto item) {
        return item.getStatus() == IEnumSectionStatus.Types.ACTIVE;
    }

    @Override
    protected List<SchoolSectionMinDto> fetchItems() {
        ResponseEntity<List<SchoolSectionMinDto>> response = service.findAllList();
        List<SchoolSectionMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? java.util.Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolSectionMinDto::getCode,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(SchoolSectionMinDto item) {
        return item.getName();
    }

    @Override
    protected boolean configureTable(com.vaadin.flow.component.grid.Grid<SchoolSectionMinDto> grid) {
        grid.addColumn(SchoolSectionMinDto::getCode).setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);
        grid.addColumn(SchoolSectionMinDto::getName).setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        StudioGridColumns.activeColumn(grid, I18n.t("grid.col.status"),
                s -> s.getStatus() == IEnumSectionStatus.Types.ACTIVE);
        table.cardActionsColumn(this::createCard);
        return true;
    }

    @Override
    protected Component createCard(SchoolSectionMinDto item) {
        return new SchoolSectionCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolSectionDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolSectionMinDto item) {
        new DeleteSchoolSectionDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolSectionMinDto item) {
        SchoolSectionDto full = fetchFull(item);
        if (full != null) {
            new UpdateSchoolSectionDialog(this, service, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(SchoolSectionMinDto item) {
        SchoolSectionDto full = fetchFull(item);
        if (full != null) {
            new SchoolSectionDetailsViewDialog(full, service).open();
        }
    }

    public void toggleActive(SchoolSectionMinDto section) {
        if (section == null) return;
        SchoolSectionDto full = fetchFull(section);
        if (full == null) return;
        full.setStatus(full.getStatus() == IEnumSectionStatus.Types.ACTIVE
                ? IEnumSectionStatus.Types.INACTIVE
                : IEnumSectionStatus.Types.ACTIVE);
        ResponseEntity<SchoolSectionDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("school.section.error.toggle", response.getStatusCode()));
    }

    private SchoolSectionDto fetchFull(SchoolSectionMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<SchoolSectionDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }
}