package eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

public final class StudentAttendanceDetailsDialog extends StudioDetailsDialog {

    public StudentAttendanceDetailsDialog(StudentAttendanceDto dto) {
        super(I18n.t("attendance.dialog.details.title", dto.getStudentCode()));
        applyWidth(StudioDialogLayout.WIDTH_M);
        Div details = createDetailGrid();
        addFieldToGrid(details, VaadinIcon.USER, I18n.t("attendance.field.student"), dash(dto.getStudentCode()));
        addFieldToGrid(details, VaadinIcon.USERS, I18n.t("attendance.field.class"), dash(dto.getClassCode()));
        addFieldToGrid(details, VaadinIcon.CALENDAR, I18n.t("attendance.field.date"), dash(dto.getAttendanceDate()));
        StudioEnumTag.addDetailField(details, VaadinIcon.CLIPBOARD_CHECK,
                I18n.t("attendance.field.status"), dto.getStatus(), "attendance.status");
        addFieldToGrid(details, VaadinIcon.CLOCK, I18n.t("attendance.field.arrival"), dash(dto.getArrivalTime()));
        addFieldToGrid(details, VaadinIcon.USER_STAR,
                I18n.t("attendance.field.recorded-by"), dash(dto.getRecordedBy()));
        addFieldToGrid(details, VaadinIcon.FILE_TEXT, I18n.t("attendance.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("studio.dialog.tab.general"),
                createSection(I18n.t("studio.dialog.tab.general"), details));
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
