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
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class SurveyDetailsDialog extends DetailsViewDialog {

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
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("survey.field.title"), dto.getTitle());
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_LABEL, I18n.t("survey.field.description"),
                dto.getDescription() != null ? dto.getDescription() : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("survey.field.targetProfiles"),
                String.join(", ", dto.getTargetProfiles()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("survey.field.startDate"),
                dto.getStartDate().format(dateFormatter));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("survey.field.endDate"),
                dto.getEndDate().format(dateFormatter));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("survey.field.status"),
                I18n.t("survey.status." + dto.getStatus().name().toLowerCase()));
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("survey.field.responses"),
                String.valueOf(dto.getTotalResponses()));
        content.add(createSection(I18n.t("survey.dialog.details.section.general"), infoGrid));

        // ─── Questions and Results ────────────────────────────────────────
        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            Div questionsDiv = new Div();
            questionsDiv.setWidthFull();
            questionsDiv.addClassName("survey-questions");

            for (QuestionDto q : dto.getQuestions()) {
                Div qBlock = new Div();
                qBlock.addClassName("question-block");

                Span qText = new Span(q.getText());
                qText.addClassName("question-text");
                qBlock.add(qText);

                SurveyDto.QuestionResultDto result = dto.getResults().stream()
                        .filter(r -> r.getQuestionId().equals(q.getId()))
                        .findFirst().orElse(null);

                if (result != null) {
                    qBlock.add(buildResultDisplay(result));
                } else {
                    Span noResult = new Span(I18n.t("survey.dialog.details.noData"));
                    noResult.addClassName("no-result");
                    qBlock.add(noResult);
                }
                questionsDiv.add(qBlock);
            }
            content.add(createSection(I18n.t("survey.dialog.details.section.questions"), questionsDiv));
        }

        add(content);
    }

    private Div buildResultDisplay(SurveyDto.QuestionResultDto result) {
        Div wrapper = new Div();
        wrapper.addClassName("result-wrapper");

        IEnumQuestionType.Types type = result.getType();       // ✅ enum, not String

        if (type == IEnumQuestionType.Types.RATING) {          // ✅ enum comparison
            Span avg = new Span(I18n.t("survey.dialog.details.average")
                    + ": " + String.format("%.1f", result.getAverageRating()) + "/5");
            avg.addClassName("result-avg");
            wrapper.add(avg);

            if (result.getDistribution() != null) {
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
            }
        } else if (type == IEnumQuestionType.Types.CHOICE) {   // ✅ enum comparison
            if (result.getChoiceDistribution() != null) {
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
            }
        }
        return wrapper;
    }
}