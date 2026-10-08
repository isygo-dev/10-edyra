package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;

public class RoomDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter AUDIT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final RoomDto dto;

    public RoomDetailsViewDialog(RoomDto dto) {
        super(I18n.t("room.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        setWidth("600px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String yesNo(Boolean b) {
        return Boolean.TRUE.equals(b) ? I18n.t("common.yes") : I18n.t("common.no");
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.name"), nz(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("room.field.code"), nz(dto.getCode()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.COGS, I18n.t("room.field.type"),
                dto.getType(), "room.type");
        addFieldToGrid(idGrid, VaadinIcon.USERS, I18n.t("room.field.capacity"),
                dto.getCapacity() != null ? String.valueOf(dto.getCapacity()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.LIST, "Equipment",
                dto.getEquipment() == null ? "-" : String.join(", ", dto.getEquipment()));
        addFieldToGrid(idGrid, VaadinIcon.FLAG_O, I18n.t("room.field.floor"), nz(dto.getFloor()));
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.building"), nz(dto.getBuilding()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("room.field.status"),
                dto.getStatus(), "room.status");
        addTab(I18n.t("room.dialog.details.section.identification"),
                createSection(I18n.t("room.dialog.details.section.identification"), idGrid));

        Div equipGrid = createDetailGrid();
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

        Div auditGrid = createDetailGrid();
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Created by", nz(dto.getCreatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Created at",
                dto.getCreateDate() == null ? "-" : dto.getCreateDate().format(AUDIT_FMT));
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Updated by", nz(dto.getUpdatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Updated at",
                dto.getUpdateDate() == null ? "-" : dto.getUpdateDate().format(AUDIT_FMT));
        addTab("Audit", createSection("Audit", auditGrid));
    }
}