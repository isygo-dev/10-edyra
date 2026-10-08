package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class ResourceDetailsViewDialog extends PilotDetailsDialog {

    private final ResourceDto dto;

    public ResourceDetailsViewDialog(ResourceDto dto) {
        super(I18n.t("resource.dialog.details.title", safeText(dto.getName())));
        this.dto = dto;
        setWidth("760px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private String formatDate(java.time.LocalDate value) {
        return value == null ? "-" : value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "-" : value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private String formatId(Long id) {
        return id == null ? "-" : "#" + id;
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("resource.field.code"), safeText(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("resource.field.name"), safeText(dto.getName()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.FOLDER,
                I18n.t("resource.field.category"), dto.getCategory(), "resource.category");
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("resource.field.subCategory"), safeText(dto.getSubCategory()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE,
                I18n.t("resource.field.status"), dto.getStatus(), "resource.status");
        addTab(I18n.t("resource.dialog.details.section.identification"),
                createSection(I18n.t("resource.dialog.details.section.identification"), idGrid));

        Div assignmentGrid = createDetailGrid();
        addFieldToGrid(assignmentGrid, VaadinIcon.OFFICE, I18n.t("resource.field.service"),
                formatId(dto.getServiceId()));
        addFieldToGrid(assignmentGrid, VaadinIcon.USERS, I18n.t("resource.field.class"),
                formatId(dto.getClassId()));
        addFieldToGrid(assignmentGrid, VaadinIcon.MAP_MARKER, I18n.t("resource.field.room"),
                formatId(dto.getRoomId()));
        addFieldToGrid(assignmentGrid, VaadinIcon.USER_STAR, I18n.t("resource.field.responsible"),
                formatId(dto.getResponsibleId()));
        addFieldToGrid(assignmentGrid, VaadinIcon.USER_HEART, I18n.t("resource.field.assignedTo"),
                formatId(dto.getAssignedToId()));
        addTab(I18n.t("resource.dialog.details.section.assignment"),
                createSection(I18n.t("resource.dialog.details.section.assignment"), assignmentGrid));

        Div stockGrid = createDetailGrid();
        addFieldToGrid(stockGrid, VaadinIcon.PACKAGE, I18n.t("resource.field.quantity"),
                dto.getQuantity() == null ? "-" : String.valueOf(dto.getQuantity()));
        addFieldToGrid(stockGrid, VaadinIcon.LIST_OL, I18n.t("resource.field.unit"),
                safeText(dto.getUnit()));
        addTab(I18n.t("resource.dialog.details.section.stock"),
                createSection(I18n.t("resource.dialog.details.section.stock"), stockGrid));

        Div lifeGrid = createDetailGrid();
        addFieldToGrid(lifeGrid, VaadinIcon.CALENDAR, I18n.t("resource.field.acquisitionDate"),
                formatDate(dto.getAcquisitionDate()));
        addFieldToGrid(lifeGrid, VaadinIcon.TIMER, I18n.t("resource.field.lifetimeYears"),
                dto.getLifetimeYears() == null ? "-" : dto.getLifetimeYears() + " an(s)");
        addFieldToGrid(lifeGrid, VaadinIcon.MONEY, I18n.t("resource.field.purchaseCost"),
                dto.getPurchaseCost() == null ? "-" : dto.getPurchaseCost().toPlainString());
        addFieldToGrid(lifeGrid, VaadinIcon.COINS, I18n.t("resource.field.currency"),
                safeText(dto.getCurrency()));
        addFieldToGrid(lifeGrid, VaadinIcon.TRUCK, I18n.t("resource.field.supplier"),
                formatId(dto.getSupplierId()));
        addFieldToGrid(lifeGrid, VaadinIcon.PIN, I18n.t("resource.field.serialNumber"),
                safeText(dto.getSerialNumber()));
        addTab(I18n.t("resource.dialog.details.section.lifecycle"),
                createSection(I18n.t("resource.dialog.details.section.lifecycle"), lifeGrid));

        Div descGrid = createDetailGrid();
        addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("resource.field.description"),
                safeText(dto.getDescription()));
        addTab(I18n.t("resource.dialog.details.section.description"),
                createSection(I18n.t("resource.dialog.details.section.description"), descGrid));

        Div notesGrid = createDetailGrid();
        addFieldToGrid(notesGrid, VaadinIcon.COMMENT, I18n.t("resource.field.notes"),
                safeText(dto.getNotes()));
        addTab(I18n.t("resource.dialog.details.section.notes"),
                createSection(I18n.t("resource.dialog.details.section.notes"), notesGrid));

        Div auditGrid = createDetailGrid();
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"),
                formatDateTime(dto.getCreateDate()));
        addFieldToGrid(auditGrid, VaadinIcon.USER, I18n.t("common.audit.createdBy"),
                safeText(dto.getCreatedBy()));
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR_CLOCK, I18n.t("common.audit.updatedAt"),
                formatDateTime(dto.getUpdateDate()));
        addFieldToGrid(auditGrid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"),
                safeText(dto.getUpdatedBy()));
        String auditTitle = I18n.t("common.details.section.audit");
        addTab(auditTitle, createSection(auditTitle, auditGrid));
    }
}