package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.QuestionDto;                 // ✅ added
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumQuestionType;             // ✅ for enum comparison
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SurveyDetailsDialog extends PilotDetailsDialog {

    private final SurveyDto dto;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public SurveyDetailsDialog(SurveyDto dto) {
        super(I18n.t("survey.dialog.details.title", dto.getTitle()));
        this.dto = dto;
        setWidth("750px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("survey.field.title"), dto.getTitle());
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("budget.field.code"), dto.getCode());
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_LABEL, I18n.t("survey.field.description"),
                dto.getDescription() != null ? dto.getDescription() : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("survey.field.targetProfiles"),
                dto.getTargetProfiles() != null && !dto.getTargetProfiles().isEmpty()
                        ? String.join(", ", dto.getTargetProfiles()) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("survey.field.startDate"),
                dto.getStartDate() != null ? dto.getStartDate().format(dateFormatter) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("survey.field.endDate"),
                dto.getEndDate() != null ? dto.getEndDate().format(dateFormatter) : "-");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("survey.field.status"),
                dto.getStatus(), "survey.status");
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("survey.field.responses"),
                String.valueOf(dto.getTotalResponses()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"),
                dto.getCreateDate() != null ? dto.getCreateDate().format(dateFormatter) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("common.audit.createdBy"), dto.getCreatedBy());
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.updatedAt"),
                dto.getUpdateDate() != null ? dto.getUpdateDate().format(dateFormatter) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"), dto.getUpdatedBy());
        addTab(I18n.t("survey.dialog.details.section.general"),
                createSection(I18n.t("survey.dialog.details.section.general"), infoGrid));

        // ─── Questions and Results ────────────────────────────────────────
        {
            Div questionsDiv = new Div();
            questionsDiv.setWidthFull();
            questionsDiv.addClassName("survey-questions");

            List<QuestionDto> questions = dto.getQuestions() != null ? dto.getQuestions() : Collections.emptyList();
            List<SurveyDto.QuestionResultDto> results = dto.getResults() != null
                    ? dto.getResults() : Collections.emptyList();
            List<SurveyDto.QuestionResultDto> renderedResults = new ArrayList<>();
            for (QuestionDto q : questions) {
                Div qBlock = new Div();
                qBlock.addClassName("question-block");

                Span qText = new Span(q.getText() != null ? q.getText() : "-");
                qText.addClassName("question-text");
                qBlock.add(qText);
                qBlock.add(new Span(I18n.t("survey.question.type") + ": "
                        + (q.getType() != null ? I18n.t("survey.question.type." + q.getType().name()) : "-")));
                qBlock.add(new Span(I18n.t("survey.question.required") + ": "
                        + (q.isRequired() ? I18n.t("survey.question.required.yes")
                        : I18n.t("survey.question.required.no"))));
                qBlock.add(new Span("Survey: "
                        + (q.getSurvey() != null && !q.getSurvey().isBlank() ? q.getSurvey() : dto.getTitle())));
                qBlock.add(new Span(I18n.t("survey.question.options") + ": "
                        + (q.getOptions() != null && !q.getOptions().isEmpty()
                        ? String.join(", ", q.getOptions()) : "-")));
                qBlock.add(new Span(I18n.t("common.audit.createdAt") + ": "
                        + (q.getCreateDate() != null ? q.getCreateDate().format(dateFormatter) : "-")));
                qBlock.add(new Span(I18n.t("common.audit.createdBy") + ": "
                        + (q.getCreatedBy() != null ? q.getCreatedBy() : "-")));
                qBlock.add(new Span(I18n.t("common.audit.updatedAt") + ": "
                        + (q.getUpdateDate() != null ? q.getUpdateDate().format(dateFormatter) : "-")));
                qBlock.add(new Span(I18n.t("common.audit.updatedBy") + ": "
                        + (q.getUpdatedBy() != null ? q.getUpdatedBy() : "-")));

                SurveyDto.QuestionResultDto result = results.stream()
                        .filter(r -> r != null && ((r.getQuestionId() != null && r.getQuestionId().equals(q.getId()))
                                || (r.getQuestionText() != null && r.getQuestionText().equals(q.getText()))))
                        .findFirst().orElse(null);

                if (result != null) {
                    renderedResults.add(result);
                    qBlock.add(new Span(I18n.t("survey.question.text") + ": "
                            + (result.getQuestionText() != null ? result.getQuestionText() : "-")));
                    qBlock.add(buildResultDisplay(result));
                } else {
                    Span noResult = new Span(I18n.t("survey.dialog.details.noData"));
                    noResult.addClassName("no-result");
                    qBlock.add(noResult);
                }
                questionsDiv.add(qBlock);
            }
            for (SurveyDto.QuestionResultDto result : results) {
                if (result != null && !renderedResults.contains(result)) {
                    Div resultBlock = new Div();
                    resultBlock.addClassName("question-block");
                    resultBlock.add(new Span(I18n.t("survey.question.text") + ": "
                            + (result.getQuestionText() != null ? result.getQuestionText() : "-")));
                    resultBlock.add(buildResultDisplay(result));
                    questionsDiv.add(resultBlock);
                }
            }
            if (questions.isEmpty() && results.isEmpty()) {
                questionsDiv.add(new Span(I18n.t("survey.dialog.details.noData")));
            }
            addTab(I18n.t("survey.dialog.details.section.questions"),
                    createSection(I18n.t("survey.dialog.details.section.questions"), questionsDiv));
        }
    }

    private Div buildResultDisplay(SurveyDto.QuestionResultDto result) {
        Div wrapper = new Div();
        wrapper.addClassName("result-wrapper");

        IEnumQuestionType.Types type = result.getType();       // ✅ enum, not String
        wrapper.add(new Span(I18n.t("survey.question.type") + ": "
                + (type != null ? I18n.t("survey.question.type." + type.name()) : "-")));
        wrapper.add(new Span(I18n.t("survey.field.responses") + ": " + result.getResponseCount()));

        if (type == IEnumQuestionType.Types.RATING) {          // ✅ enum comparison
            Span avg = new Span(I18n.t("survey.dialog.details.average")
                    + ": " + (result.getAverageRating() != null
                    ? String.format("%.1f", result.getAverageRating()) : "-") + "/5");
            avg.addClassName("result-avg");
            wrapper.add(avg);

            if (result.getDistribution() != null && !result.getDistribution().isEmpty()) {
                Div distDiv = new Div();
                distDiv.addClassName("rating-distribution");
                int maxCount = result.getDistribution().stream()
                        .mapToInt(SurveyDto.RatingDistribution::getCount).max().orElse(1);
                for (SurveyDto.RatingDistribution dist : result.getDistribution()) {
                    Div row = new Div();
                    row.addClassName("dist-row");
                    Span label = new Span(dist.getRating() + "★");
                    label.addClassName("dist-label");
                    ProgressBar bar = new ProgressBar();
                    bar.setValue((double) dist.getCount() / maxCount);
                    bar.setWidth("100%");
                    Span count = new Span(String.valueOf(dist.getCount()));
                    count.addClassName("dist-count");
                    row.add(label, bar, count);
                    distDiv.add(row);
                }
                wrapper.add(distDiv);
            } else {
                wrapper.add(new Span(I18n.t("survey.dialog.details.noData")));
            }
        } else if (type == IEnumQuestionType.Types.CHOICE) {   // ✅ enum comparison
            if (result.getChoiceDistribution() != null && !result.getChoiceDistribution().isEmpty()) {
                int total = result.getChoiceDistribution().stream()
                        .mapToInt(SurveyDto.ChoiceDistribution::getCount).sum();
                for (SurveyDto.ChoiceDistribution choice : result.getChoiceDistribution()) {
                    Div row = new Div();
                    row.addClassName("choice-row");
                    Span label = new Span(choice.getOption());
                    label.addClassName("choice-label");
                    double pct = total > 0 ? (double) choice.getCount() / total * 100 : 0;
                    Span value = new Span(String.format("%d (%.0f%%)", choice.getCount(), pct));
                    value.addClassName("choice-value");
                    row.add(label, value);
                    wrapper.add(row);
                }
            } else {
                wrapper.add(new Span(I18n.t("survey.dialog.details.noData")));
            }
        } else { // TEXT
            if (result.getSampleTexts() != null && !result.getSampleTexts().isEmpty()) {
                Div textsDiv = new Div();
                textsDiv.addClassName("text-samples");
                for (String text : result.getSampleTexts()) {
                    Span sample = new Span("• " + text);
                    sample.addClassName("sample-text");
                    textsDiv.add(sample);
                }
                wrapper.add(textsDiv);
            } else {
                wrapper.add(new Span(I18n.t("survey.dialog.details.noData")));
            }
        }
        return wrapper;
    }
}