package eu.isygoit.ui.edyra.studio.views.classes;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.TeacherClassDetailsDto;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.dto.data.TeacherClassPageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.context.TeacherContextPanel;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.classes.dialog.TeacherClassDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/classes", layout = EdyraStudioMainLayout.class)
@RouteAlias(value = "edyra-studio/school-classes", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherClassesView extends AbstractPaginatedView<TeacherClassDto> {

    private static final int PAGE_SIZE = 20;

    private final TeacherScheduleServiceApi scheduleService;
    private final TeacherAttendanceServiceApi attendanceService;
    private final TeacherContextHolder contextHolder;
    private final Span freshness = new Span();
    private String pendingLevel;
    private String pendingSubject;
    private String appliedLevel;
    private String appliedSubject;

    public TeacherClassesView(TeacherScheduleServiceApi scheduleService,
                              TeacherAttendanceServiceApi attendanceService,
                              TeacherContextHolder contextHolder) {
        this.scheduleService = scheduleService;
        this.attendanceService = attendanceService;
        this.contextHolder = contextHolder;
        pageSize = PAGE_SIZE;
        initPaginatedView();
        createButton.setVisible(false);
    }

    @Override
    protected PaginatedResponseDto<TeacherClassDto> fetchPage(int page, int size) {
        freshness.setText("");
        ResponseEntity<TeacherClassPageDto> response = scheduleService.getMyClasses(
                blankToNull(searchField.getValue()), appliedLevel, appliedSubject, page, size);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            String status = response == null ? "" : " (" + response.getStatusCode() + ")";
            throw new IllegalStateException("Pilot returned no teacher-class page" + status);
        }

        TeacherClassPageDto result = response.getBody();
        freshness.setText(sourceWithFreshness(result.getGeneratedAt()));
        return PaginatedResponseDto.<TeacherClassDto>builder()
                .content(result.getClasses() == null ? List.of() : result.getClasses())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .pageNumber(result.getPage())
                .pageSize(result.getSize())
                .build();
    }

    @Override
    protected Component renderItem(TeacherClassDto item) {
        return new TeacherClassCard(this, item);
    }

    @Override
    protected boolean configureGrid(Grid<TeacherClassDto> grid) {
        grid.addColumn(TeacherClassDto::getName)
                .setHeader(I18n.t("edyra.studio.classes.name"))
                .setFlexGrow(2)
                .setSortable(true);
        grid.addColumn(TeacherClassDto::getCode)
                .setHeader(I18n.t("edyra.studio.classes.code"))
                .setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(item -> valueOrDash(item.getLevelCode()))
                .setHeader(I18n.t("edyra.studio.classes.level"))
                .setAutoWidth(true);
        grid.addColumn(item -> valueOrDash(item.getSectionCode()))
                .setHeader(I18n.t("edyra.studio.classes.section"))
                .setAutoWidth(true);
        grid.addColumn(item -> valueOrDash(item.getSchoolYear()))
                .setHeader(I18n.t("edyra.studio.classes.school-year"))
                .setAutoWidth(true);
        grid.addColumn(TeacherClassDto::getStudentCount)
                .setHeader(I18n.t("edyra.studio.classes.student-count"))
                .setAutoWidth(true);
        grid.addColumn(TeacherClassesView::subjectsOf)
                .setHeader(I18n.t("edyra.studio.classes.subjects"))
                .setFlexGrow(2);
        StudioGridColumns.actionsColumn(grid, List.of(
                StudioGridColumns.RowAction.of(VaadinIcon.EYE,
                        I18n.t("edyra.studio.classes.open"), this::openClassSheet)));
        return true;
    }

    @Override
    protected boolean matchesSearch(TeacherClassDto item, String search) {
        // Pilot applies this search before pagination.
        return true;
    }

    @Override
    protected void openCreateDialog() {
        throw new UnsupportedOperationException("Classes are managed by EDYRA Pilot");
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar filterBar = new FilterBar();
        filterBar.addTextFilter("edyra.studio.classes.level",
                value -> pendingLevel = blankToNull(value));
        filterBar.addTextFilter("edyra.studio.classes.subject",
                value -> pendingSubject = blankToNull(value));
        filterBar.setOnApply(criteria -> {
            appliedLevel = pendingLevel;
            appliedSubject = pendingSubject;
            loadPage(0);
        });
        filterBar.setOnClear(() -> {
            pendingLevel = null;
            pendingSubject = null;
            appliedLevel = null;
            appliedSubject = null;
            loadPage(0);
        });
        return filterBar;
    }

    @Override
    protected Component buildPreToolbarContent() {
        freshness.addClassName("studio-class-sheet__source");
        VerticalLayout content = new VerticalLayout(new TeacherContextPanel(contextHolder), freshness);
        content.setWidthFull();
        content.setPadding(false);
        content.setSpacing(false);
        return content;
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"studio-teacher-classes"};
    }

    @Override
    protected String getTitleKey() {
        return "edyra.studio.classes.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "edyra.studio.classes.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "edyra.studio.classes.open";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "edyra.studio.classes.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "edyra.studio.classes.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "edyra.studio.classes.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USERS;
    }

    @Override
    protected String getLoadErrorKey() {
        return "edyra.studio.classes.load-failed";
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }

    public void openClassSheet(TeacherClassDto item) {
        try {
            ResponseEntity<TeacherClassDetailsDto> response = scheduleService.getMyClass(item.getCode());
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                showLoadError();
                return;
            }
            new TeacherClassDetailsDialog(scheduleService, attendanceService, response.getBody()).open();
        } catch (RuntimeException exception) {
            log.error("Unable to load teacher class details for {}", item.getCode(), exception);
            showLoadError();
        }
    }

    private void showLoadError() {
        Notification notification = Notification.show(I18n.t("edyra.studio.classes.load-failed"));
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private static String sourceWithFreshness(LocalDateTime generatedAt) {
        return generatedAt == null
                ? I18n.t("edyra.studio.classes.source-pilot-classes")
                : I18n.t("edyra.studio.classes.source-pilot-classes-updated", generatedAt.toString());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String valueOrDash(String value) {
        return Objects.toString(blankToNull(value), "-");
    }

    static String subjectsOf(TeacherClassDto item) {
        return item.getSubjects() == null ? "" : item.getSubjects().stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(subject -> !subject.isEmpty())
                .collect(Collectors.joining(", "));
    }
}
