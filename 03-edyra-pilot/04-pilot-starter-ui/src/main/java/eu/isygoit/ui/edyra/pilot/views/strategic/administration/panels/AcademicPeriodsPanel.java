package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.api.AcademicPeriodUnifiedService;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.AcademicPeriodCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.AcademicPeriodDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.CreateAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.DeleteAcademicPeriodDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog.UpdateAcademicPeriodDialog;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class AcademicPeriodsPanel extends BaseAdministrationPanel<AcademicPeriodDto> {

    private final AcademicPeriodUnifiedService service;
    // ── Filter state ───────────────────────────────────────────────────
    private SchoolYearDto selectedSchoolYear;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final AdministrationView parentView;
    private IEnumAcademicPeriodType.Types selectedType;
    private StatusFilter selectedStatus = StatusFilter.ALL;
    // ── Filter UI ──────────────────────────────────────────────────────
    private ComboBox<SchoolYearDto> schoolYearFilter;
    private ComboBox<IEnumAcademicPeriodType.Types> typeFilter;
    private ComboBox<StatusFilter> statusFilter;
    private boolean schoolYearsLoaded = false;

    public AcademicPeriodsPanel(AdministrationView parentView,
                                AcademicPeriodUnifiedService service,
                                SchoolYearFacadeServiceApi schoolYearService,
                                Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
    }

    @Override
    protected Component buildAdditionalFilters() {
        // School year filter
        schoolYearFilter = new ComboBox<>(I18n.t("period.filter.schoolYear"));
        schoolYearFilter.setItemLabelGenerator(SchoolYearDto::getName);
        schoolYearFilter.setClearButtonVisible(true);
        schoolYearFilter.setPlaceholder(I18n.t("period.filter.schoolYear.all"));
        schoolYearFilter.setWidth("200px");
        schoolYearFilter.addValueChangeListener(event -> {
            selectedSchoolYear = event.getValue();
            if (service != null) {
                refresh();
            }
        });

        // Type filter
        typeFilter = new ComboBox<>(I18n.t("period.filter.type"));
        typeFilter.setItems(IEnumAcademicPeriodType.Types.values());
        typeFilter.setItemLabelGenerator(this::translateType);
        typeFilter.setClearButtonVisible(true);
        typeFilter.setPlaceholder(I18n.t("period.filter.type.all"));
        typeFilter.setWidth("180px");
        typeFilter.addValueChangeListener(event -> {
            selectedType = event.getValue();
            if (service != null) {
                refresh();
            }
        });

        // Status filter
        statusFilter = new ComboBox<>(I18n.t("period.filter.status"));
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
                I18n.t("period.filter.clear"),
                VaadinIcon.CLOSE_SMALL.create());
        clearFiltersBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clearFiltersBtn.addClickListener(e -> clearFilters());

        HorizontalLayout bar = new HorizontalLayout(
                schoolYearFilter, typeFilter, statusFilter, clearFiltersBtn);
        bar.setAlignItems(FlexComponent.Alignment.END);
        bar.setSpacing(true);
        bar.setPadding(false);
        bar.addClassName("panel__filters");
        return bar;
    }

    // ── Base panel metadata ───────────────────────────────────────────

    @Override
    protected String getSearchPlaceholder() {
        return I18n.t("period.search.placeholder");
    }

    @Override
    protected String getAddButtonLabel() {
        return I18n.t("period.create.button");
    }

    @Override
    protected String getLoadErrorMessage() {
        return I18n.t("period.load.error");
    }

    // ── Filters ───────────────────────────────────────────────────────

    private void clearFilters() {
        selectedSchoolYear = null;
        selectedType = null;
        selectedStatus = StatusFilter.ALL;

        if (schoolYearFilter != null) schoolYearFilter.clear();
        if (typeFilter != null) typeFilter.clear();
        if (statusFilter != null) statusFilter.setValue(StatusFilter.ALL);

        refresh();
    }

    @Override
    protected List<AcademicPeriodDto> fetchItems() {
        loadSchoolYears();

        ResponseEntity<List<AcademicPeriodDto>> response = service.findAllList();
        List<AcademicPeriodDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        // School year filter — compare by code
        if (selectedSchoolYear != null) {
            String code = selectedSchoolYear.getCode();
            items = items.stream()
                    .filter(i -> Objects.equals(i.getSchoolYear(), code))
                    .toList();
        }

        // Type filter
        if (selectedType != null) {
            items = items.stream()
                    .filter(i -> i.getType() == selectedType)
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

        // Sort by startDate ascending; nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        AcademicPeriodDto::getStartDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    // ── Data ──────────────────────────────────────────────────────────

    /**
     * Loads the school years once and populates the filter dropdown.
     */
    private void loadSchoolYears() {
        if (schoolYearsLoaded || schoolYearService == null) return;

        try {
            ResponseEntity<List<SchoolYearDto>> response = schoolYearService.findAllList();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<SchoolYearDto> years = response.getBody();
                if (schoolYearFilter != null) {
                    schoolYearFilter.setItems(years);
                }
            }
        } catch (Exception e) {
            // Silently ignore — filter will simply be empty
        } finally {
            schoolYearsLoaded = true;
        }
    }

    @Override
    public void viewItem(AcademicPeriodDto item) {
        new AcademicPeriodDetailsViewDialog(item, service).open();
    }

    @Override
    protected String getSearchKey(AcademicPeriodDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(AcademicPeriodDto item) {
        return new AcademicPeriodCard(parentView, item, this::refresh);
    }

    // ── Dialogs ───────────────────────────────────────────────────────

    @Override
    protected void openCreateDialog() {
        new CreateAcademicPeriodDialog(this, service, schoolYearService, this::refresh).open();
    }

    @Override
    public void deleteItem(AcademicPeriodDto item) {
        new DeleteAcademicPeriodDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(AcademicPeriodDto item) {
        new UpdateAcademicPeriodDialog(this, service, schoolYearService, item, this::refresh).open();
    }

    public void toggleActive(AcademicPeriodDto period) {
        if (period == null) return;
        period.setActive(!Boolean.TRUE.equals(period.getActive()));
        ResponseEntity<AcademicPeriodDto> response = service.update(period.getId(), period);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            com.vaadin.flow.component.notification.Notification.show(
                    I18n.t("period.error.toggle", response.getStatusCode()),
                    3000,
                    com.vaadin.flow.component.notification.Notification.Position.MIDDLE
            );
        }
    }

    // ── Toggle active ─────────────────────────────────────────────────

    private String translateType(IEnumAcademicPeriodType.Types type) {
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }

    // ── Translation helpers ───────────────────────────────────────────

    private String translateStatus(StatusFilter status) {
        return switch (status) {
            case ALL -> I18n.t("period.filter.status.all");
            case ACTIVE -> I18n.t("period.filter.status.active");
            case INACTIVE -> I18n.t("period.filter.status.inactive");
        };
    }

    /**
     * Status filter options, scoped to this panel.
     */
    private enum StatusFilter {ALL, ACTIVE, INACTIVE}
}