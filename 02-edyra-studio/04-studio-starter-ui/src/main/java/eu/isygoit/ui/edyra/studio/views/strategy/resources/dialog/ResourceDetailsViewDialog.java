package eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;

/**
 * Read-only view of a {@link ResourceDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only.
 */
public class ResourceDetailsViewDialog extends StudioDetailsDialog {

    private final ResourceDto dto;

    public ResourceDetailsViewDialog(ResourceDto dto) {
        super(I18n.t("resource.dialog.details.title", dash(dto.getName())));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String formatId(Long id) {
        return id == null ? "-" : "#" + id;
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("resource.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("resource.field.name"), dash(dto.getName()));
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.FOLDER,
                I18n.t("resource.field.category"), dto.getCategory(), "resource.category");
        addFieldToGrid(idGrid, VaadinIcon.LIST, I18n.t("resource.field.subCategory"), dash(dto.getSubCategory()));
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE,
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
        addFieldToGrid(stockGrid, VaadinIcon.PACKAGE, I18n.t("resource.field.quantity"), dash(dto.getQuantity()));
        addFieldToGrid(stockGrid, VaadinIcon.LIST_OL, I18n.t("resource.field.unit"), dash(dto.getUnit()));
        addTab(I18n.t("resource.dialog.details.section.stock"),
                createSection(I18n.t("resource.dialog.details.section.stock"), stockGrid));

        Div lifeGrid = createDetailGrid();
        addFieldToGrid(lifeGrid, VaadinIcon.CALENDAR, I18n.t("resource.field.acquisitionDate"),
                date(dto.getAcquisitionDate()));
        addFieldToGrid(lifeGrid, VaadinIcon.TIMER, I18n.t("resource.field.lifetimeYears"),
                dash(dto.getLifetimeYears()));
        addFieldToGrid(lifeGrid, VaadinIcon.MONEY, I18n.t("resource.field.purchaseCost"),
                eu.isygoit.ui.edyra.studio.views.common.StudioMoney.format(dto.getPurchaseCost()));
        addFieldToGrid(lifeGrid, VaadinIcon.COINS, I18n.t("resource.field.currency"), eu.isygoit.ui.edyra.studio.views.common.StudioMoney.currency().isoCode());
        addFieldToGrid(lifeGrid, VaadinIcon.TRUCK, I18n.t("resource.field.supplier"),
                formatId(dto.getSupplierId()));
        addFieldToGrid(lifeGrid, VaadinIcon.PIN, I18n.t("resource.field.serialNumber"),
                dash(dto.getSerialNumber()));
        addTab(I18n.t("resource.dialog.details.section.lifecycle"),
                createSection(I18n.t("resource.dialog.details.section.lifecycle"), lifeGrid));

        Div descGrid = createDetailGrid();
        addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("resource.field.description"),
                dash(dto.getDescription()));
        addTab(I18n.t("resource.dialog.details.section.description"),
                createSection(I18n.t("resource.dialog.details.section.description"), descGrid));

        Div notesGrid = createDetailGrid();
        addFieldToGrid(notesGrid, VaadinIcon.COMMENT, I18n.t("resource.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("resource.dialog.details.section.notes"),
                createSection(I18n.t("resource.dialog.details.section.notes"), notesGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
