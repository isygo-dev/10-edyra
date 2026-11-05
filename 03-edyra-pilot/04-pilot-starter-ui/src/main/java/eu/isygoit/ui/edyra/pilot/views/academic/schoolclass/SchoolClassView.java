package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.CreateSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.DeleteSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.SchoolClassDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.UpdateSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * EDYRA Pilot — Gestion des classes (pagination côté serveur).
 * <p>
 * Metadata-driven filter bar. The single enum criterion ({@code status})
 * is resolved through a per-field hint, so the bar shows a combo with
 * ACTIVE / ARCHIVED choices.
 * <p>
 * The class list only carries the <b>codes</b> of the linked level, year and
 * section. This view resolves each code to its display name once per page load
 * (see {@link #levelName}/{@link #yearName}/{@link #sectionName}) and hands the
 * maps to the card and grid, so both surfaces show names rather than codes.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/school-classes", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN"})
public class SchoolClassView extends AbstractPaginatedView<SchoolClassMinDto> {

    private final SchoolClassServiceApi service;
    private final SchoolLevelServiceApi levelService;
    private final SchoolYearServiceApi yearService;
    private final SchoolSectionServiceApi sectionService;

    /**
     * Resolved display names — populated once by {@link #loadLookups()}.
     */
    private final Map<String, String> levelNames = new HashMap<>();
    private final Map<String, String> yearNames = new HashMap<>();
    private final Map<String, String> sectionNames = new HashMap<>();

    @Autowired
    public SchoolClassView(SchoolClassServiceApi service,
                           SchoolLevelServiceApi levelService,
                           SchoolYearServiceApi yearService,
                           SchoolSectionServiceApi sectionService) {
        this.service = service;
        this.levelService = levelService;
        this.yearService = yearService;
        this.sectionService = sectionService;

        // Resolve code → name before the first render so the cards / grid can
        // display names immediately.
        loadLookups();

        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Code → name resolution
    // ══════════════════════════════════════════════════════════════

    private void loadLookups() {
        loadLevels();
        loadYears();
        loadSections();
    }

    private void loadLevels() {
        try {
            var r = levelService.findAllList();
            if (r != null && r.getBody() != null) {
                for (var l : r.getBody()) {
                    if (l.getCode() != null) {
                        levelNames.put(l.getCode(), l.getName());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Cannot load school levels for name resolution", e);
        }
    }

    private void loadYears() {
        try {
            var r = yearService.findAllList();
            if (r != null && r.getBody() != null) {
                for (var y : r.getBody()) {
                    if (y.getCode() != null) {
                        yearNames.put(y.getCode(), y.getName());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Cannot load school years for name resolution", e);
        }
    }

    private void loadSections() {
        try {
            var r = sectionService.findAllList();
            if (r != null && r.getBody() != null) {
                for (var s : r.getBody()) {
                    if (s.getCode() != null) {
                        sectionNames.put(s.getCode(), s.getName());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Cannot load school sections for name resolution", e);
        }
    }

    /**
     * Resolves a level code to its display name; falls back to the code if the
     * lookup yielded nothing.
     */
    public String levelName(String code) {
        return resolveName(levelNames, code);
    }

    /**
     * Resolves a school year code to its display name; falls back to the code.
     */
    public String yearName(String code) {
        return resolveName(yearNames, code);
    }

    /**
     * Resolves a section code to its display name; falls back to the code.
     */
    public String sectionName(String code) {
        return resolveName(sectionNames, code);
    }

    private String resolveName(Map<String, String> lookup, String code) {
        if (code == null || code.isBlank()) return "-";
        String name = lookup.get(code);
        return name != null && !name.isBlank() ? name : code;
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract — fetch / render / filter / create
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<SchoolClassMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends SchoolClassMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = service.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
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
    protected Component renderItem(SchoolClassMinDto item) {
        return new SchoolClassCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     * Level, year and section columns render the resolved display names.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<SchoolClassMinDto> grid) {
        grid.addColumn(SchoolClassMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(SchoolClassMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        grid.addColumn(c -> sectionName(c.getSection())).setHeader(I18n.t("grid.col.section")).setAutoWidth(true);
        grid.addColumn(c -> levelName(c.getSchoolLevel())).setHeader(I18n.t("grid.col.level")).setAutoWidth(true);
        grid.addColumn(c -> yearName(c.getSchoolYear())).setHeader(I18n.t("grid.col.year")).setAutoWidth(true);
        grid.addColumn(c -> (c.getStudentCount() == null ? "-" : c.getStudentCount())
                        + " / " + (c.getMaxStudents() == null ? "-" : c.getMaxStudents()))
                .setHeader(I18n.t("grid.col.students")).setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"), SchoolClassMinDto::getStatus,
                "school.class.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(SchoolClassMinDto c, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(c.getName(), lower)
                || contains(levelName(c.getSchoolLevel()), lower)
                || contains(yearName(c.getSchoolYear()), lower)
                || contains(sectionName(c.getSection()), lower)
                || contains(c.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateSchoolClassDialog(this, service, levelService, yearService, sectionService,
                this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-class-view"};
    }

    /**
     * Metadata-driven filter bar.
     * <p>
     * The single enum criterion ({@code status}, of type
     * {@code IEnumClassStatus.Types}) is resolved through a per-field hint.
     * All other criteria ({@code code}, {@code name}, {@code schoolLevel},
     * {@code schoolYear}) are plain strings and render as TextFields.
     */
    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "status", IEnumClassStatus.Types.class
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
        return "school.class.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "school.class.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "school.class.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "school.class.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "school.class.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "school.class.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.INSTITUTION;
    }

    @Override
    protected String getLoadErrorKey() {
        return "school.class.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("school.class.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View-level actions (invoked from SchoolClassCard)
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
        new UpdateSchoolClassDialog(this, service, levelService, yearService, sectionService,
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