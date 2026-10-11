package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.CreateSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.DeleteSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.SchoolClassDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.UpdateSchoolClassDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion des classes (pagination côté serveur).
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/school-classes", layout = EdyraPilotMainLayout.class)
@PermitAll
public class SchoolClassView extends AbstractPaginatedView<SchoolClassMinDto> {

    private final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;

    // ─── Additional filter state (page‑local) ──────────────────────
    private String selectedLevel;
    private String selectedYear;
    private IEnumClassStatus.Types selectedStatus;

    @Autowired
    public SchoolClassView(SchoolClassServiceApi service,
                           SchoolLevelServiceApi levelService,
                           SchoolYearServiceApi yearService) {
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;

        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<SchoolClassMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(SchoolClassMinDto item) {
        return new SchoolClassCard(this, item, this::refresh);
    }

    @Override
    protected boolean matchesSearch(SchoolClassMinDto c, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(c.getName(), lower)
                || contains(levelDisplayName(c), lower)
                || contains(c.getSection(), lower)
                || contains(c.getCode(), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(SchoolClassMinDto c) {
        if (selectedLevel != null && !selectedLevel.equals(levelDisplayName(c))) return false;
        if (selectedYear != null && !selectedYear.equals(yearDisplayName(c))) return false;
        if (selectedStatus != null && c.getStatus() != selectedStatus) return false;
        return true;
    }

    static String levelDisplayName(SchoolClassMinDto c) {
        return c.getSchoolLevel() != null ? c.getSchoolLevel() : "-";
    }

    static String yearDisplayName(SchoolClassMinDto c) {
        return c.getSchoolYear() != null ? c.getSchoolYear() : "-";
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolClassDialog(this, service, levelService, yearService,
                this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-class-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        var levelCombo = bar.addObjectFilter("school.class.view.filter.level",
                "common.filter.all",
                (String s) -> s,
                v -> { selectedLevel = v; applyLocalFilter(); });

        var yearCombo = bar.addObjectFilter("school.class.view.filter.school.year",
                "common.filter.all",
                (String s) -> s,
                v -> { selectedYear = v; applyLocalFilter(); });

        bar.addEnumFilter("common.filter.status",
                IEnumClassStatus.Types.values(),
                s -> I18n.t("school.class.status." + s.name()),
                v -> { selectedStatus = v; applyLocalFilter(); });

        // Populate level & year dropdowns from the backend
        try {
            List<SchoolLevelMinDto> levels = levelService.findAllList().getBody();
            if (levels != null) {
                levelCombo.setItems(levels.stream()
                        .map(SchoolLevelMinDto::getName)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList()));
            }
            List<SchoolYearMinDto> years = yearService.findAllList().getBody();
            if (years != null) {
                yearCombo.setItems(years.stream()
                        .map(SchoolYearMinDto::getName)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList()));
            }
        } catch (Exception e) {
            log.warn("Could not load filter choices", e);
        }

        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override protected String getTitleKey()             { return "school.class.view.title"; }
    @Override protected String getSubtitleKey()          { return "school.class.view.subtitle"; }
    @Override protected String getCreateButtonKey()      { return "school.class.view.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "school.class.view.search.placeholder"; }
    @Override protected String getEmptyTitleKey()        { return "school.class.view.empty.title"; }
    @Override protected String getEmptyDescriptionKey()  { return "school.class.view.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon()        { return VaadinIcon.INSTITUTION; }

    @Override protected String getLoadErrorKey()         { return "school.class.view.load.error"; }

    @Override
    public String getPageTitle() {
        return I18n.t("school.class.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View‑level actions (invoked from SchoolClassCard)
    // ══════════════════════════════════════════════════════════════

    public void deleteClass(SchoolClassMinDto dto) {
        new DeleteSchoolClassDialog(this, service, dto, this::refresh).open();
    }

    public void archiveClass(SchoolClassMinDto dto) {
        changeStatusAndReload(dto, IEnumClassStatus.Types.ARCHIVED,
                I18n.t("school.class.archive.success", dto.getName()));
    }

    public void restoreClass(SchoolClassMinDto dto) {
        changeStatusAndReload(dto, IEnumClassStatus.Types.ACTIVE,
                I18n.t("school.class.restore.success", dto.getName()));
    }

    private void changeStatusAndReload(SchoolClassMinDto dto,
                                       IEnumClassStatus.Types newStatus,
                                       String successMsg) {
        showLoading(true);
        try {
            SchoolClassDto full = fetchFull(dto);
            full.setStatus(newStatus);
            service.update(full.getId(), full);
            refresh();
            Notification.show(successMsg, 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void duplicateClass(SchoolClassMinDto dto) {
        showLoading(true);
        try {
            SchoolClassDto copy = SchoolClassDto.builder()
                    .code(buildDuplicatedCode(dto.getCode()))
                    .name((dto.getName() != null ? dto.getName() : "") + " (copie)")
                    .section(dto.getSection())
                    .maxStudents(dto.getMaxStudents())
                    .schoolLevel(dto.getSchoolLevel())
                    .schoolYear(dto.getSchoolYear())
                    .status(IEnumClassStatus.Types.ACTIVE)
                    .studentCount(0)
                    .build();

            service.create(copy);
            refresh();
            Notification.show(I18n.t("school.class.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "CLS";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return base + "-" + suffix;
    }

    public void openDetailsDialog(SchoolClassMinDto dto) {
        new SchoolClassDetailsViewDialog(fetchFull(dto)).open();
    }

    public void updateClass(SchoolClassMinDto dto) {
        new UpdateSchoolClassDialog(this, service, levelService, yearService,
                fetchFull(dto), this::refresh).open();
    }

    public void openUpdateDialog(SchoolClassMinDto dto) {
        updateClass(dto);
    }

    private SchoolClassDto fetchFull(SchoolClassMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load school class {} details", dto.getId(), e);
        }
        return SchoolClassDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .section(dto.getSection())
                .maxStudents(dto.getMaxStudents())
                .status(dto.getStatus())
                .schoolLevel(dto.getSchoolLevel())
                .schoolYear(dto.getSchoolYear())
                .studentCount(dto.getStudentCount())
                .build();
    }
}