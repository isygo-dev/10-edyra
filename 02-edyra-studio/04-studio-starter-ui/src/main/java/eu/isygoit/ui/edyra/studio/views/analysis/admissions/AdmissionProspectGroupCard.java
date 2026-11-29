package eu.isygoit.ui.edyra.studio.views.analysis.admissions;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionCardRows.nz;
import static eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionCardRows.row;

/**
 * Card of one group of prospects, built like the enrollment card: the status tag in the footer, the rows of its
 * origin, visit and members, and the tone of its status as {@code status-card--<tone>}. A group has no business
 * code, so no code badge is shown. A closed group (cancelled or lost) is read-only: it can only be consulted or
 * deleted.
 */
public class AdmissionProspectGroupCard
        extends BaseCodeAssignableCard<AdmissionProspectGroupView, Void, AdmissionProspectGroupMinDto> {

    private final AdmissionProspectGroupMinDto group;

    public AdmissionProspectGroupCard(AdmissionProspectGroupView parentView, AdmissionProspectGroupMinDto group) {
        super(parentView, null, group);
        this.group = group;
        initCard();
        addClassName("status-card--" + tone());
    }

    private String tone() {
        if (group.getStatus() == null) {
            return "neutral";
        }
        return switch (group.getStatus()) {
            case NEW -> "neutral";
            case ACTIVE -> "info";
            case CONFIRMED -> "success";
            case CANCELLED -> "warning";
            case LOST -> "danger";
        };
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        Div left = new Div(buildTitleSpan(nz(group.getGroupName()), group.getGroupName()));
        left.addClassName("card__title-row");
        return left;
    }

    /**
     * A group has no business code.
     */
    @Override
    protected String codeOf(AdmissionProspectGroupMinDto object) {
        return null;
    }

    /**
     * Status shown at the left of the footer.
     */
    @Override
    protected Span buildStatusTag() {
        return StudioEnumTag.ofOrUnknown(group.getStatus(), "admission.group.status");
    }

    @Override
    protected List<Button> buildActionButtons() {
        List<Button> buttons = new ArrayList<>();
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("admission.group.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(group));
        buttons.add(detailsBtn);
        if (!IEnumGroupStatus.isClosed(group.getStatus())) {
            buttons.add(createEditButton(I18n.t("admission.group.card.edit.tooltip"),
                    () -> parentView.openUpdateDialog(group)));
            Button membersBtn = createIconButton(VaadinIcon.USER_CHECK, I18n.t("admission.group.card.members.tooltip"));
            membersBtn.addClickListener(e -> parentView.addMembers(group));
            buttons.add(membersBtn);
            Button advanceBtn = createIconButton(VaadinIcon.EXCHANGE, I18n.t("admission.group.card.advance.tooltip"));
            advanceBtn.addClickListener(e -> parentView.advanceMembers(group));
            buttons.add(advanceBtn);
            Button closeBtn = createIconButton(VaadinIcon.BAN, I18n.t("admission.group.card.close.tooltip"));
            closeBtn.addThemeVariants(ButtonVariant.LUMO_WARNING);
            closeBtn.addClickListener(e -> parentView.closeGroup(group));
            buttons.add(closeBtn);
        }
        buttons.add(createDeleteButton(I18n.t("admission.group.card.delete.tooltip"),
                () -> parentView.deleteGroup(group)));
        return buttons;
    }

    @Override
    protected void buildBodyRows() {
        add(row(VaadinIcon.INSTITUTION, I18n.t("admission.group.field.organization"), nz(group.getOrganizationName())));
        add(row(VaadinIcon.USERS, I18n.t("admission.group.field.cohort"), nz(group.getCohort())));
        add(row(VaadinIcon.LINK, I18n.t("admission.group.field.source"), nz(group.getSource())));
        add(row(VaadinIcon.BULLSEYE, I18n.t("admission.group.field.campaign"), nz(group.getCampaign())));
        if (group.getVisitDate() != null) {
            add(row(VaadinIcon.CALENDAR, I18n.t("admission.group.field.visit.date"),
                    BidiLtr.wrap(LocaleAwareDateFormat.format(group.getVisitDate()))));
        }
        add(row(VaadinIcon.USER_CHECK, I18n.t("admission.group.details.members"),
                (group.getMemberCount() == null ? 0 : group.getMemberCount()) + " / "
                        + (group.getExpectedSize() == null ? "?" : group.getExpectedSize())
                        + " (" + (group.getOpenMemberCount() == null ? 0 : group.getOpenMemberCount()) + ")"));
    }
}
