package eu.isygoit.ui.edyra.pilot.views.communication.surveys;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;

import java.util.List;

public class SurveyCard extends BaseCard<SurveyView, Void> {

    private final SurveyMinDto survey;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SurveyCard(SurveyView parentView, SurveyMinDto survey, Runnable onRefresh) {
        super(parentView, null);
        this.survey = survey;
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
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        Icon surveyIcon = VaadinIcon.CLIPBOARD.create();
        surveyIcon.addClassName("survey-icon");

        Span titleSpan = buildTitleSpan(survey.getTitle(), survey.getTitle());
        titleSpan.addClassName("card__title-text");

        IEnumSurveyStatus.Types status = survey.getStatus();
        Span statusChip = status != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(status, "survey.status")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");
        statusChip.addClassName("status-badge");

        if (status == IEnumSurveyStatus.Types.ACTIVE) {
            statusChip.getElement().getThemeList().add("badge success");
        } else if (status == IEnumSurveyStatus.Types.CLOSED) {
            statusChip.getElement().getThemeList().add("badge contrast");
        } else {
            statusChip.getElement().getThemeList().add("badge warning");
        }

        header.add(surveyIcon, titleSpan, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("survey.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(survey));

        Button editBtn = createEditButton(I18n.t("survey.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(survey));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("survey.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteSurvey(survey));

        Button manageBtn = createIconButton(VaadinIcon.CLIPBOARD_CHECK, I18n.t("survey.card.manage.questions.tooltip"));
        manageBtn.addClickListener(e -> parentView.openManageQuestionsDialog(survey));

        return List.of(detailsBtn, editBtn, deleteBtn, manageBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        String dates = "-";
        if (survey.getStartDate() != null && survey.getEndDate() != null) {
            dates = BidiLtr.wrap(LocaleAwareDateFormat.format(survey.getStartDate()))
                    + " → " + BidiLtr.wrap(LocaleAwareDateFormat.format(survey.getEndDate()));
        }
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("survey.card.dates"), dates));

        bodyContainer.add(createIconRow(VaadinIcon.USERS, I18n.t("survey.card.responses"),
                String.valueOf(survey.getTotalResponses())));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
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
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, survey.getCode());
    }
}
