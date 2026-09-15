package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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
    // Filter state
    private StatusFilter selectedStatus = StatusFilter.ALL;
    // Filter UI
    private ComboBox<StatusFilter> statusFilter;

    public SchoolYearsPanel(AdministrationView parentView, SchoolYearFacadeServiceApi service, Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
    }

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("school.year.search.placeholder");
    }

    // ── Base panel metadata ───────────────────────────────────────────

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("school.year.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("school.year.load.error");
    }

    @Override
    protected Component buildAdditionalFilters() {
        statusFilter = new ComboBox<>(I18n.t("school.year.filter.status"));
        statusFilter.setItems(StatusFilter.values());
        statusFilter.setItemLabelGenerator(this::translateStatus);
        statusFilter.setValue(StatusFilter.ALL);           // "All statuses" as the default
        statusFilter.setClearButtonVisible(false);         // ALL is the "no filter" value
        statusFilter.setWidth("180px");
        statusFilter.addValueChangeListener(event -> {
            selectedStatus = event.getValue() != null ? event.getValue() : StatusFilter.ALL;
            if (service != null) {
                refresh();
            }
        });

        Button clearFiltersBtn = new Button(
                I18n.t("school.year.filter.clear"),
                VaadinIcon.CLOSE_SMALL.create());
        clearFiltersBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clearFiltersBtn.addClickListener(e -> clearFilters());

        HorizontalLayout bar = new HorizontalLayout(statusFilter, clearFiltersBtn);
        bar.setAlignItems(FlexComponent.Alignment.END);   // align with searchField's input row
        bar.setSpacing(true);
        bar.setPadding(false);
        bar.addClassName("panel__filters");
        return bar;
    }

    // ── Filters ───────────────────────────────────────────────────────

    private void clearFilters() {
        selectedStatus = StatusFilter.ALL;
        if (statusFilter != null) {
            statusFilter.setValue(StatusFilter.ALL);
        }
        refresh();
    }

    @Override
    protected List<SchoolYearDto> fetchItems() {
        ResponseEntity<List<SchoolYearDto>> response = service.findAllList();
        List<SchoolYearDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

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

        // Sort by startDate descending (most recent first); nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        SchoolYearDto::getStartDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    // ── Data ──────────────────────────────────────────────────────────

    @Override
    protected String getSearchKey(SchoolYearDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(SchoolYearDto item) {
        return new SchoolYearCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolYearDialog(this, service, this::refresh).open();
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    @Override
    public void deleteItem(SchoolYearDto item) {
        new DeleteSchoolYearDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(SchoolYearDto item) {
        new UpdateSchoolYearDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void viewItem(SchoolYearDto item) {
        new SchoolYearDetailsViewDialog(item, service).open();
    }

    /**
     * Toggles the active status of a school year and refreshes the UI.
     * This method is called by the card's toggle button via the AdministrationView.
     */
    public void toggleActive(SchoolYearDto year) {
        if (year == null) {
            return;
        }
        year.setActive(!Boolean.TRUE.equals(year.getActive()));
        ResponseEntity<SchoolYearDto> response = service.update(year.getId(), year);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            com.vaadin.flow.component.notification.Notification.show(
                    I18n.t("school.year.error.toggle", response.getStatusCode()),
                    3000,
                    com.vaadin.flow.component.notification.Notification.Position.MIDDLE
            );
        }
    }

    // ── Toggle active ─────────────────────────────────────────────────

    private String translateStatus(StatusFilter status) {
        return switch (status) {
            case ALL -> I18n.t("school.year.filter.status.all");
            case ACTIVE -> I18n.t("school.year.filter.status.active");
            case INACTIVE -> I18n.t("school.year.filter.status.inactive");
        };
    }

    // ── Translation helpers ───────────────────────────────────────────

    /**
     * Status filter options. Kept as a local enum so it stays scoped to this
     * panel and doesn't leak into the domain.
     */
    private enum StatusFilter {
        ALL,
        ACTIVE,
        INACTIVE
    }
}