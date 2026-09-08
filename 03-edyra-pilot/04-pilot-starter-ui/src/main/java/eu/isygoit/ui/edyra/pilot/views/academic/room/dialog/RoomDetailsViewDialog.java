package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

public class RoomDetailsViewDialog extends DetailsViewDialog {

    private final RoomDto dto;

    public RoomDetailsViewDialog(RoomDto dto) {
        super(I18n.t("room.dialog.details.title", dto.getName()));
        this.dto = dto;
        setWidth("600px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("room.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.name"), dto.getName());
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("room.field.code"), dto.getCode());
        addFieldToGrid(idGrid, VaadinIcon.COGS, I18n.t("room.field.type"), dto.getType().name());
        addFieldToGrid(idGrid, VaadinIcon.USERS, I18n.t("room.field.capacity"), String.valueOf(dto.getCapacity()));
        addFieldToGrid(idGrid, VaadinIcon.FLAG_O, I18n.t("room.field.floor"), dto.getFloor());
        addFieldToGrid(idGrid, VaadinIcon.BUILDING, I18n.t("room.field.building"), dto.getBuilding());
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("room.field.status"), dto.getStatus().name());
        content.add(createSection(I18n.t("room.dialog.details.section.identification"), idGrid));

        Div equipGrid = createDetailGrid();
        addFieldToGrid(equipGrid, VaadinIcon.LIGHTBULB, I18n.t("room.field.has.projector"), dto.getHasProjector() ? I18n.t("common.yes") : I18n.t("common.no"));
        addFieldToGrid(equipGrid, VaadinIcon.TABLE, I18n.t("room.field.has.whiteboard"), dto.getHasWhiteboard() ? I18n.t("common.yes") : I18n.t("common.no"));
        addFieldToGrid(equipGrid, VaadinIcon.CONNECT_O, I18n.t("room.field.has.wifi"), dto.getHasWiFi() ? I18n.t("common.yes") : I18n.t("common.no"));
        content.add(createSection(I18n.t("room.dialog.details.section.equipment"), equipGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("room.field.description"), dto.getDescription());
            content.add(createSection(I18n.t("room.dialog.details.section.description"), descGrid));
        }

        add(content);
    }
}