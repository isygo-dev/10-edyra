package eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyQuestionDto;
import eu.isygoit.enums.IEnumQuestionType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.RowCard;
import eu.isygoit.ui.common.component.RowCardList;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link SurveyDto}. Every DTO field except {@code id}
 * is shown across three tabs: general, questions (as a list of cards, one per
 * question, with a summary of its results), and audit.
 *
 * <p><b>Manage questions action.</b> When the {@code onManageQuestions}
 * callback is provided (see {@code SurveyView.openDetailsDialog}), a
 * <i>Manage questions</i> button appears at the top of the Questions tab. Its
 * click closes this dialog and invokes the callback — the caller reopens the
 * details dialog with fresh data once the manage flow finishes.
 */
public class SurveyDetailsDialog extends StudioDetailsDialog {

    private final SurveyDto dto;
    private final Runnable onManageQuestions;

    public SurveyDetailsDialog(SurveyDto dto) {
        this(dto, null);
    }

    public SurveyDetailsDialog(SurveyDto dto, Runnable onManageQuestions) {
        super(I18n.t("survey.dialog.details.title", dto.getTitle()));
        this.dto = dto;
        this.onManageQuestions = onManageQuestions;
        applyWidth(StudioDialogLayout.WIDTH_L);
        buildContent();
    }

    private static SurveyDto.QuestionResultDto findResult(SurveyQuestionDto q, List<SurveyDto.QuestionResultDto> results) {
        return results.stream()
                .filter(r -> r != null
                        && ((r.getQuestionId() != null && r.getQuestionId().equals(q.getId()))
                        || (r.getQuestionText() != null && r.getQuestionText().equals(q.getText()))))
                .findFirst().orElse(null);
    }

    /* ══════════════════════════════════════════════════════════════
     * General tab — unchanged content
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        addGeneralTab();
        addQuestionsTab();
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    /* ══════════════════════════════════════════════════════════════
     * Questions tab — manage button on top + list of question cards
     * ══════════════════════════════════════════════════════════════ */

    private void addGeneralTab() {
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("survey.field.title"), dash(dto.getTitle()));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("survey.field.code"), dash(dto.getCode()));
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_LABEL, I18n.t("survey.field.description"),
                dash(dto.getDescription()));
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("survey.field.targetProfiles"),
                dto.getTargetProfiles() != null && !dto.getTargetProfiles().isEmpty()
                        ? String.join(", ", dto.getTargetProfiles()) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("survey.field.startDate"),
                dto.getStartDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(dto.getStartDate())) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("survey.field.endDate"),
                dto.getEndDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(dto.getEndDate())) : "-");
        StudioEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("survey.field.status"),
                dto.getStatus(), "survey.status");
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("survey.field.responses"),
                dash(dto.getTotalResponses()));
        addTab(I18n.t("survey.dialog.details.section.general"),
                createSection(I18n.t("survey.dialog.details.section.general"), infoGrid));
    }

    private void addQuestionsTab() {
        VerticalLayout tab = StudioDialogLayout.stack();
        tab.setPadding(false);

        // Manage button — only when the caller provided the callback
        if (onManageQuestions != null) {
            Button manageBtn = new Button(
                    I18n.t("survey.dialog.create.manageQuestions"),
                    VaadinIcon.LIST_OL.create(),
                    e -> {
                        // Close this details dialog, then let the caller open
                        // the manage flow. The caller reopens details with
                        // fresh data once manage finishes (see SurveyView).
                        close();
                        onManageQuestions.run();
                    });
            manageBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

            HorizontalLayout header = new HorizontalLayout(manageBtn);
            header.setWidthFull();
            header.setPadding(false);
            header.setSpacing(false);
            header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
            tab.add(header);
        }

        List<SurveyQuestionDto> questions = dto.getSurveyQuestions() != null ? dto.getSurveyQuestions() : Collections.emptyList();
        List<SurveyDto.QuestionResultDto> results = dto.getResults() != null ? dto.getResults() : Collections.emptyList();

        List<SurveyDto.QuestionResultDto> renderedResults = new ArrayList<>();

        // Questions as RowCards, with result facts appended where available
        List<SurveyQuestionDto> items = new ArrayList<>(questions);
        if (items.isEmpty() && results.isEmpty()) {
            tab.add(new Span(I18n.t("survey.dialog.details.noData")));
        } else {
            RowCardList<SurveyQuestionDto> list = new RowCardList<SurveyQuestionDto>()
                    .emptyText(I18n.t("survey.dialog.details.noData"))
                    .cardFactory(q -> {
                        SurveyDto.QuestionResultDto r = findResult(q, results);
                        if (r != null) renderedResults.add(r);
                        return buildQuestionCard(q, r);
                    })
                    .items(items);
            tab.add(list);

            // Orphan results — results without a matching question
            for (SurveyDto.QuestionResultDto r : results) {
                if (r != null && !renderedResults.contains(r)) {
                    tab.add(buildOrphanResultCard(r));
                }
            }
        }

        addTab(I18n.t("survey.dialog.details.section.questions"),
                createSection(I18n.t("survey.dialog.details.section.questions"), tab));
    }

    /**
     * A question as a card: title + type tag + fixed facts + optional result summary.
     */
    private RowCard buildQuestionCard(SurveyQuestionDto q, SurveyDto.QuestionResultDto result) {
        RowCard card = RowCard.create()
                .title(q.getText() != null && !q.getText().isBlank() ? q.getText() : "-")
                .tag(StudioEnumTag.ofOrUnknown(q.getType(), "survey.surveyQuestion.type"))
                .fact(I18n.t("survey.surveyQuestion.required"),
                        q.isRequired() ? I18n.t("survey.surveyQuestion.required.yes")
                                : I18n.t("survey.surveyQuestion.required.no"));

        if (q.getOptions() != null && !q.getOptions().isEmpty()) {
            card.fact(I18n.t("survey.surveyQuestion.options"), String.join(", ", q.getOptions()));
        }

        if (result == null) {
            card.fact(I18n.t("survey.field.responses"), "-");
            return card;
        }

        card.fact(I18n.t("survey.field.responses"), String.valueOf(result.getResponseCount()));

        IEnumQuestionType.Types type = result.getType();
        if (type == IEnumQuestionType.Types.RATING && result.getAverageRating() != null) {
            card.fact(I18n.t("survey.dialog.details.average"),
                    String.format("%.1f/5", result.getAverageRating()));
        } else if (type == IEnumQuestionType.Types.CHOICE
                && result.getChoiceDistribution() != null
                && !result.getChoiceDistribution().isEmpty()) {
            String choices = result.getChoiceDistribution().stream()
                    .map(c -> c.getOption() + ": " + c.getCount())
                    .collect(Collectors.joining(" • "));
            card.fact(I18n.t("survey.surveyQuestion.options"), choices);
        } else if (type == IEnumQuestionType.Types.TEXT
                && result.getSampleTexts() != null
                && !result.getSampleTexts().isEmpty()) {
            String samples = result.getSampleTexts().stream()
                    .limit(3)
                    .map(t -> "• " + t)
                    .collect(Collectors.joining("  "));
            card.fact(I18n.t("survey.dialog.details.samples"), samples);
        }
        return card;
    }

    /**
     * A result that has no matching question — kept visible for completeness.
     */
    private RowCard buildOrphanResultCard(SurveyDto.QuestionResultDto result) {
        RowCard card = RowCard.create()
                .title(result.getQuestionText() != null ? result.getQuestionText() : "-")
                .tag(StudioEnumTag.ofOrUnknown(result.getType(), "survey.surveyQuestion.type"))
                .fact(I18n.t("survey.field.responses"), String.valueOf(result.getResponseCount()));
        if (result.getType() == IEnumQuestionType.Types.RATING && result.getAverageRating() != null) {
            card.fact(I18n.t("survey.dialog.details.average"),
                    String.format("%.1f/5", result.getAverageRating()));
        }
        return card;
    }
}