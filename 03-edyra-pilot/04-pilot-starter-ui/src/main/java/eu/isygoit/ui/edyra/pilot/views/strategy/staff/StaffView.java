package eu.isygoit.ui.edyra.pilot.views.strategy.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.*;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PhoneField;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion du personnel.
 *
 * <p>The grid shows <b>the same fields as {@link StaffCard}</b>, in the same
 * visual order:
 * <ol>
 *   <li>avatar · code · name (title + firstName lastName, matching the card
 *       header) · email · phone</li>
 *   <li>department (resolved name, code tooltip) · service (same) · site</li>
 *   <li>gender · contract · role tags</li>
 *   <li>status tag · actions</li>
 * </ol>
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

    private Map<String, String> departmentNameByCode = Map.of();
    private Map<String, String> serviceNameByCode = Map.of();
    private boolean lookupsLoaded = false;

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

    /**
     * Card-aligned full name: honorific + first + last. Mirrors
     * {@code StaffCard.profileFullName()}.
     */
    private static String fullName(StaffMinDto s) {
        String base = join(s.getFirstName(), s.getLastName());
        return s.getTitle() != null && !s.getTitle().isBlank()
                ? s.getTitle().trim() + " " + base : base;
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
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
    protected Component renderItem(StaffMinDto item) {
        return new StaffCard(this, item, service, this::refresh);
    }

    /**
     * Table mode. Every field shown on {@link StaffCard} appears here, in the
     * same order — department and service display their resolved name with the
     * raw code exposed through the column tooltip.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<StaffMinDto> grid) {
        // ── Header block (mirrors card header) ──────────────────────
        PilotGridColumns.photoColumn(grid, s -> fullName(s), StaffMinDto::getId,
                this::downloadPhoto, photoCache);
        grid.addColumn(StaffMinDto::getCode)
                .setHeader(I18n.t("grid.col.code"))
                .setAutoWidth(true).setSortable(true);

        // Name includes the title, matching the card header
        grid.addColumn(StaffView::fullName)
                .setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);

        grid.addColumn(StaffMinDto::getEmail)
                .setHeader(I18n.t("grid.col.email"))
                .setAutoWidth(true);

        grid.addColumn(s -> PhoneField.forDisplay(s.getPhone()))
                .setHeader(I18n.t("grid.col.phone"))
                .setAutoWidth(true);

        // ── Body rows (mirror card body order) ──────────────────────
        grid.addColumn(s -> nz(departmentName(s.getDepartment())))
                .setHeader(I18n.t("grid.col.department"))
                .setTooltipGenerator(s -> blankToNull(s.getDepartment()))
                .setAutoWidth(true);

        grid.addColumn(s -> nz(serviceName(s.getService())))
                .setHeader(I18n.t("grid.col.service"))
                .setTooltipGenerator(s -> blankToNull(s.getService()))
                .setAutoWidth(true);

        grid.addColumn(StaffMinDto::getSite)
                .setHeader(I18n.t("grid.col.site"))
                .setAutoWidth(true);

        // ── Enum tags (mirror card tag row: gender · contract · role) ─
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.gender"),
                StaffMinDto::getGender, "staff.gender");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.contract"),
                StaffMinDto::getContractType, "staff.contract");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.role"),
                StaffMinDto::getRole, "staff.role");

        // ── Footer tag (mirror card footer) ─────────────────────────
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"),
                StaffMinDto::getStatus, "staff.status");

        addCardActionsColumn(grid);
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Code → name resolvers — used by the card and the grid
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