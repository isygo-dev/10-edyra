package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.api.SchoolLevelUnifiedService;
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

    /**
     * Status filter options. Kept as a local enum so it stays scoped to this
     * panel and doesn't leak into the domain.
     */
    private enum StatusFilter {
        ALL,
        ACTIVE,
        INACTIVE
    }

    private final SchoolLevelUnifiedService service;
    private final AdministrationView parentView;

    // ── Filter state ───────────────────────────────────────────────────
    private IEnumSchoolCycle.Group selectedGroup;
    private IEnumSchoolCycle.Types selectedCycle;
    private StatusFilter selectedStatus = StatusFilter.ALL;

    // ── Filter UI ──────────────────────────────────────────────────────
    private ComboBox<IEnumSchoolCycle.Group> groupFilter;
    private ComboBox<IEnumSchoolCycle.Types> cycleFilter;
    private ComboBox<StatusFilter> statusFilter;

    public SchoolLevelsPanel(AdministrationView parentView, SchoolLevelUnifiedService service, Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ── Base panel metadata ───────────────────────────────────────────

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

    // ── Filters ───────────────────────────────────────────────────────

    @Override
    protected Component buildAdditionalFilters() {
        // Group filter
        groupFilter = new ComboBox<>(I18n.t("school.level.filter.group"));
        groupFilter.setItems(IEnumSchoolCycle.Group.values());
        groupFilter.setItemLabelGenerator(this::translateGroup);
        groupFilter.setClearButtonVisible(true);
        groupFilter.setPlaceholder(I18n.t("school.level.filter.group.all"));
        groupFilter.setWidth("200px");
        groupFilter.addValueChangeListener(event -> {
            selectedGroup = event.getValue();
            onGroupChanged();
            if (service != null) {
                refresh();
            }
        });

        // Cycle filter
        cycleFilter = new ComboBox<>(I18n.t("school.level.filter.cycle"));
        cycleFilter.setItemLabelGenerator(this::translateCycle);
        cycleFilter.setClearButtonVisible(true);
        cycleFilter.setPlaceholder(I18n.t("school.level.filter.cycle.all"));
        cycleFilter.setWidth("260px");
        cycleFilter.addValueChangeListener(event -> {
            selectedCycle = event.getValue();
            if (service != null) {
                refresh();
            }
        });
        refreshCycleOptions();

        // Status filter
        statusFilter = new ComboBox<>(I18n.t("school.level.filter.status"));
        statusFilter.setItems(StatusFilter.values());
        statusFilter.setItemLabelGenerator(this::translateStatus);
        statusFilter.setValue(StatusFilter.ALL);
        statusFilter.setClearButtonVisible(false);
        statusFilter.setWidth("160px");
        statusFilter.addValueChangeListener(event -> {
            selectedStatus = event.getValue() != null ? event.getValue() : StatusFilter.ALL;
            if (service != null) {
                refresh();
            }
        });

        // Clear filters button
        Button clearFiltersBtn = new Button(
                I18n.t("school.level.filter.clear"),
                VaadinIcon.CLOSE_SMALL.create());
        clearFiltersBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clearFiltersBtn.addClickListener(e -> clearFilters());

        HorizontalLayout bar = new HorizontalLayout(
                groupFilter, cycleFilter, statusFilter, clearFiltersBtn);
        bar.setAlignItems(FlexComponent.Alignment.END);   // align with searchField's input row
        bar.setSpacing(true);
        bar.setPadding(false);
        bar.addClassName("panel__filters");
        return bar;
    }

    /**
     * When a group is picked, narrow the cycle list to that group and drop
     * any cycle selection that no longer belongs to the chosen group.
     */
    private void onGroupChanged() {
        List<IEnumSchoolCycle.Types> options = (selectedGroup == null)
                ? Arrays.asList(IEnumSchoolCycle.Types.values())
                : IEnumSchoolCycle.Types.getValuesByGroup(selectedGroup);

        if (selectedCycle != null && !options.contains(selectedCycle)) {
            selectedCycle = null;
            if (cycleFilter != null) {
                cycleFilter.setValue(null);
            }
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

    private void clearFilters() {
        selectedGroup = null;
        selectedCycle = null;
        selectedStatus = StatusFilter.ALL;

        if (groupFilter != null) groupFilter.clear();
        if (cycleFilter != null) cycleFilter.clear();
        if (statusFilter != null) statusFilter.setValue(StatusFilter.ALL);

        refreshCycleOptions();
        refresh();
    }

    // ── Data ──────────────────────────────────────────────────────────

    @Override
    protected List<SchoolLevelDto> fetchItems() {
        ResponseEntity<List<SchoolLevelDto>> response = service.findAllList();
        List<SchoolLevelDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        // Group filter
        if (selectedGroup != null) {
            items = items.stream()
                    .filter(i -> i.getCycle() != null && i.getCycle().group() == selectedGroup)
                    .toList();
        }

        // Cycle filter
        if (selectedCycle != null) {
            items = items.stream()
                    .filter(i -> i.getCycle() == selectedCycle)
                    .toList();
        }

        // Status filter
        if (selectedStatus == StatusFilter.ACTIVE) {
            items = items.stream()
                    .filter(i -> Boolean.TRUE.equals(i.getActive()))
                    .toList();
        } else if (selectedStatus == StatusFilter.INACTIVE) {
            items = items.stream()
                    .filter(i -> !Boolean.TRUE.equals(i.getActive()))
                    .toList();
        }

        // Sort by orderIndex ascending; nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolLevelDto::getOrderIndex,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(SchoolLevelDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(SchoolLevelDto item) {
        return new SchoolLevelCard(parentView, item, this::refresh);
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    @Override
    protected void openCreateDialog() {
        new CreateSchoolLevelDialog(this, service, this::refresh).open();
    }

    @Override
    public void deleteItem(SchoolLevelDto item) {
        new DeleteSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolLevelDto item) {
        new UpdateSchoolLevelDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void viewItem(SchoolLevelDto item) {
        new SchoolLevelDetailsViewDialog(item, service).open();
    }

    // ── Toggle active ─────────────────────────────────────────────────

    public void toggleActive(SchoolLevelDto level) {
        if (level == null) return;
        level.setActive(!Boolean.TRUE.equals(level.getActive()));
        ResponseEntity<SchoolLevelDto> response = service.update(level.getId(), level);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            com.vaadin.flow.component.notification.Notification.show(
                    I18n.t("school.level.error.toggle", response.getStatusCode()),
                    3000,
                    com.vaadin.flow.component.notification.Notification.Position.MIDDLE
            );
        }
    }

    // ── Translation helpers ───────────────────────────────────────────

    private String translateGroup(IEnumSchoolCycle.Group group) {
        return I18n.t("school.cycle.group." + group.name().toLowerCase(Locale.ROOT));
    }

    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String cycleKey = "school.cycle." + cycle.name().toLowerCase(Locale.ROOT);
        return I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
    }

    private String translateStatus(StatusFilter status) {
        return switch (status) {
            case ALL -> I18n.t("school.level.filter.status.all");
            case ACTIVE -> I18n.t("school.level.filter.status.active");
            case INACTIVE -> I18n.t("school.level.filter.status.inactive");
        };
    }
}