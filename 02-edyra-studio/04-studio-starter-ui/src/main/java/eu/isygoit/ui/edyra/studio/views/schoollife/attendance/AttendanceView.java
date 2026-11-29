package eu.isygoit.ui.edyra.studio.views.schoollife.attendance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog.CreateStudentAttendanceDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog.DeleteStudentAttendanceDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog.StudentAttendanceDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog.UpdateStudentAttendanceDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/attendance", layout = EdyraStudioMainLayout.class)
@PermitAll
public class AttendanceView extends AbstractPaginatedView<StudentAttendanceMinDto> implements AfterNavigationObserver {

    private final StudentAttendanceServiceApi service;
    private final StudentServiceApi studentService;

    @Autowired
    public AttendanceView(StudentAttendanceServiceApi service, StudentServiceApi studentService) {
        this.service = service;
        this.studentService = studentService;
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<StudentAttendanceMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(StudentAttendanceMinDto item) {
        return new StudentAttendanceCard(this, item);
    }

    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<StudentAttendanceMinDto> grid) {
        grid.addColumn(StudentAttendanceMinDto::getStudentCode)
                .setHeader(I18n.t("attendance.field.student")).setAutoWidth(true).setSortable(true);
        grid.addColumn(StudentAttendanceMinDto::getClassCode)
                .setHeader(I18n.t("attendance.field.class")).setAutoWidth(true);
        grid.addColumn(StudentAttendanceMinDto::getAttendanceDate)
                .setHeader(I18n.t("attendance.field.date")).setAutoWidth(true).setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("attendance.field.status"),
                StudentAttendanceMinDto::getStatus, "attendance.status");
        grid.addColumn(StudentAttendanceMinDto::getArrivalTime)
                .setHeader(I18n.t("attendance.field.arrival")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(StudentAttendanceMinDto item, String search) {
        if (search == null || search.isBlank()) return true;
        String query = search.toLowerCase();
        return contains(item.getCode(), query)
                || contains(item.getStudentCode(), query)
                || contains(item.getClassCode(), query)
                || (item.getStatus() != null && contains(item.getStatus().name(), query));
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    @Override
    protected void openCreateDialog() {
        new CreateStudentAttendanceDialog(this, service, studentService, this::refresh).open();
    }

    public void edit(StudentAttendanceMinDto item) {
        StudentAttendanceDto dto = loadFull(item);
        if (dto != null) {
            new UpdateStudentAttendanceDialog(this, service, studentService, dto, this::refresh).open();
        }
    }

    public void viewDetails(StudentAttendanceMinDto item) {
        StudentAttendanceDto dto = loadFull(item);
        if (dto != null) {
            new StudentAttendanceDetailsDialog(dto).open();
        }
    }

    private StudentAttendanceDto loadFull(StudentAttendanceMinDto item) {
        try {
            var response = service.findById(item.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Attendance record could not be loaded");
            }
            return response.getBody();
        } catch (Exception exception) {
            log.error("Cannot load attendance record {}", item.getId(), exception);
            Notification.show(I18n.t("attendance.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return null;
        }
    }

    public void delete(StudentAttendanceMinDto item) {
        new DeleteStudentAttendanceDialog(this, service, item, this::refresh).open();
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-life-view", "attendance-view"};
    }

    @Override
    protected String getTitleKey() {
        return "attendance.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "attendance.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "attendance.view.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "attendance.view.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "attendance.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "attendance.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CLIPBOARD_CHECK;
    }

    @Override
    protected String getLoadErrorKey() {
        return "attendance.load.error";
    }

    public StudentAttendanceServiceApi service() {
        return service;
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        event.getLocation().getQueryParameters().getSingleParameter("briefId")
                .ifPresent(value -> openBriefRecord(value));
    }

    private void openBriefRecord(String value) {
        try {
            long id = Long.parseLong(value);
            var response = service.findById(id);
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Attendance record was not found");
            }
            new UpdateStudentAttendanceDialog(this, service, studentService,
                    response.getBody(), this::refresh).open();
        } catch (Exception exception) {
            log.error("Cannot open daily-brief attendance record {}", value, exception);
            Notification.show(I18n.t("attendance.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
