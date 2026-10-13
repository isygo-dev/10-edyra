package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.SchoolLevelCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.CreateSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.DeleteSchoolLevelDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.SchoolLevelDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog.UpdateSchoolLevelDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class SchoolLevelsPanel extends BaseAdministrationPanel<SchoolLevelMinDto> {

    private final SchoolLevelFacadeServiceApi service;
    private final AdministrationView parentView;

    // ─── Extra filter state (dependent pickers, outside metadata bar) ─
    private IEnumSchoolCycle.Group selectedGroup;
    private IEnumSchoolCycle.Types selectedCycle;

    private ComboBox<IEnumSchoolCycle.Group> groupFilter;
    private ComboBox<IEnumSchoolCycle.Types> cycleFilter;

    public SchoolLevelsPanel(AdministrationView parentView,
                             SchoolLevelFacadeServiceApi service,
                             Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    // ==================================================================
    // Filters — metadata bar + two dependent ComboBoxes
    // ==================================================================

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar(
                fetchCriteriaMetadata(),
                List.of(),
                getEnumHints());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);

        // Group picker drives the cycle picker; both stay outside the
        // metadata bar because the dependency cannot be expressed in the
        // criteria metadata format.
        groupFilter = new ComboBox<>(I18n.t("school.level.filter.group"));
        groupFilter.setItems(IEnumSchoolCycle.Group.values());
        groupFilter.setItemLabelGenerator(this::translateGroup);
        groupFilter.setClearButtonVisible(true);
        groupFilter.addValueChangeListener(e -> {
            selectedGroup = e.getValue();
            onGroupChanged();
        });

        cycleFilter = new ComboBox<>(I18n.t("school.level.filter.cycle"));
        cycleFilter.setItemLabelGenerator(this::translateCycle);
        cycleFilter.setClearButtonVisible(true);
        cycleFilter.addValueChangeListener(e -> selectedCycle = e.getValue());

        refreshCycleOptions();

        HorizontalLayout extras = new HorizontalLayout(groupFilter, cycleFilter);
        extras.setSpacing(true);
        extras.setPadding(false);
        extras.addClassName("filter-extras");

        com.vaadin.flow.component.orderedlayout.VerticalLayout wrap =
                new com.vaadin.flow.component.orderedlayout.VerticalLayout(extras, bar);
        wrap.setPadding(false);
        wrap.setSpacing(false);
        wrap.setWidthFull();
        return wrap;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load school-level criteria metadata", e);
        }
        return Map.of();
    }

    @Override
    protected Map<String, Class<? extends Enum<?>>> getEnumHints() {
        return Map.of(
                "status", IEnumEnabledBinaryStatus.Types.class,
                "cycle", IEnumSchoolCycle.Types.class,
                "group", IEnumSchoolCycle.Group.class);
    }

    @Override
    protected String buildEffectiveCriteria() {
        return mergeCriteria(currentCriteria,
                selectedGroup == null ? null : "group = '" + selectedGroup.name() + "'",
                selectedCycle == null ? null : "cycle = '" + selectedCycle.name() + "'");
    }

    @Override
    protected void clearExtraFilters() {
        selectedGroup = null;
        selectedCycle = null;
        if (groupFilter != null) groupFilter.clear();
        if (cycleFilter != null) cycleFilter.clear();
    }

    @Override
    protected List<? extends SchoolLevelMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
    }

    private void onGroupChanged() {
        refreshCycleOptions();
        if (selectedCycle != null
                && !currentCycleOptions().contains(selectedCycle)
                && cycleFilter != null) {
            cycleFilter.clear();
        }
    }

    private void refreshCycleOptions() {
        if (cycleFilter != null) cycleFilter.setItems(currentCycleOptions());
    }

    private List<IEnumSchoolCycle.Types> currentCycleOptions() {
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

        return items.stream()
                .sorted(java.util.Comparator.comparing(
                        SchoolLevelMinDto::getOrderIndex,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
                .collect(Collectors.toList());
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
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                ? IEnumEnabledBinaryStatus.Types.DISABLED
                : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<SchoolLevelDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("school.level.error.toggle", response.getStatusCode()));
    }

    private SchoolLevelDto fetchFull(SchoolLevelMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<SchoolLevelDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }

    private String translateGroup(IEnumSchoolCycle.Group group) {
        return I18n.t("school.cycle.group." + group.name());
    }

    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String cycleKey = "school.cycle." + cycle.name();
        return I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
    }
}