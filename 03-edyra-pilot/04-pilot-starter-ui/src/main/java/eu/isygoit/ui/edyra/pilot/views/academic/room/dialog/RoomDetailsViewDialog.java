package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

/**
 * Read-only view of a {@link RoomDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only.
 */
public class RoomDetailsViewDialog extends PilotDetailsDialog {

    private final RoomDto dto;

    public RoomDetailsViewDialog(RoomDto dto) {
        super(I18n.t("room.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String yesNo(Boolean b) {
        return Boolean.TRUE.equals(b) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.name"), dash(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("room.field.code"), dash(dto.getCode()));
        PilotEnumTag.addDetailField(idGrid, VaadinIcon.COGS, I18n.t("room.field.type"),
                dto.getType(), "room.type");
        addFieldToGrid(idGrid, VaadinIcon.USERS, I18n.t("room.field.capacity"), dash(dto.getCapacity()));
        PilotEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("room.field.status"),
                dto.getStatus(), "room.status");
        addFieldToGrid(idGrid, VaadinIcon.FLAG_O, I18n.t("room.field.floor"), dash(dto.getFloor()));
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.building"), dash(dto.getBuilding()));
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
        addTab(I18n.t("room.dialog.details.section.equipment"),
                createSection(I18n.t("room.dialog.details.section.equipment"), equipGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("room.field.description"),
                    dto.getDescription());
            addTab(I18n.t("room.dialog.details.section.description"),
                    createSection(I18n.t("room.dialog.details.section.description"), descGrid));
        }

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
