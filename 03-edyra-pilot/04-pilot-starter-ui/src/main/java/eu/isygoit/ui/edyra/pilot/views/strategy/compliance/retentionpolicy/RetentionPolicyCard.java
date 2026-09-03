package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.retentionpolicy;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import eu.isygoit.dto.compliance.RetentionPolicyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ComplianceService;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.RetentionPolicyPanel;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.retentionpolicy.dialog.DeleteRetentionPolicyDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.retentionpolicy.dialog.UpdateRetentionPolicyDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class RetentionPolicyCard extends BaseCard<RetentionPolicyPanel, Void> {

    private final RetentionPolicyDto policy;
    private final ComplianceService service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RetentionPolicyCard(RetentionPolicyPanel parentView, ComplianceService service,
                               RetentionPolicyDto policy, Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.policy = policy;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(false);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("retention-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "retention-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();
        titleRow.getStyle().setFlexWrap(Style.FlexWrap.WRAP);

        Span codeSpan = new Span(policy.getCode());
        codeSpan.getStyle().set("font-weight", "700");
        codeSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        Span nameSpan = buildTitleSpan(policy.getName(), policy.getName());
        nameSpan.addClassName("retention-card__name");

        Span activeChip = buildStatusChip(
                policy.getActive() ? I18n.t("common.active") : I18n.t("common.inactive"),
                policy.getActive() ? I18n.t("common.active") : I18n.t("common.inactive")
        );
        applyChipColor(activeChip, policy.getActive() ? ChipColor.SUCCESS : ChipColor.NEUTRAL);

        titleRow.add(codeSpan, nameSpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("retention.edit.tooltip"), () -> {
            new UpdateRetentionPolicyDialog(service, policy, onRefresh).open();
        });
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("retention.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            new DeleteRetentionPolicyDialog(service, policy, onRefresh).open();
        });
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        bodyContainer.add(createInfoRow(VaadinIcon.FOLDER, I18n.t("retention.field.dataCategory"), policy.getDataCategory()));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("retention.field.retentionYears"), policy.getRetentionYears() + " years"));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("retention.field.effectiveDate"),
                policy.getEffectiveDate() != null ? policy.getEffectiveDate().format(formatter) : "-"));
        bodyContainer.add(createInfoRow(VaadinIcon.CHECK, I18n.t("retention.field.autoPurge"), policy.getAutoPurge() ? I18n.t("common.yes") : I18n.t("common.no")));
        if (policy.getNotes() != null && !policy.getNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT, I18n.t("retention.field.notes"), policy.getNotes()));
        }
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");
        row.add(icon.create());
        row.add(new Span(label + ":"));
        Span valSpan = new Span(value);
        valSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        valSpan.getStyle().set("color", "var(--lumo-primary-text-color)");
        row.add(valSpan);
        row.expand(valSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}