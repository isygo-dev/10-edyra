package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.CreateTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.DeleteTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.TeacherDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog.UpdateTeacherDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion des enseignants.
 *
 * <p>Teacher identity / contact fields are resolved through
 * {@link TeacherMinDto#getStaffRef()}. Department and service names are resolved
 * lazily via {@link #departmentName(String)} / {@link #serviceName(String)},
 * consumed by the card and by the details dialog.
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/teachers", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TeacherView extends AbstractPaginatedView<TeacherMinDto> {

    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final DepartmentServiceApi departmentLookupApi;
    private final ServiceServiceApi serviceLookupApi;
    private final java.util.Map<Long, byte[]> photoCache = PilotGridColumns.newPhotoCache();

    private Map<String, String> departmentNameByCode = Map.of();
    private Map<String, String> serviceNameByCode = Map.of();
    private boolean lookupsLoaded = false;

    @Autowired
    public TeacherView(TeacherServiceApi service,
                       StaffFacadeServiceApi staffService,
                       DepartmentServiceApi departmentLookupApi,
                       ServiceServiceApi serviceLookupApi) {
        this.service = service;
        this.staffService = staffService;
        this.departmentLookupApi = departmentLookupApi;
        this.serviceLookupApi = serviceLookupApi;
        initPaginatedView();
    }

    private static String join(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private static StaffDto staff(TeacherMinDto t) {
        return t != null ? t.getStaffRef() : null;
    }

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
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load teacher criteria metadata", e);
        }
        return Map.of();
    }

    @Override
    protected Component renderItem(TeacherMinDto item) {
        return new TeacherCard(this, item, staffService, this::refresh);
    }

    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<TeacherMinDto> grid) {
        PilotGridColumns.photoColumn(grid, t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? "-" : join(ref.getFirstName(), ref.getLastName());
                },
                t -> staff(t) == null ? null : staff(t).getId(),
                this::downloadPhoto, photoCache);

        grid.addColumn(TeacherMinDto::getCode)
                .setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);

        grid.addColumn(t -> {
                    StaffDto ref = staff(t);
                    return ref == null ? "-" : join(ref.getFirstName(), ref.getLastName());
                })
                .setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);

        grid.addColumn(t -> staff(t) == null ? null : staff(t).getEmail())
                .setHeader(I18n.t("grid.col.email"))
                .setAutoWidth(true);

        grid.addColumn(t -> staff(t) == null ? null : staff(t).getPhone())
                .setHeader(I18n.t("grid.col.phone"))
                .setAutoWidth(true);

        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"),
                TeacherMinDto::getStatus, "teacher.status");
        addCardActionsColumn(grid);
        return true;
    }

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

    @Override
    protected void openCreateDialog() {
        new CreateTeacherDialog(this, service, staffService, this::refresh).open();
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

    @Override protected String getTitleKey() { return "teacher.view.title"; }
    @Override protected String getSubtitleKey() { return "teacher.view.subtitle"; }
    @Override protected String getCreateButtonKey() { return "teacher.view.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "teacher.view.search.placeholder"; }
    @Override protected String getEmptyTitleKey() { return "teacher.view.empty.title"; }
    @Override protected String getEmptyDescriptionKey() { return "teacher.view.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon() { return VaadinIcon.USER_STAR; }
    @Override protected String getLoadErrorKey() { return "teacher.view.load.error"; }
    @Override public String getPageTitle() { return I18n.t("teacher.view.title"); }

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

    /* ══════════════════════════════════════════════════════════════
     * Card / dialog helpers
     * ══════════════════════════════════════════════════════════════ */

    public void deleteTeacher(TeacherMinDto dto) {
        new DeleteTeacherDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(TeacherMinDto dto) {
        new TeacherDetailsViewDialog(fetchFull(dto), service, staffService,
                departmentLookupApi, serviceLookupApi).open();
    }

    public void openUpdateDialog(TeacherMinDto dto) {
        new UpdateTeacherDialog(this, service, staffService, fetchFull(dto), this::refresh).open();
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