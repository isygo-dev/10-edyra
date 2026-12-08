package eu.isygoit.ui.edyra.studio.views.assignments;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherAssignmentDto;
import eu.isygoit.dto.data.TeacherReasonDto;
import eu.isygoit.edyra.feign.studio.TeacherAssignmentFeignService;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordCard;
import eu.isygoit.ui.edyra.studio.context.TeacherContextHolder;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioCalls;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioReasonDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioRecordListView;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog;
import jakarta.annotation.security.PermitAll;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The teacher's homework: create, publish to a class, change the due date, close or cancel. Publish-only in this
 * release (students do not submit work here). Homework is a STUDIO record; the class comes from PILOT and is only
 * referenced.
 */
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/assignments", layout = EdyraStudioMainLayout.class)
@PermitAll
public class TeacherAssignmentsView extends StudioRecordListView<TeacherAssignmentDto> implements HasDynamicTitle {

    static final String STATUS_PREFIX = "edyra.studio.assignment.status";
    static final String TYPE_PREFIX = "edyra.studio.assignment.type";

    private final TeacherAssignmentFeignService service;
    private final TeacherTeachingCatalog catalog;

    public TeacherAssignmentsView(TeacherContextHolder contextHolder, TeacherAssignmentFeignService service,
                                  TeacherTeachingCatalog catalog) {
        super(contextHolder, "edyra.studio.nav.assignments", "edyra.studio.assignments.subtitle",
                "edyra.studio.assignments.create", "edyra.studio.assignments.search", VaadinIcon.TASKS,
                "edyra.studio.assignments.empty.title", "edyra.studio.assignments.empty.message",
                Arrays.stream(IEnumAssignmentStatus.Types.values()).map(Enum::name).toList(), STATUS_PREFIX);
        this.service = service;
        this.catalog = catalog;
        initPaginatedView();
    }

    @Override
    protected StudioPageDto<TeacherAssignmentDto> fetch(String search, String status, int page, int size) {
        return StudioCalls.body(service.findMyAssignments(search, status, null, page, size));
    }

    /**
     * Table mode: the same page as the cards, with the card actions in the last column.
     */
    @Override
    protected boolean configureGrid(Grid<TeacherAssignmentDto> grid) {
        grid.addColumn(TeacherAssignmentDto::getTitle).setHeader(I18n.t("edyra.studio.assignments.column.title"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(TeacherAssignmentDto::getClassName).setHeader(I18n.t("edyra.studio.assignments.column.class"))
                .setAutoWidth(true);
        grid.addColumn(TeacherAssignmentDto::getSubjectName)
                .setHeader(I18n.t("edyra.studio.assignments.column.subject")).setAutoWidth(true);
        grid.addComponentColumn(assignment -> StudioEnumTag.of(assignment.getType(), TYPE_PREFIX))
                .setHeader(I18n.t("edyra.studio.assignments.column.type")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(assignment -> assignment.getDueDate() == null ? ""
                        : LocaleAwareDateFormat.format(assignment.getDueDate()))
                .setHeader(I18n.t("edyra.studio.assignments.due")).setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(assignment -> StudioEnumTag.of(assignment.getStatus(), STATUS_PREFIX))
                .setHeader(I18n.t("edyra.studio.list.status")).setAutoWidth(true).setFlexGrow(0);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected StudioRecordCard card(TeacherAssignmentDto assignment) {
        IEnumAssignmentStatus.Types status = assignment.getStatus();
        String subtitle = Stream.of(assignment.getClassName(), assignment.getSubjectName())
                .filter(StringUtils::hasText).collect(Collectors.joining(" · "));
        boolean overdue = status == IEnumAssignmentStatus.Types.PUBLISHED && assignment.getDueDate() != null
                && assignment.getDueDate().isBefore(LocalDateTime.now());
        StudioRecordCard.Builder card = StudioRecordCard.of(VaadinIcon.TASKS, assignment.getTitle())
                .subtitle(subtitle)
                .status(StudioEnumTag.of(status, STATUS_PREFIX))
                .tag(StudioEnumTag.of(assignment.getType(), TYPE_PREFIX))
                .row(VaadinIcon.CALENDAR_CLOCK, I18n.t("edyra.studio.assignments.due"),
                        assignment.getDueDate() == null ? null : LocaleAwareDateFormat.format(assignment.getDueDate()))
                .row(VaadinIcon.TIME_BACKWARD, I18n.t("edyra.studio.assignments.previous-due"),
                        assignment.getPreviousDueDate() == null
                                ? null : LocaleAwareDateFormat.format(assignment.getPreviousDueDate()))
                .row(VaadinIcon.WARNING, overdue ? I18n.t("edyra.studio.assignments.overdue.value") : null)
                .row(VaadinIcon.BAN, I18n.t("edyra.studio.assignments.cancel-reason"),
                        status == IEnumAssignmentStatus.Types.CANCELLED ? assignment.getCancellationReason() : null);
        if (status == IEnumAssignmentStatus.Types.DRAFT) {
            card.action(VaadinIcon.EDIT, I18n.t("edyra.studio.list.edit"), () -> edit(assignment))
                    .action(VaadinIcon.UPLOAD, I18n.t("edyra.studio.assignments.publish"), () -> publish(assignment))
                    .dangerAction(VaadinIcon.TRASH, I18n.t("edyra.studio.assignments.delete"),
                            () -> delete(assignment))
                    .onClick(() -> edit(assignment));
        } else if (status == IEnumAssignmentStatus.Types.PUBLISHED) {
            card.action(VaadinIcon.EDIT, I18n.t("edyra.studio.list.edit"), () -> edit(assignment))
                    .action(VaadinIcon.CHECK, I18n.t("edyra.studio.assignments.close"), () -> close(assignment))
                    .dangerAction(VaadinIcon.BAN, I18n.t("edyra.studio.assignments.cancel"),
                            () -> cancel(assignment))
                    .onClick(() -> edit(assignment));
        }
        return card.build();
    }

    @Override
    protected void create() {
        new AssignmentDialog(service, catalog, null, this::reload).open();
    }

    private void edit(TeacherAssignmentDto assignment) {
        new AssignmentDialog(service, catalog, assignment, this::reload).open();
    }

    private void publish(TeacherAssignmentDto assignment) {
        try {
            StudioCalls.body(service.publishMyAssignment(assignment.getId()));
            notifySuccess(I18n.t("edyra.studio.assignments.published"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    private void close(TeacherAssignmentDto assignment) {
        try {
            StudioCalls.body(service.closeMyAssignment(assignment.getId()));
            notifySuccess(I18n.t("edyra.studio.assignments.closed"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    private void cancel(TeacherAssignmentDto assignment) {
        new StudioReasonDialog("edyra.studio.assignments.cancel", "edyra.studio.assignments.cancel.help",
                reason -> StudioCalls.body(service.cancelMyAssignment(assignment.getId(),
                        new TeacherReasonDto(reason))),
                () -> {
                    notifySuccess(I18n.t("edyra.studio.assignments.cancelled"));
                    reload();
                }).open();
    }

    private void delete(TeacherAssignmentDto assignment) {
        try {
            service.deleteMyAssignment(assignment.getId());
            notifySuccess(I18n.t("edyra.studio.assignments.deleted"));
            reload();
        } catch (RuntimeException failure) {
            notifyFailure(failure);
        }
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav.assignments");
    }
}
