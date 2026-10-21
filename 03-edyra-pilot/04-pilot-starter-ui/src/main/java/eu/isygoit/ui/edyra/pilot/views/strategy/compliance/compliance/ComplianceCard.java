package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog.DeleteComplianceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog.UpdateComplianceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.ComplianceListPanel;

import java.util.List;

public class ComplianceCard extends BaseCard<ComplianceListPanel, Void> {

    private final ComplianceDto compliance;
    private final ComplianceServiceApi service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ComplianceCard(ComplianceListPanel parentView, ComplianceServiceApi service,
                          ComplianceDto compliance, Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.compliance = compliance;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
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

        Span codeSpan = new Span(compliance.getCode());
        codeSpan.addClassName("edyra-strategic-compliance-compliance-compliance-card-code-span-93e325f");

        Span nameSpan = buildTitleSpan(compliance.getName(), compliance.getName());
        nameSpan.addClassName("card__title");

        Span statusChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofOrUnknown(
                compliance.getStatus(), "compliance.status");

        titleRow.add(codeSpan, nameSpan, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("compliance.details.tooltip"),
                () -> new eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog.ComplianceDetailsViewDialog(compliance).open()));

        Button editBtn = createEditButton(I18n.t("compliance.edit.tooltip"),
                () -> new UpdateComplianceDialog(service, compliance, onRefresh).open());
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("compliance.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> new DeleteComplianceDialog(service, compliance, onRefresh).open());
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        if (compliance.getAssessmentDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR,
                    I18n.t("compliance.field.assessmentDate"),
                    BidiLtr.wrap(LocaleAwareDateFormat.format(compliance.getAssessmentDate()))));
        }
        if (compliance.getNextAssessmentDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK,
                    I18n.t("compliance.field.nextAssessment"),
                    BidiLtr.wrap(LocaleAwareDateFormat.format(compliance.getNextAssessmentDate()))));
        }
        if (compliance.getResponsible() != null && !compliance.getResponsible().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER,
                    I18n.t("compliance.field.responsible"),
                    compliance.getResponsible()));
        }
        if (compliance.getNotes() != null && !compliance.getNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT,
                    I18n.t("compliance.field.notes"),
                    compliance.getNotes()));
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

    private String getStatusCssModifier(IEnumComplianceStatus.Types status) {
        return switch (status) {
            case COMPLIANT -> "compliant";
            case NON_COMPLIANT -> "non-compliant";
            case IN_PROGRESS -> "in-progress";
            case NOT_APPLICABLE -> "not-applicable";
        };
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
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, compliance.getCode());
    }
}
