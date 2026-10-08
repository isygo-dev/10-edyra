package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;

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

    private String formatId(Long id) {
        return id == null ? "-" : "#" + id;
    }

    private void buildContent() {
        // ── Section : identification ────────────────────────────────
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("resource.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("resource.field.code"), safeText(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("resource.field.name"), safeText(dto.getName()));

        if (dto.getCategory() != null) {
            eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.FOLDER, I18n.t("resource.field.category"),
                    dto.getCategory(), "resource.category");
        }
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("resource.field.subCategory"), safeText(dto.getSubCategory()));

        if (dto.getStatus() != null) {
            eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("resource.field.status"),
                    dto.getStatus(), "resource.status");
        }
        addTab(I18n.t("resource.dialog.details.section.identification"),
                createSection(I18n.t("resource.dialog.details.section.identification"), idGrid));

        // ── Section : rattachement ──────────────────────────────────
        if (dto.getServiceId() != null || dto.getClassId() != null
                || dto.getRoomId() != null || dto.getResponsibleId() != null
                || dto.getAssignedToId() != null) {
            Div assignmentGrid = createDetailGrid();
            if (dto.getServiceId() != null) {
                addFieldToGrid(assignmentGrid, VaadinIcon.OFFICE, I18n.t("resource.field.service"),
                        formatId(dto.getServiceId()));
            }
            if (dto.getClassId() != null) {
                addFieldToGrid(assignmentGrid, VaadinIcon.USERS, I18n.t("resource.field.class"),
                        formatId(dto.getClassId()));
            }
            if (dto.getRoomId() != null) {
                addFieldToGrid(assignmentGrid, VaadinIcon.MAP_MARKER, I18n.t("resource.field.room"),
                        formatId(dto.getRoomId()));
            }
            if (dto.getResponsibleId() != null) {
                addFieldToGrid(assignmentGrid, VaadinIcon.USER_STAR, I18n.t("resource.field.responsible"),
                        formatId(dto.getResponsibleId()));
            }
            if (dto.getAssignedToId() != null) {
                addFieldToGrid(assignmentGrid, VaadinIcon.USER_HEART, I18n.t("resource.field.assignedTo"),
                        formatId(dto.getAssignedToId()));
            }
            addTab(I18n.t("resource.dialog.details.section.assignment"),
                    createSection(I18n.t("resource.dialog.details.section.assignment"), assignmentGrid));
        }

        // ── Section : stock ─────────────────────────────────────────
        if (dto.getQuantity() != null || dto.getUnit() != null) {
            Div stockGrid = createDetailGrid();
            if (dto.getQuantity() != null) {
                addFieldToGrid(stockGrid, VaadinIcon.PACKAGE, I18n.t("resource.field.quantity"),
                        String.valueOf(dto.getQuantity()));
            }
            if (dto.getUnit() != null) {
                addFieldToGrid(stockGrid, VaadinIcon.LIST_OL, I18n.t("resource.field.unit"),
                        safeText(dto.getUnit()));
            }
            addTab(I18n.t("resource.dialog.details.section.stock"),
                    createSection(I18n.t("resource.dialog.details.section.stock"), stockGrid));
        }

        // ── Section : cycle de vie / financier ──────────────────────
        Div lifeGrid = createDetailGrid();
        addFieldToGrid(lifeGrid, VaadinIcon.CALENDAR, I18n.t("resource.field.acquisitionDate"),
                formatDate(dto.getAcquisitionDate()));
        if (dto.getLifetimeYears() != null) {
            addFieldToGrid(lifeGrid, VaadinIcon.TIMER, I18n.t("resource.field.lifetimeYears"),
                    dto.getLifetimeYears() + " an(s)");
        }
        if (dto.getPurchaseCost() != null) {
            String currency = dto.getCurrency() != null && !dto.getCurrency().isBlank() ? dto.getCurrency() : "EUR";
            addFieldToGrid(lifeGrid, VaadinIcon.MONEY, I18n.t("resource.field.purchaseCost"),
                    dto.getPurchaseCost().toPlainString() + " " + currency);
        }
        if (dto.getCurrency() != null) {
            addFieldToGrid(lifeGrid, VaadinIcon.COINS, I18n.t("resource.field.currency"),
                    safeText(dto.getCurrency()));
        }
        if (dto.getSupplierId() != null) {
            addFieldToGrid(lifeGrid, VaadinIcon.TRUCK, I18n.t("resource.field.supplier"),
                    formatId(dto.getSupplierId()));
        }
        if (dto.getSerialNumber() != null) {
            addFieldToGrid(lifeGrid, VaadinIcon.PIN, I18n.t("resource.field.serialNumber"),
                    dto.getSerialNumber());
        }
        addTab(I18n.t("resource.dialog.details.section.lifecycle"),
                createSection(I18n.t("resource.dialog.details.section.lifecycle"), lifeGrid));

        // ── Section : description ───────────────────────────────────
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("resource.field.description"), dto.getDescription());
            addTab(I18n.t("resource.dialog.details.section.description"),
                    createSection(I18n.t("resource.dialog.details.section.description"), descGrid));
        }

        // ── Section : notes ─────────────────────────────────────────
        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            Div notesGrid = createDetailGrid();
            addFieldToGrid(notesGrid, VaadinIcon.COMMENT, I18n.t("resource.field.notes"), dto.getNotes());
            addTab(I18n.t("resource.dialog.details.section.notes"),
                    createSection(I18n.t("resource.dialog.details.section.notes"), notesGrid));
        }
    }
}