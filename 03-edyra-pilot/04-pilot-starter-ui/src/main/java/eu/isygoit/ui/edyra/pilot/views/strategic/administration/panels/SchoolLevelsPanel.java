package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.UpdateSchoolLevelDialog;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class SchoolLevelsPanel extends BaseAdministrationPanel<SchoolLevelDto> {

    private final SchoolLevelFacadeServiceApi service;
    private final AdministrationView parentView;

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumSchoolCycle.Group selectedGroup;
    private IEnumSchoolCycle.Types selectedCycle;
    private StatusFilter selectedStatus = StatusFilter.ALL;

    // ─── Filter UI ─────────────────────────────────────────────────
    private ComboBox<IEnumSchoolCycle.Group> groupFilter;
    private ComboBox<IEnumSchoolCycle.Types> cycleFilter;
    private ComboBox<StatusFilter> statusFilter;

    public SchoolLevelsPanel(AdministrationView parentView,
                             SchoolLevelFacadeServiceApi service,
                             Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override protected String getSearchPlaceholder()  { return I18n.t("school.level.search.placeholder"); }
    @Override protected String getAddButtonLabel()     { return I18n.t("school.level.create.button"); }
    @Override protected String getLoadErrorMessage()   { return I18n.t("school.level.load.error"); }
    @Override protected String getStatusI18nPrefix()   { return "school.level.filter.status"; }
    @Override protected boolean isActive(SchoolLevelDto item) {
        return Boolean.TRUE.equals(item.getActive());
    }

    @Override
    protected Component buildAdditionalFilters() {
        // Group
        groupFilter = new ComboBox<>(I18n.t("school.level.filter.group"));
        groupFilter.setItems(IEnumSchoolCycle.Group.values());
        groupFilter.setItemLabelGenerator(this::translateGroup);
        groupFilter.setClearButtonVisible(true);
        groupFilter.setPlaceholder(I18n.t("school.level.filter.group.all"));
        groupFilter.setWidth("200px");
        groupFilter.addValueChangeListener(e -> {
            selectedGroup = e.getValue();
            onGroupChanged();
            triggerRefresh();
        });

        // Cycle (dependent on group)
        cycleFilter = new ComboBox<>(I18n.t("school.level.filter.cycle"));
        cycleFilter.setItemLabelGenerator(this::translateCycle);
        cycleFilter.setClearButtonVisible(true);
        cycleFilter.setPlaceholder(I18n.t("school.level.filter.cycle.all"));
        cycleFilter.setWidth("260px");
        cycleFilter.addValueChangeListener(e -> {
            selectedCycle = e.getValue();
            triggerRefresh();
        });
        refreshCycleOptions();

        // Status
        statusFilter = buildStatusFilter(v -> selectedStatus = v);

        return buildFilterBar(
                groupFilter, cycleFilter, statusFilter,
                buildClearFiltersButton(this::resetFilters));
    }

    private void resetFilters() {
        selectedGroup = null;
        selectedCycle = null;
        selectedStatus = StatusFilter.ALL;

        if (groupFilter != null) groupFilter.clear();
        if (cycleFilter != null) cycleFilter.clear();
        if (statusFilter != null) statusFilter.setValue(StatusFilter.ALL);

        refreshCycleOptions();
    }

    /** Narrows the cycle list to the selected group; drops an invalid selection. */
    private void onGroupChanged() {
        List<IEnumSchoolCycle.Types> options = (selectedGroup == null)
                ? Arrays.asList(IEnumSchoolCycle.Types.values())
                : IEnumSchoolCycle.Types.getValuesByGroup(selectedGroup);

        if (selectedCycle != null && !options.contains(selectedCycle)) {
            selectedCycle = null;
            if (cycleFilter != null) cycleFilter.setValue(null);
        }
        if (cycleFilter != null) {
            cycleFilter.setItems(options);
        }
    }

    private void refreshCycleOptions() {
        if (cycleFilter == null) return;
        List<IEnumSchoolCycle.Types> options = (selectedGroup == null)
                ? Arrays.asList(IEnumSchoolCycle.Types.values())
                : IEnumSchoolCycle.Types.getValuesByGroup(selectedGroup);
        cycleFilter.setItems(options);
    }

    // ==================================================================
    // Data
    // ==================================================================

    @Override
    protected List<SchoolLevelDto> fetchItems() {
        ResponseEntity<List<SchoolLevelDto>> response = service.findAllList();
        List<SchoolLevelDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        if (selectedGroup != null) {
            items = items.stream()
                    .filter(i -> i.getCycle() != null && i.getCycle().group() == selectedGroup)
                    .toList();
        }
        if (selectedCycle != null) {
            items = items.stream()
                    .filter(i -> i.getCycle() == selectedCycle)
                    .toList();
        }
        items = applyStatusFilter(items, selectedStatus);

        // Sort by orderIndex ascending; nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolLevelDto::getOrderIndex,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override protected String getSearchKey(SchoolLevelDto item) {
        return item.getName();
    }

    @Override protected Component createCard(SchoolLevelDto item) {
        return new SchoolLevelCard(parentView, item, this::refresh);
    }

    @Override protected void openCreateDialog() {
        new CreateSchoolLevelDialog(this, service, this::refresh).open();
    }

    @Override public void deleteItem(SchoolLevelDto item) {
        new DeleteSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override public void updateItem(SchoolLevelDto item) {
        new UpdateSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override public void viewItem(SchoolLevelDto item) {
        new SchoolLevelDetailsViewDialog(item, service).open();
    }

    // ==================================================================
    // Toggle active
    // ==================================================================

    public void toggleActive(SchoolLevelDto level) {
        if (level == null) return;
        level.setActive(!Boolean.TRUE.equals(level.getActive()));
        ResponseEntity<SchoolLevelDto> response = service.update(level.getId(), level);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            showError(I18n.t("school.level.error.toggle", response.getStatusCode()));
        }
    }

    // ==================================================================
    // Translation helpers
    // ==================================================================

    private String translateGroup(IEnumSchoolCycle.Group group) {
        return I18n.t("school.cycle.group." + group.name().toLowerCase(Locale.ROOT));
    }

    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String cycleKey = "school.cycle." + cycle.name().toLowerCase(Locale.ROOT);
        return I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
    }
}