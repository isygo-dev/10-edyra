package eu.isygoit.ui.edyra.studio.views.academic.room.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.RoomAvailabilityPeriodDto;
import eu.isygoit.dto.data.RoomClosedDateDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

/**
 * Read-only view of a {@link RoomDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only.
 */
public class RoomDetailsViewDialog extends StudioDetailsDialog {

    private final RoomDto dto;

    public RoomDetailsViewDialog(RoomDto dto) {
        super(I18n.t("room.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String yesNo(Boolean b) {
        return Boolean.TRUE.equals(b) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.name"), dash(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("room.field.code"), dash(dto.getCode()));
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.COGS, I18n.t("room.field.type"),
                dto.getType(), "room.type");
        addFieldToGrid(idGrid, VaadinIcon.USERS, I18n.t("room.field.capacity"), dash(dto.getCapacity()));
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("room.field.status"),
                dto.getStatus(), "room.status");
        addFieldToGrid(idGrid, VaadinIcon.FLAG_O, I18n.t("room.field.floor"), dash(dto.getFloor()));
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.building"), dash(dto.getBuilding()));
        addFieldToGrid(idGrid, VaadinIcon.MAP_MARKER, I18n.t("room.field.site"), dash(dto.getSite()));
        addTab(I18n.t("room.dialog.details.section.identification"),
                createSection(I18n.t("room.dialog.details.section.identification"), idGrid));

        Div equipGrid = createDetailGrid();
        addFieldToGrid(equipGrid, VaadinIcon.LIST, I18n.t("room.field.equipment"),
                dto.getEquipment() == null || dto.getEquipment().isEmpty()
                        ? "-" : String.join(", ", dto.getEquipment()));
        addFieldToGrid(equipGrid, VaadinIcon.LIGHTBULB, I18n.t("room.field.has.projector"),
                yesNo(dto.getHasProjector()));
        addFieldToGrid(equipGrid, VaadinIcon.TABLE, I18n.t("room.field.has.whiteboard"),
                yesNo(dto.getHasWhiteboard()));
        addFieldToGrid(equipGrid, VaadinIcon.CONNECT_O, I18n.t("room.field.has.wifi"),
                yesNo(dto.getHasWiFi()));
        addFieldToGrid(equipGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("room.field.accessible"),
                yesNo(dto.getAccessible()));
        addTab(I18n.t("room.dialog.details.section.equipment"),
                createSection(I18n.t("room.dialog.details.section.equipment"), equipGrid));

        Div availabilityGrid = createDetailGrid();
        String periods = dto.getAvailabilityPeriods() == null || dto.getAvailabilityPeriods().isEmpty()
                ? I18n.t("room.availability.summary.all.day")
                : dto.getAvailabilityPeriods().stream()
                .filter(period -> period != null)
                .map(this::formatAvailabilityPeriod)
                .collect(java.util.stream.Collectors.joining("; "));
        addFieldToGrid(availabilityGrid, VaadinIcon.CLOCK, I18n.t("room.field.availability.periods"), periods);
        String scopedClosures = dto.getSchoolYearClosedDates() == null
                ? "" : dto.getSchoolYearClosedDates().stream()
                .filter(date -> date != null)
                .map(this::formatClosedDate)
                .collect(java.util.stream.Collectors.joining("; "));
        String legacyClosures = dto.getClosedDates() == null
                ? "" : dto.getClosedDates().stream().filter(date -> date != null)
                .map(Object::toString).collect(java.util.stream.Collectors.joining("; "));
        String closures = scopedClosures.isBlank() ? "-" : scopedClosures;
        if (!legacyClosures.isBlank()) {
            closures += (closures.equals("-") ? "" : "; ")
                    + I18n.t("room.closed.dates.legacy") + ": " + legacyClosures;
        }
        addFieldToGrid(availabilityGrid, VaadinIcon.CALENDAR, I18n.t("room.closed.date.input"), closures);
        addTab(I18n.t("room.dialog.section.availability"),
                createSection(I18n.t("room.dialog.section.availability"), availabilityGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("room.field.description"),
                    dto.getDescription());
            addTab(I18n.t("room.dialog.details.section.description"),
                    createSection(I18n.t("room.dialog.details.section.description"), descGrid));
        }

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private String formatAvailabilityPeriod(RoomAvailabilityPeriodDto period) {
        String year = period.getSchoolYear() == null
                ? I18n.t("room.closed.dates.legacy") : period.getSchoolYear();
        String day = period.getDayOfWeek() == null ? "-" : I18n.t("timetable.day." + period.getDayOfWeek().name());
        return day + " " + dash(period.getStartTime()) + "-" + dash(period.getEndTime()) + " (" + year + ")";
    }

    private String formatClosedDate(RoomClosedDateDto date) {
        return date.getDate() + " (" + (date.getSchoolYear() == null ? "-" : date.getSchoolYear()) + ")";
    }
}
