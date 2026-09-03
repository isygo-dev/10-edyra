package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import eu.isygoit.dto.compliance.RiskAssessmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ComplianceService;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.RiskAssessmentPanel;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment.dialog.DeleteRiskAssessmentDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment.dialog.UpdateRiskAssessmentDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class RiskAssessmentCard extends BaseCard<RiskAssessmentPanel, Void> {

    private final RiskAssessmentDto risk;
    private final ComplianceService service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RiskAssessmentCard(RiskAssessmentPanel parentView, ComplianceService service,
                              RiskAssessmentDto risk, Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.risk = risk;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(false);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("risk-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "risk-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();
        titleRow.getStyle().setFlexWrap(Style.FlexWrap.WRAP);

        Span nameSpan = buildTitleSpan(risk.getName(), risk.getName());
        nameSpan.addClassName("risk-card__name");

        // Risk level chip
        String levelLabel = I18n.t("risk.level." + risk.getRiskLevel().name());
        Span levelChip = buildStatusChip(levelLabel, levelLabel);
        applyChipColor(levelChip, getChipColorForRiskLevel(risk.getRiskLevel()));

        // Status chip
        Span statusChip = buildStatusChip(risk.getStatus(), risk.getStatus());
        applyChipColor(statusChip, risk.getStatus().equals("CLOSED") ? ChipColor.SUCCESS : ChipColor.INFO);

        titleRow.add(nameSpan, levelChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("risk.edit.tooltip"), () -> {
            new UpdateRiskAssessmentDialog(service, risk, onRefresh).open();
        });
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("risk.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            new DeleteRiskAssessmentDialog(service, risk, onRefresh).open();
        });
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        bodyContainer.add(createInfoRow(VaadinIcon.TAG, I18n.t("risk.field.category"), risk.getCategory()));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("risk.field.assessmentDate"),
                risk.getAssessmentDate() != null ? risk.getAssessmentDate().format(formatter) : "-"));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("risk.field.reviewDate"),
                risk.getReviewDate() != null ? risk.getReviewDate().format(formatter) : "-"));
        if (risk.getMitigationPlan() != null && !risk.getMitigationPlan().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.AMBULANCE, I18n.t("risk.field.mitigationPlan"), risk.getMitigationPlan()));
        }
        if (risk.getResponsible() != null && !risk.getResponsible().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("risk.field.responsible"), risk.getResponsible()));
        }
        if (risk.getNotes() != null && !risk.getNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT, I18n.t("risk.field.notes"), risk.getNotes()));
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

    private ChipColor getChipColorForRiskLevel(RiskAssessmentDto.RiskLevel level) {
        return switch (level) {
            case LOW -> ChipColor.SUCCESS;
            case MEDIUM -> ChipColor.INFO;
            case HIGH -> ChipColor.WARNING;
            case CRITICAL -> ChipColor.ERROR;
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}