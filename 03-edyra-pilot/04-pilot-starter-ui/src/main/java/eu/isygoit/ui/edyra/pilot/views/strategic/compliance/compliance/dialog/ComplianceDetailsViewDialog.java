package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.compliance.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Read-only view of a {@link ComplianceDto}: every field except {@code id} (never displayed).
 */
public class ComplianceDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ComplianceDto dto;

    public ComplianceDetailsViewDialog(ComplianceDto dto) {
        super(I18n.t("compliance.dialog.details.title", dash(dto.getName())));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String date(LocalDate value) {
        return value == null ? "-" : value.format(DATE_FMT);
    }

    private void buildContent() {
        Div general = createDetailGrid();
        addFieldToGrid(general, VaadinIcon.CODE, I18n.t("compliance.field.code"), dash(dto.getCode()), true);
        addFieldToGrid(general, VaadinIcon.BOOK, I18n.t("compliance.field.name"), dash(dto.getName()));
        PilotEnumTag.addDetailField(general, VaadinIcon.CHECK_CIRCLE, I18n.t("compliance.field.status"),
                dto.getStatus(), "compliance.status");
        addFieldToGrid(general, VaadinIcon.USER_STAR, I18n.t("compliance.field.responsible"),
                dash(dto.getResponsible()));
        addFieldToGrid(general, VaadinIcon.CALENDAR, I18n.t("compliance.field.assessmentDate"),
                date(dto.getAssessmentDate()));
        addFieldToGrid(general, VaadinIcon.CALENDAR_CLOCK, I18n.t("compliance.field.nextAssessment"),
                date(dto.getNextAssessmentDate()));
        addTab(I18n.t("pilot.dialog.tab.general"), createSection(I18n.t("pilot.dialog.tab.general"), general));

        Div text = createDetailGrid();
        addFieldToGrid(text, VaadinIcon.FILE_TEXT, I18n.t("compliance.field.description"),
                dash(dto.getDescription()));
        addFieldToGrid(text, VaadinIcon.COMMENT, I18n.t("compliance.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("compliance.field.description"), createSection(I18n.t("compliance.field.description"), text));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
