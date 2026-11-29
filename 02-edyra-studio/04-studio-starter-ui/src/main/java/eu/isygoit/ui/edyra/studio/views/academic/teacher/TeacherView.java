package eu.isygoit.ui.edyra.studio.views.academic.teacher;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.enums.IncidentOwnerType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog.CreateTeacherDialog;
import eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog.DeleteTeacherDialog;
import eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog.TeacherDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog.UpdateTeacherDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog.CreateIncidentDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EDYRA Studio — Gestion des enseignants.
 *
 * <p>The grid shows <b>the same fields as {@link TeacherCard}</b>, in the same
 * visual order. Teacher identity / contact / job data is resolved through
 * {@link TeacherMinDto#getStaffRef()}; department and service names are
 * resolved lazily via {@link #departmentName(String)} / {@link #serviceName(String)}.
 *
 * <p>Both the create and the update dialogs use {@link AnnexServiceApi} to feed
 * the {@code specialization} picker from the {@code "TEACHSPEC"} annex table.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/teachers", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherView extends AbstractPaginatedView<TeacherMinDto> {

    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final DepartmentServiceApi departmentLookupApi;
    private final ServiceServiceApi serviceLookupApi;
    private final AnnexServiceApi annexService;
    private final IncidentServiceApi incidentService;
    private final java.util.Map<Long, byte[]> photoCache = StudioGridColumns.newPhotoCache();

    private Map<String, String> departmentNameByCode = Map.of();
    private Map<String, String> serviceNameByCode = Map.of();
    private boolean lookupsLoaded = false;

    @Autowired
    public TeacherView(TeacherServiceApi service,
                       StaffFacadeServiceApi staffService,
                       DepartmentServiceApi departmentLookupApi,
                       ServiceServiceApi serviceLookupApi,
                       AnnexServiceApi annexService,
                       IncidentServiceApi incidentService) {
        this.service = service;
        this.staffService = staffService;
        this.departmentLookupApi = departmentLookupApi;
        this.serviceLookupApi = serviceLookupApi;
        this.annexService = annexService;
        this.incidentService = incidentService;
        initPaginatedView();
    }

    /* ── Small helpers ──────────────────────────────────────────── */

    private static String join(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private static StaffDto staff(TeacherMinDto t) {
        return t != null ? t.getStaffRef() : null;
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    /**
     * Card-aligned full name: honorific + first + last. Mirrors
     * {@code TeacherCard.profileFullName()}.
     */
    private static String staffFullName(StaffDto ref) {
        if (ref == null) return "-";
        String base = join(ref.getFirstName(), ref.getLastName());
        return ref.getTitle() != null && !ref.getTitle().isBlank()
                ? ref.getTitle().trim() + " " + base : base;
    }

    /* ── Paged data ─────────────────────────────────────────────── */

    @Override
    protected PaginatedResponseDto<TeacherMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends TeacherMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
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
    protected Component renderItem(TeacherMinDto item) {
        return new TeacherCard(this, item, staffService, this::refresh);
    }

    /**
     * Table mode — every field shown on {@link TeacherCard} is present here, in
     * the same order. Department and service display their resolved name with
     * the raw code exposed through the column tooltip; the enum tag columns
     * mirror the card's tag row (role · contract · gender).
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<TeacherMinDto> grid) {
        // ── Header block (mirrors card header) ──────────────────────
        StudioGridColumns.photoColumn(grid,
                t -> staffFullName(staff(t)),
                t -> staff(t) == null ? null : staff(t).getId(),
                this::downloadPhoto, photoCache);

        grid.addColumn(TeacherMinDto::getCode)
                .setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);

        grid.addColumn(t -> staffFullName(staff(t)))
                .setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);

        grid.addColumn(t -> staff(t) == null ? null : staff(t).getEmail())
                .setHeader(I18n.t("grid.col.email"))
                .setAutoWidth(true);

        grid.addColumn(t -> staff(t) == null ? null : PhoneField.forDisplay(staff(t).getPhone()))
                .setHeader(I18n.t("grid.col.phone"))
                .setAutoWidth(true);

        // ── Body rows (mirror card body order) ──────────────────────
        grid.addColumn(t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? null : ref.getJobTitle();
                })
                .setHeader(I18n.t("grid.col.jobTitle"))
                .setAutoWidth(true);

        grid.addColumn(t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? null : nz(departmentName(ref.getDepartment()));
                })
                .setHeader(I18n.t("grid.col.department"))
                .setTooltipGenerator(t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? null : blankToNull(ref.getDepartment());
                })
                .setAutoWidth(true);

        grid.addColumn(t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? null : nz(serviceName(ref.getService()));
                })
                .setHeader(I18n.t("grid.col.service"))
                .setTooltipGenerator(t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? null : blankToNull(ref.getService());
                })
                .setAutoWidth(true);

        grid.addColumn(t -> staff(t) == null ? null : staff(t).getSite())
                .setHeader(I18n.t("grid.col.site"))
                .setAutoWidth(true);

        grid.addColumn(t -> {
                    StaffDto ref = staff(t);
                    return ref == null || ref.getHireDate() == null
                            ? "-" : StudioGridColumns.date(ref.getHireDate());
                })
                .setHeader(I18n.t("grid.col.hireDate"))
                .setAutoWidth(true);

        // ── Enum tags (mirror card tag row: role · contract · gender) ─
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.role"),
                t -> staff(t) == null ? null : staff(t).getRole(),
                "staff.role");
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.contract"),
                t -> staff(t) == null ? null : staff(t).getContractType(),
                "staff.contract");
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.gender"),
                t -> staff(t) == null ? null : staff(t).getGender(),
                "staff.gender");

        // ── Footer tag (mirror card footer) ─────────────────────────
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"),
                TeacherMinDto::getStatus, "teacher.status");

        addCardActionsColumn(grid);
        return true;
    }

    /* ── Photo ──────────────────────────────────────────────────── */

    private byte[] downloadPhoto(Long staffId) {
        try {
            var response = staffService.downloadImage(staffId);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
        } catch (Exception e) {
            log.debug("No photo for staff {}", staffId, e);
        }
        return null;
    }

    /* ── Search ─────────────────────────────────────────────────── */

    @Override
    protected boolean matchesSearch(TeacherMinDto t, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        StaffDto ref = staff(t);
        return contains(ref != null ? ref.getFirstName() : null, lower)
                || contains(ref != null ? ref.getLastName() : null, lower)
                || contains(ref != null ? ref.getEmail() : null, lower)
                || contains(t.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    /* ── Hooks ──────────────────────────────────────────────────── */

    @Override
    protected void openCreateDialog() {
        new CreateTeacherDialog(this, service, staffService, annexService,
                this::refresh).open();
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"teacher-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();
        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of("status", IEnumTeacherStatus.Types.class));
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    @Override
    protected String getTitleKey() {
        return "teacher.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "teacher.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "teacher.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "teacher.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "teacher.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "teacher.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USER_STAR;
    }

    @Override
    protected String getLoadErrorKey() {
        return "teacher.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("teacher.view.title");
    }

    /* ══════════════════════════════════════════════════════════════
     * Code → name resolvers (used by TeacherCard and details dialog)
     * ══════════════════════════════════════════════════════════════ */

    public String departmentName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureLookups();
        return departmentNameByCode.getOrDefault(code, code);
    }

    public String serviceName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureLookups();
        return serviceNameByCode.getOrDefault(code, code);
    }

    private void ensureLookups() {
        if (lookupsLoaded) return;
        lookupsLoaded = true;
        try {
            List<DepartmentMinDto> items = departmentLookupApi.findAllList().getBody();
            if (items != null) {
                departmentNameByCode = items.stream()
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
            List<ServiceMinDto> items = serviceLookupApi.findAllList().getBody();
            if (items != null) {
                serviceNameByCode = items.stream()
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

    /* ── Card / dialog helpers ──────────────────────────────────── */

    public void deleteTeacher(TeacherMinDto dto) {
        new DeleteTeacherDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(TeacherMinDto dto) {
        new TeacherDetailsViewDialog(fetchFull(dto), service, staffService,
                departmentLookupApi, serviceLookupApi).open();
    }

    public void openUpdateDialog(TeacherMinDto dto) {
        new UpdateTeacherDialog(this, service, staffService, annexService,
                fetchFull(dto), this::refresh).open();
    }

    public void openCreateIncident(TeacherMinDto dto) {
        new CreateIncidentDialog(incidentService, annexService, this::refresh,
                IncidentOwnerType.Types.TEACHER, dto.getId()).open();
    }

    private TeacherDto fetchFull(TeacherMinDto dto) {
        if (dto == null) return null;
        try {
            ResponseEntity<TeacherDto> resp = service.findById(dto.getId());
            TeacherDto full = resp != null ? resp.getBody() : null;
            if (full != null) return full;
        } catch (Exception e) {
            log.warn("Cannot load teacher {} details", dto.getId(), e);
        }
        return TeacherDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .status(dto.getStatus())
                .staffRef(dto.getStaffRef())
                .build();
    }
}