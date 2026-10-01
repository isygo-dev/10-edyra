package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.filters.StatusFilter;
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

public class AcademicPeriodsPanel extends BaseAdministrationPanel<AcademicPeriodMinDto> {

    private final AcademicPeriodFacadeServiceApi service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final AdministrationView parentView;

    // ─── Filter state ──────────────────────────────────────────────
    private SchoolYearMinDto selectedSchoolYear;
    private IEnumAcademicPeriodType.Types selectedType;
    private StatusFilter selectedStatus = StatusFilter.ALL;
    private boolean schoolYearsLoaded = false;

    // Kept to populate asynchronously.
    private ComboBox<SchoolYearMinDto> schoolYearFilter;

    public AcademicPeriodsPanel(AdministrationView parentView,
                                AcademicPeriodFacadeServiceApi service,
                                SchoolYearFacadeServiceApi schoolYearService,
                                Runnable onRefreshCallback) {
        super(onRefreshCallback);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
    }

    // ==================================================================
    // Filters
    // ==================================================================

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        schoolYearFilter = bar.<SchoolYearMinDto>addObjectFilter(
                "period.filter.schoolYear", "period.filter.schoolYear.all",
                SchoolYearMinDto::getName, v -> selectedSchoolYear = v);

        bar.<IEnumAcademicPeriodType.Types>addEnumFilter("period.filter.type",
                IEnumAcademicPeriodType.Types.values(),
                this::translateType, v -> selectedType = v);

        bar.addStatusFilter(getStatusI18nPrefix(), v -> selectedStatus = v);
        return bar;
    }

    // ==================================================================
    // Base contract
    // ==================================================================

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

    @Override
    protected String getStatusI18nPrefix() {
        return "period.filter.status";
    }

    @Override
    protected boolean isActive(AcademicPeriodMinDto item) {
        return item.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
    }

    @Override
    protected List<AcademicPeriodMinDto> fetchItems() {
        loadSchoolYears();

        ResponseEntity<List<AcademicPeriodMinDto>> response = service.findAllList();
        List<AcademicPeriodMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        if (selectedSchoolYear != null) {
            String code = selectedSchoolYear.getCode();
            items = items.stream().filter(i -> Objects.equals(i.getSchoolYear(), code)).toList();
        }
        if (selectedType != null) {
            items = items.stream().filter(i -> i.getType() == selectedType).toList();
        }
        items = applyStatusFilter(items, selectedStatus);

        return items.stream()
                .sorted(Comparator.comparing(
                        AcademicPeriodMinDto::getStartDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private void loadSchoolYears() {
        if (schoolYearsLoaded || schoolYearService == null) return;
        try {
            ResponseEntity<List<SchoolYearMinDto>> response = schoolYearService.findAllList();
            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    && schoolYearFilter != null) {
                schoolYearFilter.setItems(response.getBody());
            }
        } catch (Exception ignored) {
            // filter stays empty
        } finally {
            schoolYearsLoaded = true;
        }
    }

    @Override
    protected String getSearchKey(AcademicPeriodMinDto item) {
        return item.getName();
    }

    @Override
    protected Component createCard(AcademicPeriodMinDto item) {
        return new AcademicPeriodCard(parentView, item, this::refresh);
    }

    @Override
    protected void openCreateDialog() {
        new CreateAcademicPeriodDialog(this, service, schoolYearService, this::refresh).open();
    }

    @Override
    public void deleteItem(AcademicPeriodMinDto item) {
        new DeleteAcademicPeriodDialog(this, service, item, this::refresh).open();
    }

    @Override
    public void updateItem(AcademicPeriodMinDto item) {
        AcademicPeriodDto full = fetchFull(item);
        if (full != null) {
            new UpdateAcademicPeriodDialog(this, service, schoolYearService, full, this::refresh).open();
        }
    }

    @Override
    public void viewItem(AcademicPeriodMinDto item) {
        AcademicPeriodDto full = fetchFull(item);
        if (full != null) {
            new AcademicPeriodDetailsViewDialog(full, service).open();
        }
    }

    public void toggleActive(AcademicPeriodMinDto period) {
        if (period == null) return;
        AcademicPeriodDto full = fetchFull(period);
        if (full == null) return;
        full.setStatus(full.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? IEnumEnabledBinaryStatus.Types.DISABLED : IEnumEnabledBinaryStatus.Types.ENABLED);
        ResponseEntity<AcademicPeriodDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("period.error.toggle", response.getStatusCode()));
    }

    private AcademicPeriodDto fetchFull(AcademicPeriodMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<AcademicPeriodDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }

    // ==================================================================
    // Translations
    // ==================================================================

    private String translateType(IEnumAcademicPeriodType.Types type) {
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }
}