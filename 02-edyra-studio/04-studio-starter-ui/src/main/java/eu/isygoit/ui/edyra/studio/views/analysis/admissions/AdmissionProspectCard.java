package eu.isygoit.ui.edyra.studio.views.analysis.admissions;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectStatus;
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
 * Card of one admission prospect, built like the enrollment card: the status tag in the footer, the stage tag above
 * it, the rows of its origin and follow-up, and the tone of its status as {@code status-card--<tone>}. A prospect
 * has no business code, so no code badge is shown. The workflow buttons (move forward, convert, mark as lost) only
 * appear when the prospect allows them.
 */
public class AdmissionProspectCard extends BaseCodeAssignableCard<AdmissionProspectView, Void, AdmissionProspectMinDto> {

    private final AdmissionProspectMinDto prospect;

    public AdmissionProspectCard(AdmissionProspectView parentView, AdmissionProspectMinDto prospect) {
        super(parentView, null, prospect);
        this.prospect = prospect;
        initCard();
        addClassName("status-card--" + tone());
    }

    /**
     * Closed prospects take the tone of their outcome, open ones the tone of their stage.
     */
    private String tone() {
        if (prospect.getStatus() == IEnumProspectStatus.Types.CONVERTED) {
            return "success";
        }
        if (prospect.getStatus() == IEnumProspectStatus.Types.LOST) {
            return "danger";
        }
        if (prospect.getCurrentStage() == null) {
            return "neutral";
        }
        return switch (prospect.getCurrentStage()) {
            case REQUEST -> "neutral";
            case VISIT -> "info";
            case APPLICATION -> "warning";
        };
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        Div left = new Div(buildTitleSpan(nz(prospect.getFullName()), prospect.getFullName()));
        left.addClassName("card__title-row");
        return left;
    }

    /**
     * A prospect has no business code.
     */
    @Override
    protected String codeOf(AdmissionProspectMinDto object) {
        return null;
    }

    /**
     * Status shown at the left of the footer.
     */
    @Override
    protected Span buildStatusTag() {
        return StudioEnumTag.ofOrUnknown(prospect.getStatus(), "admission.prospect.status");
    }

    @Override
    protected Component buildEnumTags() {
        return StudioEnumTag.ofOrUnknown(prospect.getCurrentStage(), "admission.stage");
    }

    @Override
    protected List<Button> buildActionButtons() {
        boolean open = prospect.getStatus() == IEnumProspectStatus.Types.OPEN;
        List<Button> buttons = new ArrayList<>();
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("admission.prospect.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(prospect));
        buttons.add(detailsBtn);
        if (open) {
            buttons.add(createEditButton(I18n.t("admission.prospect.card.edit.tooltip"),
                    () -> parentView.openUpdateDialog(prospect)));
            if (!IEnumAdmissionStage.nextStages(prospect.getCurrentStage()).isEmpty()) {
                Button stageBtn = createIconButton(VaadinIcon.EXCHANGE, I18n.t("admission.prospect.card.stage.tooltip"));
                stageBtn.addClickListener(e -> parentView.changeStage(prospect));
                buttons.add(stageBtn);
            }
            if (IEnumAdmissionStage.canConvert(prospect.getCurrentStage())) {
                Button convertBtn = createIconButton(VaadinIcon.ACADEMY_CAP,
                        I18n.t("admission.prospect.card.convert.tooltip"));
                convertBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
                convertBtn.addClickListener(e -> parentView.convert(prospect));
                buttons.add(convertBtn);
            }
            Button loseBtn = createIconButton(VaadinIcon.BAN, I18n.t("admission.prospect.card.lose.tooltip"));
            loseBtn.addThemeVariants(ButtonVariant.LUMO_WARNING);
            loseBtn.addClickListener(e -> parentView.markAsLost(prospect));
            buttons.add(loseBtn);
        }
        if (prospect.getStatus() != IEnumProspectStatus.Types.CONVERTED) {
            buttons.add(createDeleteButton(I18n.t("admission.prospect.card.delete.tooltip"),
                    () -> parentView.deleteProspect(prospect)));
        }
        return buttons;
    }

    @Override
    protected void buildBodyRows() {
        add(row(VaadinIcon.USERS, I18n.t("admission.prospect.field.cohort"), nz(prospect.getCohort())));
        add(row(VaadinIcon.LINK, I18n.t("admission.prospect.field.source"), nz(prospect.getSource())));
        add(row(VaadinIcon.BULLSEYE, I18n.t("admission.prospect.field.campaign"), nz(prospect.getCampaign())));
        add(row(VaadinIcon.ENVELOPE, I18n.t("admission.prospect.field.email"), nz(prospect.getContactEmail())));
        add(row(VaadinIcon.PHONE, I18n.t("admission.prospect.field.phone"), nz(prospect.getContactPhone())));
        add(row(VaadinIcon.USER_STAR, I18n.t("admission.prospect.field.owner"),
                parentView.lookups().staffLabel(prospect.getOwner())));
        if (prospect.getGroupId() != null) {
            add(row(VaadinIcon.GROUP, I18n.t("admission.prospect.field.group"),
                    parentView.lookups().groupLabel(prospect.getGroupId())));
        }
        if (prospect.getNextFollowUpDate() != null) {
            add(row(VaadinIcon.CLOCK, I18n.t("admission.prospect.field.next.follow.up"),
                    BidiLtr.wrap(LocaleAwareDateFormat.format(prospect.getNextFollowUpDate()))));
        }
    }
}
