package eu.isygoit.ui.edyra.pilot.views.schoollife.transport;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.dto.data.StudentTransportAssignmentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeRecordCard;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordFormDialog;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/transport", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN", "TRANSPORT_MANAGER"})
public class TransportAssignmentsView extends AbstractPaginatedView<StudentTransportAssignmentMinDto> {

    private final StudentTransportAssignmentServiceApi service;
    private final StudentServiceApi studentService;

    @Autowired
    public TransportAssignmentsView(StudentTransportAssignmentServiceApi service, StudentServiceApi studentService) {
        this.service = service;
        this.studentService = studentService;
        initPaginatedView();
    }

    @Override
    protected PaginatedResponseDto<StudentTransportAssignmentMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response == null ? null : response.getBody();
    }

    @Override
    protected Component renderItem(StudentTransportAssignmentMinDto item) {
        Button details = SchoolLifeViewSupport.action(VaadinIcon.EYE,
                I18n.t("transport.assignment.details"), () -> viewDetails(item));
        Button edit = SchoolLifeViewSupport.action(VaadinIcon.EDIT,
                I18n.t("transport.assignment.edit"), () -> edit(item));
        Button delete = SchoolLifeViewSupport.action(VaadinIcon.TRASH,
                I18n.t("transport.assignment.delete"), () -> delete(item));
        return new SchoolLifeRecordCard(this, item.getStudentCode(),
                List.of(
                        SchoolLifeViewSupport.row(VaadinIcon.BUS, "transport.assignment.field.route", item.getRouteCode()),
                        SchoolLifeViewSupport.row(VaadinIcon.USER, "transport.assignment.field.responsible",
                                item.getTransportResponsible()),
                        SchoolLifeViewSupport.row(VaadinIcon.MAP_MARKER, "transport.assignment.field.pickup",
                                item.getPickupLocation()),
                        SchoolLifeViewSupport.row(VaadinIcon.MAP_MARKER, "transport.assignment.field.dropoff",
                                item.getDropoffLocation())),
                List.of(details, edit, delete));
    }

    @Override
    protected boolean configureGrid(Grid<StudentTransportAssignmentMinDto> table) {
        table.addColumn(StudentTransportAssignmentMinDto::getStudentCode)
                .setHeader(I18n.t("transport.assignment.field.student")).setAutoWidth(true).setSortable(true);
        table.addColumn(StudentTransportAssignmentMinDto::getRouteCode)
                .setHeader(I18n.t("transport.assignment.field.route")).setAutoWidth(true).setSortable(true);
        table.addColumn(item -> item.getTransportResponsible() == null || item.getTransportResponsible().isBlank()
                        ? I18n.t("transport.safety.unassigned") : item.getTransportResponsible())
                .setHeader(I18n.t("transport.assignment.field.responsible")).setAutoWidth(true);
        table.addColumn(StudentTransportAssignmentMinDto::getPickupLocation)
                .setHeader(I18n.t("transport.assignment.field.pickup")).setAutoWidth(true);
        table.addColumn(StudentTransportAssignmentMinDto::getDropoffLocation)
                .setHeader(I18n.t("transport.assignment.field.dropoff")).setAutoWidth(true);
        table.addColumn(StudentTransportAssignmentMinDto::isActive)
                .setHeader(I18n.t("transport.assignment.field.active")).setAutoWidth(true);
        addCardActionsColumn(table);
        return true;
    }

    @Override
    protected boolean matchesSearch(StudentTransportAssignmentMinDto item, String search) {
        return SchoolLifeViewSupport.contains(search, item.getCode(), item.getStudentCode(), item.getRouteCode(),
                item.getTransportResponsible(), item.getPickupLocation(), item.getDropoffLocation());
    }

    @Override
    protected void openCreateDialog() {
        openForm(null);
    }

    public void edit(StudentTransportAssignmentMinDto item) {
        loadFull(item).ifPresent(this::openForm);
    }

    private void openForm(StudentTransportAssignmentDto original) {
        new SchoolLifeRecordFormDialog<>("transport.assignment", "transport.assignment.dialog.section",
                VaadinIcon.BUS, StudentTransportAssignmentDto.class, original, this::newAssignment,
                service::create, service::update, this::showLoading, StudentTransportAssignmentDto::getId,
                this::refresh, (dialog, form) -> {
            dialog.addStudentField(form, "studentCode", "transport.assignment.field.student",
                    "transport.assignment.error.student.required", studentService);
            dialog.addTextField(form, "routeCode", "transport.assignment.field.route",
                    "transport.assignment.error.route.required", 100);
            dialog.addTextField(form, "transportResponsible",
                    "transport.assignment.field.responsible", null, 100);
            dialog.addTextField(form, "pickupLocation", "transport.assignment.field.pickup",
                    "transport.assignment.error.pickup.required", 255);
            dialog.addTextField(form, "dropoffLocation", "transport.assignment.field.dropoff",
                    "transport.assignment.error.dropoff.required", 255);
            var latitude = dialog.addNumberField(form, "pickupLatitude",
                    "transport.assignment.field.latitude");
            latitude.setMin(-90);
            latitude.setMax(90);
            var longitude = dialog.addNumberField(form, "pickupLongitude",
                    "transport.assignment.field.longitude");
            longitude.setMin(-180);
            longitude.setMax(180);
            dialog.addCheckbox(form, "active", "transport.assignment.field.active");
        }).open();
    }

    private StudentTransportAssignmentDto newAssignment() {
        StudentTransportAssignmentDto dto = new StudentTransportAssignmentDto();
        dto.setActive(true);
        return dto;
    }

    public void viewDetails(StudentTransportAssignmentMinDto item) {
        loadFull(item).ifPresent(dto -> new SchoolLifeRecordDetailsDialog(
                "transport.assignment.dialog.details.title", dto.getStudentCode(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "transport.assignment.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.USER,
                                "transport.assignment.field.student", dto.getStudentCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.BUS,
                                "transport.assignment.field.route", dto.getRouteCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.USER,
                                "transport.assignment.field.responsible", dto.getTransportResponsible()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MAP_MARKER,
                                "transport.assignment.field.pickup", dto.getPickupLocation()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MAP_MARKER,
                                "transport.assignment.field.dropoff", dto.getDropoffLocation()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MAP_MARKER,
                                "transport.assignment.field.latitude", dto.getPickupLatitude()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MAP_MARKER,
                                "transport.assignment.field.longitude", dto.getPickupLongitude()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CHECK,
                                "transport.assignment.field.active", dto.isActive()))).open());
    }

    public void delete(StudentTransportAssignmentMinDto item) {
        new DeleteActionDialog(new DeleteActionDialog.Texts(
                I18n.t("transport.assignment.delete.title"),
                I18n.t("transport.assignment.delete.confirmation", item.getStudentCode()),
                I18n.t("transport.assignment.delete.confirm"),
                I18n.t("transport.assignment.delete.invalid.code"),
                I18n.t("transport.assignment.delete.success"),
                detail -> I18n.t("transport.assignment.delete.error", detail)),
                () -> service.delete(item.getId()), this::refresh, this::showLoading, null).open();
    }

    private java.util.Optional<StudentTransportAssignmentDto> loadFull(StudentTransportAssignmentMinDto item) {
        try {
            var response = service.findById(item.getId());
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Transport assignment could not be loaded");
            }
            return java.util.Optional.of(response.getBody());
        } catch (Exception exception) {
            log.error("Cannot load transport assignment {}", item.getId(), exception);
            Notification.show(I18n.t("transport.assignment.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return java.util.Optional.empty();
        }
    }

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"school-life-view", "transport-assignment-view"};
    }

    @Override
    protected String getTitleKey() {
        return "transport.assignment.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "transport.assignment.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "transport.assignment.view.create";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "transport.assignment.view.search";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "transport.assignment.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "transport.assignment.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.BUS;
    }

    @Override
    public String getPageTitle() {
        return I18n.t(getTitleKey());
    }
}
