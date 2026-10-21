package eu.isygoit.ui.edyra.pilot.views.strategy.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog.CreateStaffDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog.DeleteStaffDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog.StaffDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog.UpdateStaffDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion du personnel (pagination côté serveur).
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/staff", layout = EdyraPilotMainLayout.class)
@PermitAll
public class StaffView extends AbstractPaginatedView<StaffMinDto> {

    private final StaffFacadeServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SubjectServiceApi subjectService;
    private final ServiceServiceApi serviceLookupApi;
    private final DepartmentServiceApi departmentLookupApi;
    private final java.util.Map<Long, byte[]> photoCache = PilotGridColumns.newPhotoCache();

    /* Lookup caches for code → name resolution (lazy-loaded once per view). */
    private Map<String, String> departmentNameByCode = Map.of();
    private Map<String, String> serviceNameByCode = Map.of();
    private boolean lookupsLoaded = false;

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Autowired
    public StaffView(StaffFacadeServiceApi service,
                     SchoolLevelServiceApi levelService,
                     SubjectServiceApi subjectService,
                     ServiceServiceApi serviceLookupApi,
                     DepartmentServiceApi departmentLookupApi) {
        this.service = service;
        this.levelService = levelService;
        this.subjectService = subjectService;
        this.serviceLookupApi = serviceLookupApi;
        this.departmentLookupApi = departmentLookupApi;
        initPaginatedView();
    }

    private static String join(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @Override
    protected PaginatedResponseDto<StaffMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends StaffMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load staff criteria metadata", e);
        }
        return Map.of();
    }

    @Override
    protected Component renderItem(StaffMinDto item) {
        return new StaffCard(this, item, service, this::refresh);
    }

    /**
     * Table mode. The department and service columns show the <b>resolved
     * name</b>; the raw stored code is surfaced through the column's tooltip.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<StaffMinDto> grid) {
        PilotGridColumns.photoColumn(grid, s -> join(s.getFirstName(), s.getLastName()), StaffMinDto::getId,
                this::downloadPhoto, photoCache);
        grid.addColumn(StaffMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true).setSortable(true);
        grid.addColumn(s -> join(s.getFirstName(), s.getLastName())).setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(StaffMinDto::getEmail).setHeader(I18n.t("grid.col.email")).setAutoWidth(true);
        grid.addColumn(StaffMinDto::getPhone).setHeader(I18n.t("grid.col.phone")).setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.gender"), StaffMinDto::getGender, "staff.gender");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.role"), StaffMinDto::getRole, "staff.role");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.contract"), StaffMinDto::getContractType, "staff.contract");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"), StaffMinDto::getStatus, "staff.status");

        // Department: display resolved name, tooltip = stored code
        grid.addColumn(s -> nz(departmentName(s.getDepartment())))
                .setHeader(I18n.t("grid.col.department"))
                .setTooltipGenerator(s -> blankToNull(s.getDepartment()))
                .setAutoWidth(true);

        // Service: display resolved name, tooltip = stored code
        grid.addColumn(s -> nz(serviceName(s.getService())))
                .setHeader(I18n.t("grid.col.service"))
                .setTooltipGenerator(s -> blankToNull(s.getService()))
                .setAutoWidth(true);


        grid.addColumn(StaffMinDto::getSite).setHeader(I18n.t("grid.col.site")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    /* ══════════════════════════════════════════════════════════════
     * Code → name resolvers — used by the card and the grid
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Resolves a department <b>code</b> to its display name. Falls back to the
     * raw value when the code is unknown (legacy records may already store a
     * name) and returns {@code null} for blank input.
     */
    public String departmentName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureLookups();
        return departmentNameByCode.getOrDefault(code, code);
    }

    /**
     * Resolves a service <b>code</b> to its display name. Same fallback
     * behaviour as {@link #departmentName(String)}.
     */
    public String serviceName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureLookups();
        return serviceNameByCode.getOrDefault(code, code);
    }

    /**
     * Loads the lookup maps once per view instance. Failures are logged and
     * degrade to empty maps — in that case the resolvers simply return the
     * raw stored value, which is safe.
     */
    private void ensureLookups() {
        if (lookupsLoaded) return;
        lookupsLoaded = true;
        try {
            List<DepartmentMinDto> depts = departmentLookupApi.findAllList().getBody();
            if (depts != null) {
                departmentNameByCode = depts.stream()
                        .filter(d -> d.getCode() != null && !d.getCode().isBlank())
                        .collect(Collectors.toMap(
                                DepartmentMinDto::getCode,
                                d -> (d.getName() != null && !d.getName().isBlank())
                                        ? d.getName() : d.getCode(),
                                (a, b) -> a));
            }
        } catch (Exception e) {
            log.warn("Could not load departments for name resolution", e);
        }
        try {
            List<ServiceMinDto> svcs = serviceLookupApi.findAllList().getBody();
            if (svcs != null) {
                serviceNameByCode = svcs.stream()
                        .filter(s -> s.getCode() != null && !s.getCode().isBlank())
                        .collect(Collectors.toMap(
                                ServiceMinDto::getCode,
                                s -> (s.getName() != null && !s.getName().isBlank())
                                        ? s.getName() : s.getCode(),
                                (a, b) -> a));
            }
        } catch (Exception e) {
            log.warn("Could not load services for name resolution", e);
        }
    }

    private byte[] downloadPhoto(Long id) {
        try {
            var response = service.downloadImage(id);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
        } catch (Exception e) {
            log.debug("No photo for staff {}", id, e);
        }
        return null;
    }

    @Override
    protected boolean matchesSearch(StaffMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getFirstName(), lower)
                || contains(s.getLastName(), lower)
                || contains(s.getEmail(), lower)
                || contains(s.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateStaffDialog(this, service, levelService, subjectService,
                serviceLookupApi, departmentLookupApi, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"staff-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "role", IEnumStaffRole.Types.class,
                        "status", IEnumStaffStatus.Types.class
                ));
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "staff.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "staff.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "staff.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "staff.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "staff.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "staff.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USERS;
    }

    @Override
    protected String getLoadErrorKey() {
        return "staff.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("staff.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteStaff(StaffMinDto dto) {
        new DeleteStaffDialog(this, service, dto, this::refresh).open();
    }

    public void openUpdateDialog(StaffMinDto dto) {
        new UpdateStaffDialog(this, service, levelService, subjectService,
                serviceLookupApi, departmentLookupApi,
                fetchFull(dto), this::refresh).open();
    }

    public void openDetailsDialog(StaffMinDto dto) {
        new StaffDetailsViewDialog(fetchFull(dto), service,
                serviceLookupApi, departmentLookupApi).open();
    }

    private StaffDto fetchFull(StaffMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load staff {} details", dto.getId(), e);
        }
        return StaffDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .status(dto.getStatus())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .imagePath(dto.getImagePath())
                .originalFileName(dto.getOriginalFileName())
                .build();
    }
}