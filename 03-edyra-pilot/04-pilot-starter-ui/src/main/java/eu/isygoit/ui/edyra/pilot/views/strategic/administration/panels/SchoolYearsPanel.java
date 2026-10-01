package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.filters.StatusFilter;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.SchoolYearCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.CreateSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.DeleteSchoolYearDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.SchoolYearDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog.UpdateSchoolYearDialog;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class SchoolYearsPanel extends BaseAdministrationPanel<SchoolYearMinDto> {

    private final SchoolYearFacadeServiceApi service;
    private final AdministrationView parentView;

    private StatusFilter selectedStatus = StatusFilter.ALL;

    public SchoolYearsPanel(AdministrationView parentView,
                            SchoolYearFacadeServiceApi service,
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
        bar.addStatusFilter(getStatusI18nPrefix(), v -> selectedStatus = v);
        return bar;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("school.year.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("school.year.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("school.year.load.error");
    }

    @Override
    protected String getStatusI18nPrefix() {
        return "school.year.filter.status";
    }

    @Override
    protected boolean isActive(SchoolYearMinDto item) {
        return item.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
    }

    @Override
    protected List<SchoolYearMinDto> fetchItems() {
        ResponseEntity<List<SchoolYearMinDto>> response = service.findAllList();
        List<SchoolYearMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        items = applyStatusFilter(items, selectedStatus);

        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolYearMinDto::getStartDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(SchoolYearMinDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(SchoolYearMinDto item) {
        return new SchoolYearCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolYearDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolYearMinDto item) {
        new DeleteSchoolYearDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolYearMinDto item) {
        SchoolYearDto full = fetchFull(item);
        if (full != null) {
            new UpdateSchoolYearDialog(this, service, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(SchoolYearMinDto item) {
        SchoolYearDto full = fetchFull(item);
        if (full != null) {
            new SchoolYearDetailsViewDialog(full, service).open();
        }
    }

    public void toggleActive(SchoolYearMinDto year) {
        if (year == null) return;
        SchoolYearDto full = fetchFull(year);
        if (full == null) return;
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? IEnumEnabledBinaryStatus.Types.DISABLED : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<SchoolYearDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("school.year.error.toggle", response.getStatusCode()));
    }

    private SchoolYearDto fetchFull(SchoolYearMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<SchoolYearDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }
}