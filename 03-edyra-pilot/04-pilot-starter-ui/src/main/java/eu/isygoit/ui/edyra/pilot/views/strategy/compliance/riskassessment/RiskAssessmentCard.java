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
import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.RiskAssessmentPanel;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment.dialog.DeleteRiskAssessmentDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment.dialog.UpdateRiskAssessmentDialog;

import java.util.List;

public class RiskAssessmentCard extends BaseCard<RiskAssessmentPanel, Void> {

    private final RiskAssessmentDto risk;
    private final RiskAssessmentServiceApi service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RiskAssessmentCard(RiskAssessmentPanel parentView,
                              RiskAssessmentServiceApi service,
                              RiskAssessmentDto risk,
                              Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.risk = risk;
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
        return "card";   // ✅ scoped
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span nameSpan = buildTitleSpan(risk.getName(), risk.getName());
        nameSpan.addClassName("card__title");
        titleRow.add(nameSpan);

        // ✅ null-safe chips — only add them when the enum is present
        if (risk.getRiskLevel() != null) {
            titleRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    risk.getRiskLevel(), "risk.level"));
        }
        if (risk.getStatus() != null) {
            titleRow.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                    risk.getStatus(), "risk.status"));
        }

        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("risk.details.tooltip"),
                () -> new eu.isygoit.ui.edyra.pilot.views.strategy.compliance.riskassessment.dialog.RiskAssessmentDetailsViewDialog(risk).open()));

        Button editBtn = createEditButton(I18n.t("risk.edit.tooltip"),
                () -> new UpdateRiskAssessmentDialog(service, risk, onRefresh).open());
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("risk.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e ->
                new DeleteRiskAssessmentDialog(service, risk, onRefresh).open());
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.TAG,
                I18n.t("risk.field.category"), nvl(risk.getCategory())));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR,
                I18n.t("risk.field.assessmentDate"),
                risk.getAssessmentDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(risk.getAssessmentDate())) : "-"));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK,
                I18n.t("risk.field.reviewDate"),
                risk.getReviewDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(risk.getReviewDate())) : "-"));

        if (risk.getMitigationPlan() != null && !risk.getMitigationPlan().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.AMBULANCE,
                    I18n.t("risk.field.mitigationPlan"), risk.getMitigationPlan()));
        }
        if (risk.getResponsible() != null && !risk.getResponsible().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER,
                    I18n.t("risk.field.responsible"), risk.getResponsible()));
        }
        if (risk.getNotes() != null && !risk.getNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT,
                    I18n.t("risk.field.notes"), risk.getNotes()));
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

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}