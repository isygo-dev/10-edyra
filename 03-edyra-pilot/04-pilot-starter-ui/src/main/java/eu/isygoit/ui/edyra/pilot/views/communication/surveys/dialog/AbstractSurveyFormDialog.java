package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyQuestionDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.RowCard;
import eu.isygoit.ui.common.component.RowCardList;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Shared form of the survey create/update dialogs.
 *
 * <p>Layout: a {@link TabSheet} with two tabs.
 * <ul>
 *   <li><b>General</b> — the survey's own fields.</li>
 *   <li><b>Questions</b> — the {@code Manage questions} button at the top,
 *       followed by a read-only preview of the questions currently held on
 *       the DTO. The preview refreshes every time the manage dialog closes
 *       (add / edit / delete / reorder are all applied to the DTO in memory).</li>
 * </ul>
 *
 * <p>Questions are <b>not saved</b> until the survey is saved — everything
 * lands in {@code target()} and goes to the backend in a single
 * {@link #persist(SurveyDto)} call when the dialog's OK is pressed.
 */
abstract class AbstractSurveyFormDialog extends AbstractEditionDialog {

    private static final List<String> PROFILE_OPTIONS = List.of("FAMILY", "TEACHER", "STAFF");

    final SurveyView parentView;
    final SurveyServiceApi service;
    private final String messagePrefix;

    TextField titleField;
    TextField codeField;
    TextArea descriptionField;
    MultiSelectComboBox<String> profilesCombo;
    DateTimePicker startDatePicker;
    DateTimePicker endDatePicker;
    ComboBox<IEnumSurveyStatus.Types> statusCombo;

    /**
     * Live preview of {@code target().getQuestions()}; refreshed by the manage dialog callback.
     */
    private RowCardList<SurveyQuestionDto> questionsPreview;

    AbstractSurveyFormDialog(String title,
                             Runnable onSuccess,
                             String messagePrefix,
                             SurveyView parentView,
                             SurveyServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    abstract SurveyDto target();

    abstract boolean persist(SurveyDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("survey.dialog.details.section.general")), buildGeneralTab());
        tabs.add(new Tab(I18n.t("pilot.dialog.tab.questions")), buildQuestionsTab());
        add(tabs);
    }

    /* ══════════════════════════════════════════════════════════════
     * General tab
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildGeneralTab() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("survey.dialog.details.section.general"), VaadinIcon.CLIPBOARD_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();

        titleField = new TextField(I18n.t("survey.field.title"));
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setPlaceholder(I18n.t("survey.field.title.placeholder"));
        titleField.setWidthFull();

        codeField = new TextField(I18n.t("survey.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("survey.field.status"));
        statusCombo.setItems(IEnumSurveyStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("survey.status." + s.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        startDatePicker = new DateTimePicker(I18n.t("survey.field.startDate"));
        startDatePicker.setRequiredIndicatorVisible(true);

        endDatePicker = new DateTimePicker(I18n.t("survey.field.endDate"));
        endDatePicker.setRequiredIndicatorVisible(true);

        profilesCombo = new MultiSelectComboBox<>(I18n.t("survey.field.targetProfiles"));
        profilesCombo.setItems(PROFILE_OPTIONS);
        profilesCombo.setPlaceholder(I18n.t("survey.field.targetProfiles.placeholder"));
        profilesCombo.setRequiredIndicatorVisible(true);
        profilesCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("survey.field.description")));
        descriptionField.setPlaceholder(I18n.t("survey.field.description.placeholder"));

        form.add(titleField, codeField, statusCombo, startDatePicker, endDatePicker,
                profilesCombo, descriptionField);
        form.setColspan(titleField, 2);
        form.setColspan(profilesCombo, 2);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Questions tab — manage button on top + live preview list
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildQuestionsTab() {
        VerticalLayout content = PilotDialogLayout.stack();
        content.setPadding(false);

        Button manageQuestionsBtn = new Button(
                I18n.t("survey.dialog.create.manageQuestions"),
                VaadinIcon.LIST_OL.create(),
                e -> openManageQuestions());
        manageQuestionsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        HorizontalLayout header = new HorizontalLayout(manageQuestionsBtn);
        header.setWidthFull();
        header.setPadding(false);
        header.setSpacing(false);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        questionsPreview = new RowCardList<SurveyQuestionDto>()
                .emptyText(I18n.t("survey.surveyQuestion.empty"))
                .cardFactory(this::buildQuestionPreviewCard);

        content.add(header, questionsPreview);
        refreshQuestionsPreview();
        return content;
    }

    /**
     * Read-only preview of a question. No actions — the manage dialog is
     * the single entry point for editing.
     */
    private RowCard buildQuestionPreviewCard(SurveyQuestionDto q) {
        RowCard card = RowCard.create()
                .title(q.getText() != null && !q.getText().isBlank()
                        ? q.getText()
                        : I18n.t("survey.surveyQuestion.untitled"))
                .tag(PilotEnumTag.ofOrUnknown(q.getType(), "survey.surveyQuestion.type"))
                .fact(I18n.t("survey.surveyQuestion.required"),
                        q.isRequired() ? I18n.t("survey.surveyQuestion.required.yes")
                                : I18n.t("survey.surveyQuestion.required.no"));
        if (q.getOptions() != null && !q.getOptions().isEmpty()) {
            card.fact(I18n.t("survey.surveyQuestion.options"), String.join(", ", q.getOptions()));
        }
        return card;
    }

    private void openManageQuestions() {
        // Same DTO instance the parent will persist on OK. The manage dialog
        // mutates it in place; every change refreshes the preview through
        // the callback. No save happens here.
        new ManageQuestionsDialog(target(), this::refreshQuestionsPreview).open();
    }

    /**
     * Re-reads the DTO's question list into the preview. Called on every manage-dialog close.
     */
    private void refreshQuestionsPreview() {
        if (questionsPreview == null) return;
        SurveyDto dto = target();
        List<SurveyQuestionDto> questions = dto != null && dto.getQuestions() != null
                ? new ArrayList<>(dto.getQuestions())
                : new ArrayList<>();
        questionsPreview.setItems(questions);
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(SurveyDto dto) {
        titleField.setValue(dto.getTitle() != null ? dto.getTitle() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        profilesCombo.setValue(dto.getTargetProfiles() != null
                ? new HashSet<>(dto.getTargetProfiles()) : new HashSet<>());
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        statusCombo.setValue(dto.getStatus());
        refreshQuestionsPreview();
    }

    private void applyTo(SurveyDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setTargetProfiles(new ArrayList<>(profilesCombo.getValue()));
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setStatus(statusCombo.getValue());
        // Questions are already on the DTO (added via manage dialog); no copy needed.
    }

    private boolean isValid() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("survey.error.title.required"));
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            append(I18n.t("survey.error.dates.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("survey.error.endDate.after.start"));
            return false;
        }
        if (profilesCombo.getValue() == null || profilesCombo.getValue().isEmpty()) {
            append(I18n.t("survey.error.targetProfiles.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("survey.error.status.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            SurveyDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}