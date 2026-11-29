package eu.isygoit.ui.edyra.studio.views.strategy.administration.annex.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

/**
 * Read-only view of an {@link AnnexDto}: every DTO field except {@code id} and
 * {@code tenant} is shown. {@code description} is kept here because the details
 * dialog is the exhaustive surface; the card/grid are the abbreviated ones.
 */
public class AnnexDetailsViewDialog extends StudioDetailsDialog {

    private final AnnexDto dto;

    public AnnexDetailsViewDialog(AnnexDto dto) {
        super(I18n.t("annex.dialog.details.title",
                dto.getTableCode() != null ? dto.getTableCode() : "-"));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.BOOKMARK,
                I18n.t("annex.field.table.code"), dash(dto.getTableCode()));
        addFieldToGrid(idGrid, VaadinIcon.GLOBE,
                I18n.t("annex.field.language"),
                dto.getLanguage() != null ? I18n.t("language." + dto.getLanguage().name()) : "-");
        addFieldToGrid(idGrid, VaadinIcon.BOOKMARK,
                I18n.t("annex.field.reference"), dash(dto.getReference()));
        addFieldToGrid(idGrid, VaadinIcon.SORT,
                I18n.t("annex.field.annex.order"),
                dto.getAnnexOrder() != null ? String.valueOf(dto.getAnnexOrder()) : "-");
        addTab(I18n.t("annex.dialog.details.section.identification"),
                createSection(I18n.t("annex.dialog.details.section.identification"), idGrid));

        Div contentGrid = createDetailGrid();
        addFieldToGrid(contentGrid, VaadinIcon.TEXT_INPUT,
                I18n.t("annex.field.value"), dash(dto.getValue()));
        addFieldToGrid(contentGrid, VaadinIcon.SWORD,
                I18n.t("annex.field.translated"), dash(dto.getTranslated()));
        addFieldToGrid(contentGrid, VaadinIcon.FILE_TEXT,
                I18n.t("annex.field.description"), dash(dto.getDescription()));
        addTab(I18n.t("annex.dialog.details.section.content"),
                createSection(I18n.t("annex.dialog.details.section.content"), contentGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}