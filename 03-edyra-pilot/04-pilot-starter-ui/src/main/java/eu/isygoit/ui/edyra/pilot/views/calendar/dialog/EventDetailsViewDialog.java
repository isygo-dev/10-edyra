package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDateTime;

/**
 * Read-only view of a {@link CalendarEventDto}: every field except {@code id} (never displayed).
 */
public class EventDetailsViewDialog extends PilotDetailsDialog {

    private final CalendarEventDto dto;

    public EventDetailsViewDialog(CalendarEventDto dto) {
        super(I18n.t("calendar.dialog.details.title", dash(dto.getTitle())));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String dateTime(LocalDateTime value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String yesNo(Boolean value) {
        return Boolean.TRUE.equals(value) ? I18n.t("record.yes") : I18n.t("record.no");
    }

    private void buildContent() {
        Div general = createDetailGrid();
        addFieldToGrid(general, VaadinIcon.BOOK, I18n.t("calendar.field.title"), dash(dto.getTitle()));
        PilotEnumTag.addDetailField(general, VaadinIcon.FOLDER, I18n.t("calendar.field.category"),
                dto.getCategory(), "calendar.category");
        PilotEnumTag.addDetailField(general, VaadinIcon.CHECK_CIRCLE, I18n.t("calendar.field.status"),
                dto.getStatus(), "calendar.status");
        PilotEnumTag.addDetailField(general, VaadinIcon.FLAG, I18n.t("calendar.field.priority"),
                dto.getPriority(), "calendar.priority");
        addFieldToGrid(general, VaadinIcon.CALENDAR, I18n.t("calendar.field.start"), dateTime(dto.getStartTime()));
        addFieldToGrid(general, VaadinIcon.CALENDAR_CLOCK, I18n.t("calendar.field.end"), dateTime(dto.getEndTime()));
        addFieldToGrid(general, VaadinIcon.CLOCK, I18n.t("calendar.field.allDay"), yesNo(dto.getAllDay()));
        addFieldToGrid(general, VaadinIcon.MAP_MARKER, I18n.t("calendar.field.location"), dash(dto.getLocation()));
        addFieldToGrid(general, VaadinIcon.BOOK, I18n.t("calendar.field.classCode"), dash(dto.getClassCode()));
        addFieldToGrid(general, VaadinIcon.HOME, I18n.t("calendar.field.roomCode"), dash(dto.getRoomCode()));
        addFieldToGrid(general, VaadinIcon.USER_STAR, I18n.t("calendar.field.owner"), dash(dto.getOwner()));
        addFieldToGrid(general, VaadinIcon.CAMERA, I18n.t("calendar.field.videoConferenceUrl"),
                dash(dto.getVideoConferenceUrl()));
        addTab(I18n.t("pilot.dialog.tab.general"), createSection(I18n.t("pilot.dialog.tab.general"), general));

        Div more = createDetailGrid();
        addFieldToGrid(more, VaadinIcon.FILE_TEXT, I18n.t("calendar.field.description"), dash(dto.getDescription()));
        addFieldToGrid(more, VaadinIcon.USERS, I18n.t("calendar.field.participants"),
                dto.getParticipants() == null || dto.getParticipants().isEmpty()
                        ? "-" : String.join(", ", dto.getParticipants()));
        addFieldToGrid(more, VaadinIcon.REFRESH, I18n.t("calendar.field.recurrenceRule"),
                dash(dto.getRecurrenceRule()));
        addFieldToGrid(more, VaadinIcon.CALENDAR_CLOCK, I18n.t("calendar.field.recurrenceEnd"),
                dateTime(dto.getRecurrenceEnd()));
        addFieldToGrid(more, VaadinIcon.BAN, I18n.t("calendar.field.cancellationReason"),
                dash(dto.getCancellationReason()));
        addTab(I18n.t("calendar.field.description"), createSection(I18n.t("calendar.field.description"), more));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
