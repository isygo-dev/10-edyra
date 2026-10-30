package eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.List;

/**
 * Read-only view of a {@link RecipientGroupDto}: identity + the single
 * audience list that matches {@code (kind, scope)}.
 */
public class RecipientGroupDetailsViewDialog extends PilotDetailsDialog {

    private final RecipientGroupDto dto;

    public RecipientGroupDetailsViewDialog(RecipientGroupDto dto) {
        super(I18n.t("recipient.group.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String joinOrDash(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("recipient.group.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.USERS, I18n.t("recipient.group.field.name"), dash(dto.getName()));
        PilotEnumTag.addDetailField(idGrid, VaadinIcon.TAG, I18n.t("recipient.group.field.kind"),
                dto.getKind(), "recipient.group.kind");
        PilotEnumTag.addDetailField(idGrid, VaadinIcon.FILTER, I18n.t("recipient.group.field.scope"),
                dto.getScope(), "recipient.group.scope");

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            addFieldToGrid(idGrid, VaadinIcon.FILE_TEXT,
                    I18n.t("recipient.group.field.description"), dto.getDescription());
        }

        addTab(I18n.t("recipient.group.dialog.details.section.identification"),
                createSection(I18n.t("recipient.group.dialog.details.section.identification"), idGrid));

        VerticalLayout audience = PilotDialogLayout.stack();
        boolean isCustom = dto.getKind() == IEnumRecipientKind.Types.CUSTOM_EMAIL;
        if (isCustom) {
            Div grid = createDetailGrid();
            addFieldToGrid(grid, VaadinIcon.ENVELOPE,
                    I18n.t("recipient.group.field.emails"), joinOrDash(dto.getEmails()));
            audience.add(grid);
        } else if (dto.getScope() == IEnumAudienceScope.Types.LEVEL) {
            Div grid = createDetailGrid();
            addFieldToGrid(grid, VaadinIcon.LEVEL_UP,
                    I18n.t("recipient.group.field.school.levels"), joinOrDash(dto.getSchoolLevels()));
            audience.add(grid);
        } else if (dto.getScope() == IEnumAudienceScope.Types.CLASS) {
            Div grid = createDetailGrid();
            addFieldToGrid(grid, VaadinIcon.GRID,
                    I18n.t("recipient.group.field.school.classes"), joinOrDash(dto.getSchoolClasses()));
            audience.add(grid);
        } else {
            audience.add(new Span(I18n.t("recipient.group.details.all.audience")));
        }
        addTab(I18n.t("recipient.group.dialog.details.section.audience"),
                createSection(I18n.t("recipient.group.dialog.details.section.audience"), audience));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}