package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen.dialog;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.enums.IEnumCanteenReservationStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.schoollife.dialog.SchoolLifeRecordFormDialog;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class CanteenReservationDialogs {

    private final CanteenReservationServiceApi service;
    private final StudentServiceApi studentService;
    private final Runnable onChange;
    private final Consumer<Boolean> loading;

    public CanteenReservationDialogs(CanteenReservationServiceApi service, StudentServiceApi studentService,
                                     Runnable onChange, Consumer<Boolean> loading) {
        this.service = service;
        this.studentService = studentService;
        this.onChange = onChange;
        this.loading = loading;
    }

    public void openForm(CanteenReservationDto original) {
        new SchoolLifeRecordFormDialog<>("canteen.reservation", "canteen.reservation.dialog.section",
                VaadinIcon.CALENDAR_CLOCK, CanteenReservationDto.class, original,
                CanteenReservationDialogs::newReservation, service::create, service::update, loading,
                CanteenReservationDto::getId, onChange, (dialog, form) -> {
            dialog.addStudentField(form, "studentCode", "canteen.reservation.field.student",
                    "canteen.reservation.error.student.required", studentService);
            dialog.addTextField(form, "menuCode", "canteen.reservation.field.menu",
                    "canteen.reservation.error.menu.required", 100);
            dialog.addDatePicker(form, "mealDate", "canteen.reservation.field.date",
                    "canteen.reservation.error.date.required");
            dialog.addIntegerField(form, "quantity", "canteen.reservation.field.quantity",
                    "canteen.reservation.error.quantity.required").setMin(1);
            dialog.addEnumField(form, "status", "canteen.reservation.field.status",
                    "canteen.reservation.error.status.required", IEnumCanteenReservationStatus.Types.class,
                    "canteen.reservation.status.");
        }).open();
    }

    public void openDetails(CanteenReservationDto dto) {
        new SchoolLifeRecordDetailsDialog(
                "canteen.reservation.dialog.details.title", dto.getStudentCode(),
                List.of(
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.TAG,
                                "canteen.reservation.field.code", dto.getCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.USER,
                                "canteen.reservation.field.student", dto.getStudentCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.MENU,
                                "canteen.reservation.field.menu", dto.getMenuCode()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALENDAR,
                                "canteen.reservation.field.date", dto.getMealDate()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CALC,
                                "canteen.reservation.field.quantity", dto.getQuantity()),
                        new SchoolLifeRecordDetailsDialog.Detail(VaadinIcon.CHECK,
                                "canteen.reservation.field.status",
                                dto.getStatus() == null ? null : I18n.t(
                                        "canteen.reservation.status." + dto.getStatus().name())))).open();
    }

    public void openDelete(CanteenReservationMinDto item) {
        new DeleteActionDialog(new DeleteActionDialog.Texts(
                I18n.t("canteen.reservation.delete.title"),
                I18n.t("canteen.reservation.delete.confirmation", item.getStudentCode()),
                I18n.t("canteen.reservation.delete.confirm"),
                I18n.t("canteen.reservation.delete.invalid.code"),
                I18n.t("canteen.reservation.delete.success"),
                detail -> I18n.t("canteen.reservation.delete.error", detail)),
                () -> service.delete(item.getId()), onChange, loading, null).open();
    }

    private static CanteenReservationDto newReservation() {
        CanteenReservationDto dto = new CanteenReservationDto();
        dto.setMealDate(LocalDate.now());
        dto.setQuantity(1);
        dto.setStatus(IEnumCanteenReservationStatus.Types.RESERVED);
        return dto;
    }
}