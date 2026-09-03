package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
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

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(false);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("compliance-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "compliance-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();
        titleRow.getStyle().set("flex-wrap", "wrap");

        Span codeSpan = new Span(compliance.getCode());
        codeSpan.getStyle().set("font-weight", "700");
        codeSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        Span nameSpan = buildTitleSpan(compliance.getName(), compliance.getName());
        nameSpan.addClassName("compliance-card__name");

        // Status chip
        String statusLabel = I18n.t("compliance.status." + compliance.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, statusLabel);
        applyChipColor(statusChip, getChipColorForStatus(compliance.getStatus()));

        titleRow.add(codeSpan, nameSpan, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("compliance.edit.tooltip"), () -> {
            // Open update dialog
            new UpdateComplianceDialog(service, compliance, onRefresh).open();
        });
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("compliance.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            new DeleteComplianceDialog(service, compliance, onRefresh).open();
        });
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Assessment date
        if (compliance.getAssessmentDate() != null) {
            String date = compliance.getAssessmentDate().format(formatter);
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("compliance.field.assessmentDate"), date));
        }
        // Next assessment
        if (compliance.getNextAssessmentDate() != null) {
            String date = compliance.getNextAssessmentDate().format(formatter);
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("compliance.field.nextAssessment"), date));
        }
        // Responsible
        if (compliance.getResponsible() != null && !compliance.getResponsible().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("compliance.field.responsible"), compliance.getResponsible()));
        }
        // Notes (if not too long)
        if (compliance.getNotes() != null && !compliance.getNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT, I18n.t("compliance.field.notes"), compliance.getNotes()));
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

    private ChipColor getChipColorForStatus(ComplianceDto.ComplianceStatus status) {
        return switch (status) {
            case COMPLIANT -> ChipColor.SUCCESS;
            case NON_COMPLIANT -> ChipColor.ERROR;
            case IN_PROGRESS -> ChipColor.INFO;
            case NOT_APPLICABLE -> ChipColor.NEUTRAL;
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}