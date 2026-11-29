package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.enums.IEnumSectionStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

/**
 * Read-only view of a {@link SchoolSectionDto}: every DTO field except
 * {@code id} is shown. {@code code} is read-only. Sections have no
 * attachments and no date range.
 */
public class SchoolSectionDetailsViewDialog extends StudioDetailsDialog {

    private final SchoolSectionDto dto;
    private final SchoolSectionServiceApi service;

    public SchoolSectionDetailsViewDialog(SchoolSectionDto dto,
                                          SchoolSectionServiceApi service) {
        super(I18n.t("school.section.dialog.details.title",
                dto.getName() != null ? dto.getName() : "-"));
        this.dto = dto;
        this.service = service;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("school.section.field.name"), dash(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("school.section.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.FILE_TEXT, I18n.t("school.section.field.description"),
                dash(dto.getDescription()));
        addTab(I18n.t("school.section.dialog.details.section.identification"),
                createSection(I18n.t("school.section.dialog.details.section.identification"), idGrid));

        boolean active = IEnumSectionStatus.Types.ACTIVE.equals(dto.getStatus());
        Div statusGrid = createDetailGrid();
        StudioEnumTag.addTagDetailField(statusGrid, VaadinIcon.CHECK_CIRCLE,
                I18n.t("school.section.field.active"),
                StudioEnumTag.ofLabel(
                        active ? I18n.t("school.section.active") : I18n.t("school.section.inactive"),
                        active ? "ACTIVE" : "INACTIVE"));
        addTab(I18n.t("school.section.dialog.details.section.status"),
                createSection(I18n.t("school.section.dialog.details.section.status"), statusGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}