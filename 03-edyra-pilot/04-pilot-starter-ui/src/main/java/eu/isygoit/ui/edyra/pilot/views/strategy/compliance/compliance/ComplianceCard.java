package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.compliance.ComplianceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ComplianceService;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog.DeleteComplianceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog.UpdateComplianceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.ComplianceListPanel;

import java.time.format.DateTimeFormatter;
import java.util.List;

@CssImport("./styles/split/17-compliance.css")
public class ComplianceCard extends BaseCard<ComplianceListPanel, Void> {

    private final ComplianceDto compliance;
    private final ComplianceService service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ComplianceCard(ComplianceListPanel parentView, ComplianceService service,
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
        codeSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        Span nameSpan = buildTitleSpan(compliance.getName(), compliance.getName());
        nameSpan.addClassName("card__title");

        String statusLabel = I18n.t("compliance.status." + compliance.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, compliance.getStatus());

        titleRow.add(codeSpan, nameSpan, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("compliance.edit.tooltip"),
                () -> new UpdateComplianceDialog(service, compliance, onRefresh).open());
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("compliance.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> new DeleteComplianceDialog(service, compliance, onRefresh).open());
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        if (compliance.getAssessmentDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR,
                    I18n.t("compliance.field.assessmentDate"),
                    compliance.getAssessmentDate().format(formatter)));
        }
        if (compliance.getNextAssessmentDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK,
                    I18n.t("compliance.field.nextAssessment"),
                    compliance.getNextAssessmentDate().format(formatter)));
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

    private Span buildStatusChip(String label, ComplianceDto.ComplianceStatus status) {
        Span chip = new Span(label);
        chip.addClassName("status-chip");
        String modifier = getStatusCssModifier(status);
        if (modifier != null) {
            chip.addClassName("status-chip--" + modifier);
        }
        return chip;
    }

    private String getStatusCssModifier(ComplianceDto.ComplianceStatus status) {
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
}