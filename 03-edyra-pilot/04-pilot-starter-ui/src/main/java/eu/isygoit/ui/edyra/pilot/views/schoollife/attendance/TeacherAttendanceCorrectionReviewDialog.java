package eu.isygoit.ui.edyra.pilot.views.schoollife.attendance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionDecisionDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionRequestDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.NoActionDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Slf4j
public class TeacherAttendanceCorrectionReviewDialog extends NoActionDialog {

    private final TeacherAttendanceServiceApi service;
    private final Runnable afterDecision;
    private final Grid<TeacherAttendanceCorrectionRequestDto> grid = new Grid<>();
    private final TextArea reviewReason = new TextArea();

    public TeacherAttendanceCorrectionReviewDialog(TeacherAttendanceServiceApi service, Runnable afterDecision) {
        super(I18n.t("attendance.correction.review.dialog-title"));
        this.service = service;
        this.afterDecision = afterDecision;
        setWidth("min(1100px, 96vw)");
        setMaxHeight("90vh");
        build();
        load();
        open();
    }

    private static String status(IEnumAttendanceStatus.Types status, java.time.LocalTime arrivalTime) {
        if (status == null) {
            return I18n.t("attendance.correction.review.unmarked");
        }
        String label = I18n.t("attendance.status." + status.name());
        return status == IEnumAttendanceStatus.Types.LATE && arrivalTime != null
                ? label + " (" + arrivalTime + ")" : label;
    }

    private void build() {
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getStudentCode)
                .setHeader(I18n.t("attendance.field.student")).setAutoWidth(true);
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getClassCode)
                .setHeader(I18n.t("attendance.field.class")).setAutoWidth(true);
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getSlotId)
                .setHeader(I18n.t("attendance.correction.review.slot")).setAutoWidth(true);
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getAttendanceDate)
                .setHeader(I18n.t("attendance.field.date")).setAutoWidth(true);
        grid.addColumn(item -> status(item.getFromStatus(), item.getFromArrivalTime()))
                .setHeader(I18n.t("attendance.correction.review.current")).setAutoWidth(true);
        grid.addColumn(item -> status(item.getToStatus(), item.getToArrivalTime()))
                .setHeader(I18n.t("attendance.correction.review.proposed")).setAutoWidth(true);
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getRequestedBy)
                .setHeader(I18n.t("attendance.correction.review.requested-by")).setAutoWidth(true);
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getRequestedAt)
                .setHeader(I18n.t("attendance.correction.review.requested-at")).setAutoWidth(true);
        grid.addColumn(TeacherAttendanceCorrectionRequestDto::getReason)
                .setHeader(I18n.t("attendance.correction.review.reason")).setAutoWidth(true);
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.setAllRowsVisible(true);
        grid.addThemeVariants(com.vaadin.flow.component.grid.GridVariant.LUMO_ROW_STRIPES, com.vaadin.flow.component.grid.GridVariant.LUMO_NO_BORDER);
        grid.addClassName("management-grid");

        reviewReason.setLabel(I18n.t("attendance.correction.review.review-reason"));
        reviewReason.setMaxLength(500);
        reviewReason.setWidthFull();

        Button approve = new Button(I18n.t("attendance.correction.review.approve"),
                event -> decide(true));
        approve.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button reject = new Button(I18n.t("attendance.correction.review.reject"),
                event -> decide(false));
        reject.addThemeVariants(ButtonVariant.LUMO_ERROR);
        HorizontalLayout actions = new HorizontalLayout(approve, reject);
        actions.setJustifyContentMode(com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode.END);
        actions.setWidthFull();
        VerticalLayout content = new VerticalLayout(grid, reviewReason, actions);
        content.setPadding(false);
        content.setWidthFull();
        add(content);
    }

    private void load() {
        try {
            ResponseEntity<List<TeacherAttendanceCorrectionRequestDto>> response =
                    service.getPendingAttendanceCorrections();
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("Pilot returned an unsuccessful response");
            }
            grid.setItems(response.getBody() == null ? List.of() : response.getBody());
        } catch (RuntimeException exception) {
            log.error("Unable to load pending attendance corrections", exception);
            notify(I18n.t("attendance.correction.review.error"), true);
        }
    }

    private void decide(boolean approved) {
        TeacherAttendanceCorrectionRequestDto selected = grid.asSingleSelect().getValue();
        if (selected == null) {
            notify(I18n.t("attendance.correction.review.select"), true);
            return;
        }
        try {
            ResponseEntity<TeacherAttendanceCorrectionRequestDto> response =
                    service.reviewAttendanceCorrection(selected.getId(),
                            TeacherAttendanceCorrectionDecisionDto.builder()
                                    .approved(approved)
                                    .reviewReason(reviewReason.getValue())
                                    .build());
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("Pilot could not review the attendance correction");
            }
            grid.asSingleSelect().clear();
            reviewReason.clear();
            load();
            afterDecision.run();
            notify(I18n.t(approved ? "attendance.correction.review.approved"
                    : "attendance.correction.review.rejected"), false);
        } catch (RuntimeException exception) {
            log.error("Unable to review attendance correction request {}", selected.getId(), exception);
            notify(I18n.t("attendance.correction.review.error"), true);
        }
    }

    private void notify(String message, boolean error) {
        Notification notification = Notification.show(message, 4000, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(error ? NotificationVariant.LUMO_ERROR : NotificationVariant.LUMO_SUCCESS);
    }
}
