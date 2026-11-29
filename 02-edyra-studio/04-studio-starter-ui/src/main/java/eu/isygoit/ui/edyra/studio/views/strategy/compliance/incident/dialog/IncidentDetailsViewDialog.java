package eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.time.LocalDateTime;

/**
 * Read-only view of an {@link IncidentDto}: every field except {@code id} (never displayed).
 */
public class IncidentDetailsViewDialog extends StudioDetailsDialog {

    private final IncidentDto dto;

    public IncidentDetailsViewDialog(IncidentDto dto) {
        super(I18n.t("incident.dialog.details.title", dash(dto.getTitle())));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String dateTime(LocalDateTime value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private void buildContent() {
        Div general = createDetailGrid();
        addFieldToGrid(general, VaadinIcon.CODE, I18n.t("incident.field.code"), dash(dto.getCode()), true);
        addFieldToGrid(general, VaadinIcon.BOOK, I18n.t("incident.field.title"), dash(dto.getTitle()));
        addFieldToGrid(general, VaadinIcon.USER, I18n.t("incident.field.issuer"), dash(dto.getIssuer()));
        StudioEnumTag.addDetailField(general, VaadinIcon.WARNING, I18n.t("incident.field.severity"),
                dto.getSeverity(), "incident.severity");
        StudioEnumTag.addDetailField(general, VaadinIcon.CHECK_CIRCLE, I18n.t("incident.field.status"),
                dto.getStatus(), "incident.status");
        addFieldToGrid(general, VaadinIcon.USER, I18n.t("incident.field.reportedBy"), dash(dto.getReportedBy()));
        addFieldToGrid(general, VaadinIcon.USER_STAR, I18n.t("incident.field.assignedTo"),
                dash(dto.getAssignedTo()));
        addFieldToGrid(general, VaadinIcon.CALENDAR, I18n.t("incident.field.reportedDate"),
                dateTime(dto.getReportedDate()));
        addFieldToGrid(general, VaadinIcon.CALENDAR_CLOCK, I18n.t("incident.field.resolvedDate"),
                dateTime(dto.getResolvedDate()));
        addTab(I18n.t("studio.dialog.tab.general"), createSection(I18n.t("studio.dialog.tab.general"), general));

        Div text = createDetailGrid();
        addFieldToGrid(text, VaadinIcon.FILE_TEXT, I18n.t("incident.field.description"),
                dash(dto.getDescription()));
        addFieldToGrid(text, VaadinIcon.COMMENT, I18n.t("incident.field.resolutionNotes"),
                dash(dto.getResolutionNotes()));
        addTab(I18n.t("incident.field.description"), createSection(I18n.t("incident.field.description"), text));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
