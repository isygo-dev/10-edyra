package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.dnd.GridDragEndEvent;
import com.vaadin.flow.component.grid.dnd.GridDragStartEvent;
import com.vaadin.flow.component.grid.dnd.GridDropEvent;
import com.vaadin.flow.component.grid.dnd.GridDropLocation;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogTabs;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.ArrayList;
import java.util.List;

public class ManageQuestionsDialog extends Dialog {

    private final SurveyDto survey;
    private final Runnable onUpdate;
    private final Grid<QuestionDto> grid;
    private QuestionDto draggedItem;

    public ManageQuestionsDialog(SurveyDto survey, Runnable onUpdate) {
        this.survey = survey;
        this.onUpdate = onUpdate;

        setHeaderTitle(I18n.t("survey.manageQuestions.title", survey.getTitle()));
        setWidth("800px");
        setMaxWidth("95%");
        setResizable(true);

        if (survey.getQuestions() == null) {
            survey.setQuestions(new ArrayList<>());
        }

        grid = new Grid<>(QuestionDto.class, false);
        grid.setItems(new ArrayList<>(survey.getQuestions()));

        grid.setRowsDraggable(true);
        grid.addDragStartListener(this::onDragStart);
        grid.addDragEndListener(this::onDragEnd);
        grid.addDropListener(this::onDrop);

        grid.addColumn(q -> {
            Span dragHandle = new Span(VaadinIcon.LINES.create());
            dragHandle.addClassName("drag-handle");
            return dragHandle;
        }).setHeader("").setWidth("40px").setFlexGrow(0);

        grid.addColumn(QuestionDto::getText).setHeader(I18n.t("survey.question.text")).setAutoWidth(true);
        grid.addComponentColumn(q -> PilotEnumTag.of(q.getType(), "survey.question.type"))
                .setHeader(I18n.t("survey.question.type")).setAutoWidth(true);
        grid.addColumn(q -> q.isRequired()
                        ? I18n.t("survey.question.required.yes")
                        : I18n.t("survey.question.required.no"))
                .setHeader(I18n.t("survey.question.required")).setAutoWidth(true);

        grid.addComponentColumn(q -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create());
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editBtn.addClickListener(e -> openEditDialog(q));

            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.addClickListener(e -> {
                survey.getQuestions().remove(q);
                refreshGrid();
                notifyUpdate();
            });
            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader(I18n.t("survey.question.actions")).setWidth("120px").setFlexGrow(0);

        Button addBtn = new Button(I18n.t("survey.question.add"), VaadinIcon.PLUS.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openEditDialog(null));

        Button closeBtn = new Button(I18n.t("survey.manageQuestions.close"), e -> close());
        closeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout toolbar = new HorizontalLayout(addBtn, closeBtn);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        VerticalLayout layout = new VerticalLayout(grid, toolbar);
        layout.setPadding(true);
        layout.setSpacing(true);
        layout.setSizeFull();
        var tabs = PilotDialogTabs.create();
        PilotDialogTabs.addContent(tabs, layout, I18n.t("pilot.dialog.tab.questions"));
        add(tabs);
    }

    private void onDragStart(GridDragStartEvent<QuestionDto> event) {
        draggedItem = event.getDraggedItems().get(0);
    }

    private void onDragEnd(GridDragEndEvent<QuestionDto> event) {
        draggedItem = null;
    }

    private void onDrop(GridDropEvent<QuestionDto> event) {
        if (draggedItem == null) return;
        QuestionDto target = event.getDropTargetItem().orElse(null);
        if (target == null) return;

        List<QuestionDto> items = new ArrayList<>(survey.getQuestions());
        int fromIndex = items.indexOf(draggedItem);
        int toIndex = items.indexOf(target);
        if (fromIndex == -1 || toIndex == -1 || fromIndex == toIndex) return;

        if (event.getDropLocation() == GridDropLocation.BELOW && fromIndex < toIndex) {
            toIndex = toIndex + 1;
        } else if (event.getDropLocation() == GridDropLocation.ABOVE && fromIndex > toIndex) {
            toIndex = toIndex - 1;
        }

        items.remove(fromIndex);
        if (toIndex >= items.size()) {
            items.add(draggedItem);
        } else {
            items.add(toIndex, draggedItem);
        }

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
        grid.setItems(new ArrayList<>(survey.getQuestions()));
        grid.getDataProvider().refreshAll();
    }

    private void notifyUpdate() {
        if (onUpdate != null) onUpdate.run();
    }
}