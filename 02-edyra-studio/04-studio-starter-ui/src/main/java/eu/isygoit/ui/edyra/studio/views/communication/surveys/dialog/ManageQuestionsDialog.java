package eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyQuestionDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.RowCard;
import eu.isygoit.ui.common.component.RowCardList;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.ArrayList;
import java.util.List;

/**
 * Question manager of a survey. Questions are added, edited, removed and
 * re-ordered in place on the given {@link SurveyDto}; the survey (with its
 * questions) is <b>only persisted when the user clicks OK</b> — the exact same
 * single-save semantics as the parent create/update dialog.
 *
 * <p>The persistence callback {@code onSave} is invoked once, from
 * {@link #onOk()}, after every in-memory change has been applied to the DTO.
 * In the create/update dialog this callback is a no-op — the parent dialog
 * handles the save. In the card action it performs the update.
 *
 * <p>Per-change notifications are gone: adding, editing, deleting or moving a
 * question refreshes the local list but does not persist anything. This matches
 * the create/update behaviour and avoids a partial-save race between the two
 * dialogs.
 */
public class ManageQuestionsDialog extends AbstractEditionDialog {

    private final SurveyDto survey;
    private final Runnable onSave;
    private final RowCardList<SurveyQuestionDto> list;

    public ManageQuestionsDialog(SurveyDto survey, Runnable onSave) {
        super(I18n.t("survey.manageQuestions.title", survey.getTitle()));
        this.survey = survey;
        this.onSave = onSave;

        setOkButtonText(I18n.t("survey.manageQuestions.close"));
        enableCancelButton(true);
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        if (survey.getSurveyQuestions() == null) {
            survey.setSurveyQuestions(new ArrayList<>());
        }

        list = new RowCardList<SurveyQuestionDto>()
                .emptyText(I18n.t("common.empty.title"))
                .cardFactory(this::buildQuestionCard)
                .items(new ArrayList<>(survey.getSurveyQuestions()));

        Button addBtn = new Button(I18n.t("survey.surveyQuestion.add"), VaadinIcon.PLUS.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openEditDialog(null));

        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("studio.dialog.tab.questions"), VaadinIcon.QUESTION_CIRCLE);
        section.add(list, addBtn);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(section);
        add(root);
    }

    private RowCard buildQuestionCard(SurveyQuestionDto q) {
        List<SurveyQuestionDto> questions = survey.getSurveyQuestions();
        int index = questions.indexOf(q);
        RowCard card = RowCard.create()
                .title(q.getText())
                .tag(StudioEnumTag.of(q.getType(), "survey.surveyQuestion.type"))
                .fact(I18n.t("survey.surveyQuestion.required"), q.isRequired()
                        ? I18n.t("survey.surveyQuestion.required.yes")
                        : I18n.t("survey.surveyQuestion.required.no"));
        if (index > 0) {
            card.action(VaadinIcon.ARROW_UP, I18n.t("survey.surveyQuestion.move.up"), () -> moveQuestion(q, -1));
        }
        if (index >= 0 && index < questions.size() - 1) {
            card.action(VaadinIcon.ARROW_DOWN, I18n.t("survey.surveyQuestion.move.down"), () -> moveQuestion(q, 1));
        }
        return card
                .action(VaadinIcon.EDIT, I18n.t("survey.surveyQuestion.edit.existing"), () -> openEditDialog(q))
                .dangerAction(VaadinIcon.TRASH, I18n.t("survey.surveyQuestion.delete"), () -> {
                    survey.getSurveyQuestions().remove(q);
                    refreshGrid();
                });
    }

    private void moveQuestion(SurveyQuestionDto question, int offset) {
        List<SurveyQuestionDto> items = new ArrayList<>(survey.getSurveyQuestions());
        int fromIndex = items.indexOf(question);
        int toIndex = fromIndex + offset;
        if (fromIndex == -1 || toIndex < 0 || toIndex >= items.size()) return;

        items.remove(fromIndex);
        items.add(toIndex, question);

        survey.setSurveyQuestions(items);
        refreshGrid();
    }

    private void openEditDialog(SurveyQuestionDto existing) {
        QuestionEditDialog dialog = new QuestionEditDialog(existing, survey, this::refreshGrid);
        dialog.open();
    }

    private void refreshGrid() {
        list.setItems(new ArrayList<>(survey.getSurveyQuestions()));
    }

    @Override
    protected boolean onOk() {
        // The single save point. In the create/update dialog this is a no-op
        // (the parent dialog persists everything on its own OK); in the card
        // action it runs the service update. Either way: one save, on OK.
        if (onSave != null) {
            onSave.run();
        }
        append(I18n.t("survey.manageQuestions.done"));
        return true;
    }
}