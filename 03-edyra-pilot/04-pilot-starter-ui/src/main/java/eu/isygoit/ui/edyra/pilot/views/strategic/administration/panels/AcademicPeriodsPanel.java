package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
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
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final AdministrationView parentView;

    // ─── Filter state ──────────────────────────────────────────────
    private SchoolYearDto selectedSchoolYear;
    private IEnumAcademicPeriodType.Types selectedType;
    private StatusFilter selectedStatus = StatusFilter.ALL;
    private boolean schoolYearsLoaded = false;

    // ─── Filter UI ─────────────────────────────────────────────────
    private ComboBox<SchoolYearDto> schoolYearFilter;
    private ComboBox<IEnumAcademicPeriodType.Types> typeFilter;
    private ComboBox<StatusFilter> statusFilter;

    public AcademicPeriodsPanel(AdministrationView parentView,
                                AcademicPeriodUnifiedService service,
                                SchoolYearFacadeServiceApi schoolYearService,
                                Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

    @Override protected String getSearchPlaceholder()  { return I18n.t("period.search.placeholder"); }
    @Override protected String getAddButtonLabel()     { return I18n.t("period.create.button"); }
    @Override protected String getLoadErrorMessage()   { return I18n.t("period.load.error"); }
    @Override protected String getStatusI18nPrefix()   { return "period.filter.status"; }
    @Override protected boolean isActive(AcademicPeriodDto item) {
        return Boolean.TRUE.equals(item.getActive());
    }

    @Override
    protected Component buildAdditionalFilters() {
        // School year
        schoolYearFilter = new ComboBox<>(I18n.t("period.filter.schoolYear"));
        schoolYearFilter.setItemLabelGenerator(SchoolYearDto::getName);
        schoolYearFilter.setClearButtonVisible(true);
        schoolYearFilter.setPlaceholder(I18n.t("period.filter.schoolYear.all"));
        schoolYearFilter.setWidth("200px");
        schoolYearFilter.addValueChangeListener(e -> {
            selectedSchoolYear = e.getValue();
            triggerRefresh();
        });

        // Type
        typeFilter = new ComboBox<>(I18n.t("period.filter.type"));
        typeFilter.setItems(IEnumAcademicPeriodType.Types.values());
        typeFilter.setItemLabelGenerator(this::translateType);
        typeFilter.setClearButtonVisible(true);
        typeFilter.setPlaceholder(I18n.t("period.filter.type.all"));
        typeFilter.setWidth("180px");
        typeFilter.addValueChangeListener(e -> {
            selectedType = e.getValue();
            triggerRefresh();
        });

        // Status
        statusFilter = buildStatusFilter(v -> selectedStatus = v);

        return buildFilterBar(
                schoolYearFilter, typeFilter, statusFilter,
                buildClearFiltersButton(this::resetFilters));
    }

    private void resetFilters() {
        selectedSchoolYear = null;
        selectedType = null;
        selectedStatus = StatusFilter.ALL;

        if (schoolYearFilter != null) schoolYearFilter.clear();
        if (typeFilter != null) typeFilter.clear();
        if (statusFilter != null) statusFilter.setValue(StatusFilter.ALL);
    }

    // ==================================================================
    // Data
    // ==================================================================

    @Override
    protected List<AcademicPeriodDto> fetchItems() {
        loadSchoolYears();

        ResponseEntity<List<AcademicPeriodDto>> response = service.findAllList();
        List<AcademicPeriodDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        if (selectedSchoolYear != null) {
            String code = selectedSchoolYear.getCode();
            items = items.stream()
                    .filter(i -> Objects.equals(i.getSchoolYear(), code))
                    .toList();
        }
        if (selectedType != null) {
            items = items.stream()
                    .filter(i -> i.getType() == selectedType)
                    .toList();
        }
        items = applyStatusFilter(items, selectedStatus);

        // Sort by startDate ascending; nulls last
        return items.stream()
                .sorted(Comparator.comparing(
                        AcademicPeriodDto::getStartDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /** Loads the school years once and populates the filter dropdown. */
    private void loadSchoolYears() {
        if (schoolYearsLoaded || schoolYearService == null) return;
        try {
            ResponseEntity<List<SchoolYearDto>> response = schoolYearService.findAllList();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null
                    && schoolYearFilter != null) {
                schoolYearFilter.setItems(response.getBody());
            }
        } catch (Exception ignored) {
            // filter stays empty
        } finally {
            schoolYearsLoaded = true;
        }
    }

    @Override protected String getSearchKey(AcademicPeriodDto item) {
        return item.getName();
    }

    @Override protected Component createCard(AcademicPeriodDto item) {
        return new AcademicPeriodCard(parentView, item, this::refresh);
    }

    @Override protected void openCreateDialog() {
        new CreateAcademicPeriodDialog(this, service, schoolYearService, this::refresh).open();
    }

    @Override public void deleteItem(AcademicPeriodDto item) {
        new DeleteAcademicPeriodDialog(this, service, item, this::refresh).open();
    }

    @Override public void updateItem(AcademicPeriodDto item) {
        new UpdateAcademicPeriodDialog(this, service, schoolYearService, item, this::refresh).open();
    }

    @Override public void viewItem(AcademicPeriodDto item) {
        new AcademicPeriodDetailsViewDialog(item, service).open();
    }

    // ==================================================================
    // Toggle active
    // ==================================================================

    public void toggleActive(AcademicPeriodDto period) {
        if (period == null) return;
        period.setActive(!Boolean.TRUE.equals(period.getActive()));
        ResponseEntity<AcademicPeriodDto> response = service.update(period.getId(), period);
        if (response.getStatusCode().is2xxSuccessful()) {
            refresh();
        } else {
            showError(I18n.t("period.error.toggle", response.getStatusCode()));
        }
    }

    // ==================================================================
    // Translations
    // ==================================================================

    private String translateType(IEnumAcademicPeriodType.Types type) {
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }
}