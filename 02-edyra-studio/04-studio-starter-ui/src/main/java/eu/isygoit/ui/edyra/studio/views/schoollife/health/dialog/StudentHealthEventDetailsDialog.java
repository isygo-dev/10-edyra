package eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

public final class StudentHealthEventDetailsDialog extends StudioDetailsDialog {

    public StudentHealthEventDetailsDialog(StudentHealthEventDto dto) {
        super(I18n.t("health.dialog.details.title", dto.getStudentCode()));
        applyWidth(StudioDialogLayout.WIDTH_M);
        Div details = createDetailGrid();
        addFieldToGrid(details, VaadinIcon.USER, I18n.t("health.field.student"), dash(dto.getStudentCode()));
        addFieldToGrid(details, VaadinIcon.CALENDAR_CLOCK,
                I18n.t("health.field.event-at"), dash(dto.getEventAt()));
        StudioEnumTag.addDetailField(details, VaadinIcon.TAG,
                I18n.t("health.field.category"), dto.getCategory(), "health.category");
        StudioEnumTag.addDetailField(details, VaadinIcon.HEART,
                I18n.t("health.field.status"), dto.getStatus(), "health.status");
        addFieldToGrid(details, VaadinIcon.PHONE, I18n.t("health.field.guardian-notified"),
                Boolean.TRUE.equals(dto.getGuardianNotified()) ? I18n.t("common.yes") : I18n.t("common.no"));
        addFieldToGrid(details, VaadinIcon.CALENDAR_CLOCK, I18n.t("health.field.guardian-notified-at"),
                dash(dto.getGuardianNotifiedAt()));
        addFieldToGrid(details, VaadinIcon.CALENDAR, I18n.t("health.field.follow-up-date"),
                dash(dto.getFollowUpDate()));
        addFieldToGrid(details, VaadinIcon.USER_STAR, I18n.t("health.field.handled-by"),
                dash(dto.getHandledBy()));
        addTab(I18n.t("studio.dialog.tab.general"),
                createSection(I18n.t("studio.dialog.tab.general"), details));
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
