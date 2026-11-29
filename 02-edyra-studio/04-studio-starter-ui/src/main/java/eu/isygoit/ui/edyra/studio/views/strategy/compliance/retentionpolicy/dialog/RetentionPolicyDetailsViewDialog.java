package eu.isygoit.ui.edyra.studio.views.strategy.compliance.retentionpolicy.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;

/**
 * Read-only view of a {@link RetentionPolicyDto}: every field except {@code id} (never displayed).
 */
public class RetentionPolicyDetailsViewDialog extends StudioDetailsDialog {

    private final RetentionPolicyDto dto;

    public RetentionPolicyDetailsViewDialog(RetentionPolicyDto dto) {
        super(I18n.t("retention.dialog.details.title", dash(dto.getName())));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private void buildContent() {
        Div general = createDetailGrid();
        addFieldToGrid(general, VaadinIcon.CODE, I18n.t("retention.field.code"), dash(dto.getCode()), true);
        addFieldToGrid(general, VaadinIcon.BOOK, I18n.t("retention.field.name"), dash(dto.getName()));
        addFieldToGrid(general, VaadinIcon.FOLDER, I18n.t("retention.field.dataCategory"),
                dash(dto.getDataCategory()));
        addFieldToGrid(general, VaadinIcon.TIMER, I18n.t("retention.field.retentionYears"),
                dash(dto.getRetentionYears()));
        addFieldToGrid(general, VaadinIcon.CALENDAR, I18n.t("retention.field.effectiveDate"),
                date(dto.getEffectiveDate()));
        boolean active = dto.getStatus() != null && "ENABLED".equals(dto.getStatus().name());
        StudioEnumTag.addTagDetailField(general, VaadinIcon.CHECK_CIRCLE, I18n.t("retention.field.active"),
                StudioEnumTag.ofLabel(I18n.enumLabel(dto.getStatus()), active ? "ACTIVE" : "INACTIVE"));
        addFieldToGrid(general, VaadinIcon.TRASH, I18n.t("retention.field.autoPurge"),
                Boolean.TRUE.equals(dto.getAutoPurge()) ? I18n.t("record.yes") : I18n.t("record.no"));
        addTab(I18n.t("studio.dialog.tab.general"), createSection(I18n.t("studio.dialog.tab.general"), general));

        Div text = createDetailGrid();
        addFieldToGrid(text, VaadinIcon.COMMENT, I18n.t("retention.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("retention.field.notes"), createSection(I18n.t("retention.field.notes"), text));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
