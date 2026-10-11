package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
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
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

/**
 * EDYRA Pilot — Gestion des enseignants (pagination côté serveur).
 * <p>
 * A teacher is always backed by a staff record, and the full staff data is
 * available through {@link TeacherDto#getStaffRef()}. The cards and dialogs
 * reuse the Staff UI design (avatar, chips, tabs, files).
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/teachers", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TeacherView extends AbstractPaginatedView<TeacherMinDto> {

    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;

    /** Current status filter — {@code null} means "all statuses". */
    private IEnumTeacherStatus.Types selectedStatus;

    @Autowired
    public TeacherView(TeacherServiceApi service, StaffFacadeServiceApi staffService) {
        this.service = service;
        this.staffService = staffService;

        initPaginatedView();   // ← template method
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<TeacherMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected Component renderItem(TeacherMinDto item) {
        return new TeacherCard(this, item, staffService, this::refresh);
    }

    @Override
    protected boolean matchesSearch(TeacherMinDto t, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(t.getFirstName(), lower)
                || contains(t.getLastName(), lower)
                || contains(t.getEmail(), lower)
                || contains(t.getCode(), lower);
    }

    /** Extra client‑side filter: teacher status. */
    @Override
    protected boolean matchesAdditionalFilters(TeacherMinDto t) {
        return selectedStatus == null || t.getStatus() == selectedStatus;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateTeacherDialog(this, service, staffService, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"teacher-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.<IEnumTeacherStatus.Types>addEnumFilter(
                "teacher.view.filter.status",
                IEnumTeacherStatus.Types.values(),
                s -> I18n.t("teacher.status." + s.name()),
                v -> {
                    selectedStatus = v;
                    applyLocalFilter();   // re‑render current page with the new filter
                });

        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override protected String getTitleKey()             { return "teacher.view.title"; }
    @Override protected String getSubtitleKey()          { return "teacher.view.subtitle"; }
    @Override protected String getCreateButtonKey()      { return "teacher.view.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "teacher.view.search.placeholder"; }
    @Override protected String getEmptyTitleKey()        { return "teacher.view.empty.title"; }
    @Override protected String getEmptyDescriptionKey()  { return "teacher.view.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon()        { return VaadinIcon.USER_STAR; }

    @Override protected String getLoadErrorKey()         { return "teacher.view.load.error"; }

    // ══════════════════════════════════════════════════════════════
    //  Page title
    // ══════════════════════════════════════════════════════════════

    @Override
    public String getPageTitle() {
        return I18n.t("teacher.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteTeacher(TeacherMinDto dto) {
        new DeleteTeacherDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(TeacherMinDto dto) {
        new TeacherDetailsViewDialog(fetchFull(dto), service, staffService).open();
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
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .status(dto.getStatus())
                .build();
    }
}