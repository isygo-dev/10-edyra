package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.AcademicPeriodCard;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.dialog.AcademicPeriodDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.dialog.CreateAcademicPeriodDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.dialog.DeleteAcademicPeriodDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.dialog.UpdateAcademicPeriodDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.*;

@Slf4j
public class AcademicPeriodsPanel extends BaseAdministrationPanel<AcademicPeriodMinDto> {

    private final AcademicPeriodFacadeServiceApi service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final AdministrationView parentView;

    // ─── Extra filter state (school-year picker) ─────────────────────
    private SchoolYearMinDto selectedSchoolYear;
    private ComboBox<SchoolYearMinDto> schoolYearFilter;
    private boolean schoolYearsLoaded = false;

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
    // Filters — one bar: metadata criteria + the school-year picker
    // ==================================================================

    @Override
    protected Component buildAdditionalFilters() {
        FilterBar bar = new FilterBar(
                fetchCriteriaMetadata(),
                List.of(),
                getEnumHints());
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);

        // inside the filter component (cleared with it, shown as a chip), not above it
        schoolYearFilter = bar.<SchoolYearMinDto>addObjectFilter("period.filter.schoolYear", null,
                SchoolYearMinDto::getName, v -> selectedSchoolYear = v);
        bar.addControl(schoolYearFilter);

        loadSchoolYears();
        return bar;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception e) {
            log.warn("Cannot load criteria metadata", e);
        }
        return new LinkedHashMap<>();
    }

    @Override
    protected Map<String, Class<? extends Enum<?>>> getEnumHints() {
        return Map.of(
                "status", IEnumAcademicPeriodStatus.Types.class,
                "type", IEnumAcademicPeriodType.Types.class);
    }

    @Override
    protected String buildEffectiveCriteria() {
        return mergeCriteria(currentCriteria,
                selectedSchoolYear == null ? null
                        : "schoolYear = '" + selectedSchoolYear.getCode() + "'");
    }

    @Override
    protected void clearExtraFilters() {
        selectedSchoolYear = null;
        if (schoolYearFilter != null) schoolYearFilter.clear();
    }

    @Override
    protected List<? extends AcademicPeriodMinDto> fetchFilteredItems(String criteria) {
        var response = service.findAllFilteredByCriteria(criteria, 0, 1000);
        return extractContent(response);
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
            // picker stays empty
        } finally {
            schoolYearsLoaded = true;
        }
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
        return item.getStatus() == IEnumAcademicPeriodStatus.Types.OPEN;
    }

    @Override
    protected List<AcademicPeriodMinDto> fetchItems() {
        ResponseEntity<List<AcademicPeriodMinDto>> response = service.findAllList();
        List<AcademicPeriodMinDto> items = response.getStatusCode().is2xxSuccessful()
                ? Objects.requireNonNullElse(response.getBody(), List.of())
                : List.of();

        return items.stream()
                .sorted(Comparator.comparing(
                        AcademicPeriodMinDto::getStartDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    protected String getSearchKey(AcademicPeriodMinDto item) {
        return item.getName();
    }

    @Override
    protected boolean configureTable(com.vaadin.flow.component.grid.Grid<AcademicPeriodMinDto> grid) {
        grid.addColumn(AcademicPeriodMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(AcademicPeriodMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.type"), AcademicPeriodMinDto::getType,
                "academic.period.type");
        grid.addColumn(AcademicPeriodMinDto::getSchoolYear).setHeader(I18n.t("grid.col.year")).setAutoWidth(true);
        grid.addColumn(p -> StudioGridColumns.date(p.getStartDate())).setHeader(I18n.t("grid.col.start"))
                .setAutoWidth(true);
        grid.addColumn(p -> StudioGridColumns.date(p.getEndDate())).setHeader(I18n.t("grid.col.end"))
                .setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"),
                AcademicPeriodMinDto::getStatus, "academic.period.status");
        table.cardActionsColumn(this::createCard);
        return true;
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
        full.setStatus(full.getStatus() == IEnumAcademicPeriodStatus.Types.OPEN
                ? IEnumAcademicPeriodStatus.Types.CLOSED
                : IEnumAcademicPeriodStatus.Types.OPEN);
        ResponseEntity<AcademicPeriodDto> response = service.update(full.getId(), full);
        if (response.getStatusCode().is2xxSuccessful()) refresh();
        else showError(I18n.t("period.error.toggle", response.getStatusCode()));
    }

    private AcademicPeriodDto fetchFull(AcademicPeriodMinDto min) {
        if (min == null || min.getId() == null) return null;
        ResponseEntity<AcademicPeriodDto> response = service.findById(min.getId());
        return response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }
}