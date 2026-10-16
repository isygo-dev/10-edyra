package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.compliance.panels.RetentionPolicyPanel;
import eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy.dialog.DeleteRetentionPolicyDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy.dialog.UpdateRetentionPolicyDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class RetentionPolicyCard extends BaseCard<RetentionPolicyPanel, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RetentionPolicyDto policy;
    private final RetentionPolicyServiceApi service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RetentionPolicyCard(RetentionPolicyPanel parentView,
                               RetentionPolicyServiceApi service,
                               RetentionPolicyDto policy,
                               Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.policy = policy;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    private static String nvl(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span codeSpan = new Span(policy.getCode());
        codeSpan.addClassName("edyra-strategic-compliance-retentionpolicy-retention-policy-card-code-span-93e325f");

        Span nameSpan = buildTitleSpan(policy.getName(), policy.getName());
        nameSpan.addClassName("card__title");

        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(policy.getStatus());
        String activeLabel = active ? I18n.t("common.active") : I18n.t("common.inactive");
        Span activeChip = buildActiveChip(activeLabel, active);

        titleRow.add(codeSpan, nameSpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("retention.details.tooltip"),
                () -> new eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy.dialog.RetentionPolicyDetailsViewDialog(policy).open()));

        Button editBtn = createEditButton(I18n.t("retention.edit.tooltip"),
                () -> new UpdateRetentionPolicyDialog(service, policy, onRefresh).open());

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("retention.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e ->
                new DeleteRetentionPolicyDialog(service, policy, onRefresh).open());

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.FOLDER,
                I18n.t("retention.field.dataCategory"),
                nvl(policy.getDataCategory())));

        String years = policy.getRetentionYears() != null
                ? policy.getRetentionYears() + " " + I18n.t("retention.unit.years")
                : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR,
                I18n.t("retention.field.retentionYears"), years));

        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK,
                I18n.t("retention.field.effectiveDate"),
                policy.getEffectiveDate() != null
                        ? policy.getEffectiveDate().format(DATE_FMT)
                        : "-"));

        boolean autoPurge = Boolean.TRUE.equals(policy.getAutoPurge());
        bodyContainer.add(createInfoRow(VaadinIcon.CHECK,
                I18n.t("retention.field.autoPurge"),
                autoPurge ? I18n.t("common.yes") : I18n.t("common.no")));

        if (policy.getNotes() != null && !policy.getNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT,
                    I18n.t("retention.field.notes"), policy.getNotes()));
        }
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private Span buildActiveChip(String label, boolean active) {
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, policy.getCode());
    }
}
