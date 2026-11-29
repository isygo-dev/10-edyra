package eu.isygoit.ui.edyra.studio.views.strategy.compliance.riskassessment.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDate;

/**
 * Read-only view of a {@link RiskAssessmentDto}: every field except {@code id} (never displayed).
 */
public class RiskAssessmentDetailsViewDialog extends StudioDetailsDialog {

    private final RiskAssessmentDto dto;

    public RiskAssessmentDetailsViewDialog(RiskAssessmentDto dto) {
        super(I18n.t("risk.dialog.details.title", dash(dto.getName())));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private void buildContent() {
        Div general = createDetailGrid();
        addFieldToGrid(general, VaadinIcon.BOOK, I18n.t("risk.field.name"), dash(dto.getName()));
        addFieldToGrid(general, VaadinIcon.FOLDER, I18n.t("risk.field.category"), dash(dto.getCategory()));
        StudioEnumTag.addDetailField(general, VaadinIcon.WARNING, I18n.t("risk.field.riskLevel"),
                dto.getRiskLevel(), "risk.level");
        StudioEnumTag.addDetailField(general, VaadinIcon.CHECK_CIRCLE, I18n.t("risk.field.status"),
                dto.getStatus(), "risk.status");
        addFieldToGrid(general, VaadinIcon.USER_STAR, I18n.t("risk.field.responsible"),
                dash(dto.getResponsible()));
        addFieldToGrid(general, VaadinIcon.CALENDAR, I18n.t("risk.field.assessmentDate"),
                date(dto.getAssessmentDate()));
        addFieldToGrid(general, VaadinIcon.CALENDAR_CLOCK, I18n.t("risk.field.reviewDate"),
                date(dto.getReviewDate()));
        addTab(I18n.t("studio.dialog.tab.general"), createSection(I18n.t("studio.dialog.tab.general"), general));

        Div text = createDetailGrid();
        addFieldToGrid(text, VaadinIcon.FILE_TEXT, I18n.t("risk.field.description"), dash(dto.getDescription()));
        addFieldToGrid(text, VaadinIcon.SHIELD, I18n.t("risk.field.mitigationPlan"),
                dash(dto.getMitigationPlan()));
        addFieldToGrid(text, VaadinIcon.COMMENT, I18n.t("risk.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("risk.field.description"), createSection(I18n.t("risk.field.description"), text));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
