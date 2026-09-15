package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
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

public class SchoolYearsPanel extends BaseAdministrationPanel<SchoolYearDto> {

    private final SchoolYearFacadeServiceApi service;
    private final AdministrationView parentView;

    // ─── Filter state ──────────────────────────────────────────────
    private StatusFilter selectedStatus = StatusFilter.ALL;
    private ComboBox<StatusFilter> statusFilter;

    public SchoolYearsPanel(AdministrationView parentView,
                            SchoolYearFacadeServiceApi service,
                            Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override protected String getSearchPlaceholder()  { return I18n.t("school.year.search.placeholder"); }
    @Override protected String getAddButtonLabel()     { return I18n.t("school.year.create.button"); }
    @Override protected String getLoadErrorMessage()   { return I18n.t("school.year.load.error"); }
    @Override protected String getStatusI18nPrefix()   { return "school.year.filter.status"; }
    @Override protected boolean isActive(SchoolYearDto item) {
        return Boolean.TRUE.equals(item.getActive());
    }

    @Override
    protected Component buildAdditionalFilters() {
        statusFilter = buildStatusFilter(v -> selectedStatus = v);
        return buildFilterBar(
                statusFilter,
                buildClearFiltersButton(this::resetFilters));
    }

    private void resetFilters() {
        selectedStatus = StatusFilter.ALL;
        if (statusFilter != null) {
            statusFilter.setValue(StatusFilter.ALL);
        }
    }

    @Override
    protected List<SchoolYearDto> fetchItems() {
        ResponseEntity<List<SchoolYearDto>> response = service.findAllList();
        List<SchoolYearDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        items = applyStatusFilter(items, selectedStatus);

        // Sort by startDate descending (most recent first); nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolYearDto::getStartDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override protected String getSearchKey(SchoolYearDto item) {
        return item.getName();
    }

    @Override protected Component createCard(SchoolYearDto item) {
        return new SchoolYearCard(parentView, item, this::refresh);
    }

    @Override protected void openCreateDialog() {
        new CreateSchoolYearDialog(this, service, this::refresh).open();
    }

    @Override public void deleteItem(SchoolYearDto item) {
        new DeleteSchoolYearDialog(this, service, item, this::refresh).open();
    }

    @Override public void updateItem(SchoolYearDto item) {
        new UpdateSchoolYearDialog(this, service, item, this::refresh).open();
    }

    @Override public void viewItem(SchoolYearDto item) {
        new SchoolYearDetailsViewDialog(item, service).open();
    }

    // ==================================================================
    // Toggle active — called by the card
    // ==================================================================

    public void toggleActive(SchoolYearDto year) {
        if (year == null) return;
        year.setActive(!Boolean.TRUE.equals(year.getActive()));
        ResponseEntity<SchoolYearDto> response = service.update(year.getId(), year);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            showError(I18n.t("school.year.error.toggle", response.getStatusCode()));
        }
    }
}