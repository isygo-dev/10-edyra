package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.filters.StatusFilter;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.UpdateSchoolLevelDialog;
import org.springframework.http.ResponseEntity;

import java.util.*;

public class SchoolLevelsPanel extends BaseAdministrationPanel<SchoolLevelMinDto> {

    private final SchoolLevelFacadeServiceApi service;
    private final AdministrationView parentView;

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumSchoolCycle.Group selectedGroup;
    private IEnumSchoolCycle.Types selectedCycle;
    private StatusFilter selectedStatus = StatusFilter.ALL;

    // Kept as a field because the group filter drives it (dependent filter).
    private ComboBox<IEnumSchoolCycle.Types> cycleFilter;

    public SchoolLevelsPanel(AdministrationView parentView,
                             SchoolLevelFacadeServiceApi service,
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

        // Group filter drives the cycle filter below.
        // addObjectFilter() returns an empty ComboBox — it does not infer
        // its items from the enum, so the return value must be captured
        // and fed explicitly (the cycle filter below does exactly this).
        ComboBox<IEnumSchoolCycle.Group> groupFilter = bar.addObjectFilter(
                "school.level.filter.group", "school.level.filter.group.all",
                this::translateGroup,
                v -> {
                    selectedGroup = v;
                    onGroupChanged();
                });
        groupFilter.setItems(IEnumSchoolCycle.Group.values());
        groupFilter.setItemLabelGenerator(this::translateGroup);

        cycleFilter = bar.addObjectFilter(
                "school.level.filter.cycle", "school.level.filter.cycle.all",
                this::translateCycle,
                v -> selectedCycle = v);
        refreshCycleOptions();

        bar.addStatusFilter(getStatusI18nPrefix(), v -> selectedStatus = v);
        return bar;
    }

    /**
     * Narrows the cycle list to the selected group; drops an invalid selection.
     */
    private void onGroupChanged() {
        refreshCycleOptions();
        if (selectedCycle != null
                && !currentCycleOptions().contains(selectedCycle)
                && cycleFilter != null) {
            cycleFilter.clear(); // fires listener → selectedCycle = null
        }
    }

    private void refreshCycleOptions() {
        if (cycleFilter != null) cycleFilter.setItems(currentCycleOptions());
    }

    private List<IEnumSchoolCycle.Types> currentCycleOptions() {
        // List.copyOf: rejects null elements (ComboBox NPEs on those when
        // rendering) and detaches from any mutable list the enum exposes.
        return (selectedGroup == null)
                ? Arrays.asList(IEnumSchoolCycle.Types.values())
                : List.copyOf(IEnumSchoolCycle.Types.getValuesByGroup(selectedGroup));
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

        if (selectedGroup != null) {
            items = items.stream()
                    .filter(i -> i.getCycle() != null && i.getCycle().group() == selectedGroup)
                    .toList();
        }
        if (selectedCycle != null) {
            items = items.stream().filter(i -> i.getCycle() == selectedCycle).toList();
        }
        items = applyStatusFilter(items, selectedStatus);

        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolLevelMinDto::getOrderIndex,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(SchoolLevelMinDto item) {
        return item.getName();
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
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? IEnumEnabledBinaryStatus.Types.DISABLED : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<SchoolLevelDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("school.level.error.toggle", response.getStatusCode()));
    }

    private SchoolLevelDto fetchFull(SchoolLevelMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<SchoolLevelDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }

    // ==================================================================
    // Translation helpers
    // ==================================================================

    private String translateGroup(IEnumSchoolCycle.Group group) {
        return I18n.t("school.cycle.group." + group.name());
    }

    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String cycleKey = "school.cycle." + cycle.name();
        return I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
    }
}