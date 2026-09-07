package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.editor.Editor;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.function.SerializableBiConsumer;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SurveyService;

import java.util.ArrayList;
import java.util.List;

public class ManageQuestionsDialog extends Dialog {

    private final SurveyDto survey;
    private final SurveyService service;
    private final Runnable onUpdate;
    private final Grid<SurveyDto.QuestionDto> grid;
    private final ListDataProvider<SurveyDto.QuestionDto> dataProvider;

    public ManageQuestionsDialog(SurveyDto survey, SurveyService service, Runnable onUpdate) {
        this.survey = survey;
        this.service = service;
        this.onUpdate = onUpdate;

        setHeaderTitle(I18n.t("survey.manageQuestions.title", survey.getTitle()));
        setWidth("800px");
        setMaxWidth("95%");
        setResizable(true);

        // Grid
        grid = new Grid<>(SurveyDto.QuestionDto.class, false);
        grid.setItems(survey.getQuestions());
        grid.addColumn(SurveyDto.QuestionDto::getText).setHeader(I18n.t("survey.question.text")).setAutoWidth(true);
        grid.addColumn(q -> I18n.t("survey.question.type." + q.getType().toLowerCase()))
                .setHeader(I18n.t("survey.question.type")).setAutoWidth(true);
        grid.addColumn(q -> q.isRequired() ? I18n.t("survey.question.required.yes") : I18n.t("survey.question.required.no"))
                .setHeader(I18n.t("survey.question.required")).setAutoWidth(true);

        // Row actions: Edit and Delete
        grid.addComponentColumn(q -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create());
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editBtn.addClickListener(e -> openEditDialog(q));
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.addClickListener(e -> {
                survey.getQuestions().remove(q);
                refreshGrid();
            });
            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader(I18n.t("survey.question.actions")).setWidth("120px").setFlexGrow(0);

        dataProvider = new ListDataProvider<>(survey.getQuestions());
        grid.setDataProvider(dataProvider);

        // Bottom toolbar
        Button addBtn = new Button(I18n.t("survey.question.add"), VaadinIcon.PLUS.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openEditDialog(null));

        Button closeBtn = new Button(I18n.t("survey.manageQuestions.close"), e -> close());
        closeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout toolbar = new HorizontalLayout(addBtn, closeBtn);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        // Layout
        VerticalLayout layout = new VerticalLayout(grid, toolbar);
        layout.setPadding(true);
        layout.setSpacing(true);
        layout.setSizeFull();
        add(layout);
    }

    private void openEditDialog(SurveyDto.QuestionDto existing) {
        QuestionEditDialog dialog = new QuestionEditDialog(existing, survey, () -> {
            refreshGrid();
            // Save survey
            service.save(survey);
            if (onUpdate != null) onUpdate.run();
        });
        dialog.open();
    }

    private void refreshGrid() {
        dataProvider.refreshAll();
        grid.getDataProvider().refreshAll();
    }
}