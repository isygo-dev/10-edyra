package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.RowCard;
import eu.isygoit.ui.common.component.RowCardList;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.ArrayList;
import java.util.List;

/**
 * Question manager of a survey. Questions are added, edited, removed and
 * re-ordered in place on the given {@link SurveyDto}; {@code onUpdate} runs
 * after every change. Viewer-style footer: Close is the only action (OK),
 * Cancel stays disabled because changes are applied immediately.
 */
public class ManageQuestionsDialog extends PilotActionDialog {

    private final SurveyDto survey;
    private final Runnable onUpdate;
    private final RowCardList<QuestionDto> list;

    public ManageQuestionsDialog(SurveyDto survey, Runnable onUpdate) {
        super(I18n.t("survey.manageQuestions.title", survey.getTitle()));
        this.survey = survey;
        this.onUpdate = onUpdate;

        setOkButtonText(I18n.t("survey.manageQuestions.close"));
        enableCancelButton(false);
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        if (survey.getQuestions() == null) {
            survey.setQuestions(new ArrayList<>());
        }

        list = new RowCardList<QuestionDto>()
                .emptyText(I18n.t("common.empty.title"))
                .cardFactory(this::buildQuestionCard)
                .items(new ArrayList<>(survey.getQuestions()));

        Button addBtn = new Button(I18n.t("survey.question.add"), VaadinIcon.PLUS.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openEditDialog(null));

        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("pilot.dialog.tab.questions"), VaadinIcon.QUESTION_CIRCLE);
        section.add(list, addBtn);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(section);
        add(root);
    }

    private RowCard buildQuestionCard(QuestionDto q) {
        List<QuestionDto> questions = survey.getQuestions();
        int index = questions.indexOf(q);
        RowCard card = RowCard.create()
                .title(q.getText())
                .tag(PilotEnumTag.of(q.getType(), "survey.question.type"))
                .fact(I18n.t("survey.question.required"), q.isRequired()
                        ? I18n.t("survey.question.required.yes")
                        : I18n.t("survey.question.required.no"));
        if (index > 0) {
            card.action(VaadinIcon.ARROW_UP, I18n.t("survey.question.move.up"), () -> moveQuestion(q, -1));
        }
        if (index >= 0 && index < questions.size() - 1) {
            card.action(VaadinIcon.ARROW_DOWN, I18n.t("survey.question.move.down"), () -> moveQuestion(q, 1));
        }
        return card
                .action(VaadinIcon.EDIT, I18n.t("survey.question.edit.existing"), () -> openEditDialog(q))
                .dangerAction(VaadinIcon.TRASH, I18n.t("survey.question.delete"), () -> {
                    survey.getQuestions().remove(q);
                    refreshGrid();
                    notifyUpdate();
                });
    }

    private void moveQuestion(QuestionDto question, int offset) {
        List<QuestionDto> items = new ArrayList<>(survey.getQuestions());
        int fromIndex = items.indexOf(question);
        int toIndex = fromIndex + offset;
        if (fromIndex == -1 || toIndex < 0 || toIndex >= items.size()) return;

        items.remove(fromIndex);
        items.add(toIndex, question);

        survey.setQuestions(items);
        refreshGrid();
        notifyUpdate();
    }

    private void openEditDialog(QuestionDto existing) {
        QuestionEditDialog dialog = new QuestionEditDialog(existing, survey, () -> {
            refreshGrid();
            notifyUpdate();
        });
        dialog.open();
    }

    private void refreshGrid() {
        list.setItems(new ArrayList<>(survey.getQuestions()));
    }

    private void notifyUpdate() {
        if (onUpdate != null) onUpdate.run();
    }

    @Override
    protected boolean onOk() {
        // Changes are already applied: OK only closes the dialog.
        append(I18n.t("survey.manageQuestions.done"));
        return true;
    }
}
