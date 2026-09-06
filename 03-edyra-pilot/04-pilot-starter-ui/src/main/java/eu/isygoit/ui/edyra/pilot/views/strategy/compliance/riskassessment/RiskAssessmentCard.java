package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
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

        Span nameSpan = buildTitleSpan(risk.getName(), risk.getName());
        nameSpan.addClassName("card__title");

        String levelLabel = I18n.t("risk.level." + risk.getRiskLevel().name());
        Span levelChip = buildLevelChip(levelLabel, risk.getRiskLevel());

        Span statusChip = buildStatusChip(risk.getStatus());

        titleRow.add(nameSpan, levelChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("risk.edit.tooltip"),
                () -> new UpdateRiskAssessmentDialog(service, risk, onRefresh).open());
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("risk.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> new DeleteRiskAssessmentDialog(service, risk, onRefresh).open());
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

    private Span buildLevelChip(String label, RiskAssessmentDto.RiskLevel level) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        String modifier = level.name().toLowerCase();
        chip.addClassName("status-chip--risk-" + modifier);
        return chip;
    }

    private Span buildStatusChip(String status) {
        Span chip = new Span(status);
        chip.getElement().setAttribute("title", status);
        chip.addClassName("status-chip");
        // Use existing 'active'/'inactive' or custom
        chip.addClassName(status.equals("CLOSED") ? "status-chip--success" : "status-chip--info");
        return chip;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}