package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class ResourceDetailsViewDialog extends DetailsViewDialog {

    private final ResourceDto dto;

    public ResourceDetailsViewDialog(ResourceDto dto) {
        super(I18n.t("resource.dialog.details.title", safeText(dto.getName())));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("resource.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("resource.field.code"), safeText(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("resource.field.name"), safeText(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.FOLDER, I18n.t("resource.field.category"), safeText(I18n.t("resource.category." + dto.getCategory().name())));
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("resource.field.subCategory"), safeText(dto.getSubCategory()));
        addFieldToGrid(idGrid, VaadinIcon.MAP_MARKER, I18n.t("resource.field.location"), safeText(dto.getLocation()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("resource.field.responsible"), safeText(dto.getResponsible()));
        addFieldToGrid(idGrid, VaadinIcon.USER_HEART, I18n.t("resource.field.assignedTo"), safeText(dto.getAssignedTo()));
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("resource.field.status"), safeText(I18n.t("resource.status." + dto.getStatus().name())));
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("resource.field.acquisitionDate"), formatDate(dto.getAcquisitionDate()));
        if (dto.getPurchaseCost() != null) {
            addFieldToGrid(idGrid, VaadinIcon.MONEY, I18n.t("resource.field.purchaseCost"), String.format("%.2f €", dto.getPurchaseCost()));
        }
        if (dto.getSupplier() != null) {
            addFieldToGrid(idGrid, VaadinIcon.TRUCK, I18n.t("resource.field.supplier"), dto.getSupplier());
        }
        if (dto.getSerialNumber() != null) {
            addFieldToGrid(idGrid, VaadinIcon.PIN, I18n.t("resource.field.serialNumber"), dto.getSerialNumber());
        }
        content.add(createSection(I18n.t("resource.dialog.details.section.identification"), idGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("resource.field.description"), dto.getDescription());
            content.add(createSection(I18n.t("resource.dialog.details.section.description"), descGrid));
        }

        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            Div notesGrid = createDetailGrid();
            addFieldToGrid(notesGrid, VaadinIcon.COMMENT, I18n.t("resource.field.notes"), dto.getNotes());
            content.add(createSection(I18n.t("resource.dialog.details.section.notes"), notesGrid));
        }

        add(content);
    }

    private String formatDate(java.time.LocalDate value) {
        if (value == null) {
            return "-";
        }
        return value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
