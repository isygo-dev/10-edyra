package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

final class ProjectMilestonesEditor extends VerticalLayout {

    private final VerticalLayout rowsLayout = new VerticalLayout();
    private final List<MilestoneRow> rows = new ArrayList<>();

    ProjectMilestonesEditor(List<MilestoneDto> milestones) {
        setPadding(false);
        setSpacing(true);
        setWidthFull();
        rowsLayout.setPadding(false);
        rowsLayout.setSpacing(true);
        rowsLayout.setWidthFull();
        add(rowsLayout);

        if (milestones != null) {
            milestones.forEach(this::addMilestone);
        }

        Button addButton = new Button(
                I18n.t("project.dialog.details.section.milestones"),
                VaadinIcon.PLUS.create());
        addButton.addClickListener(event -> addMilestone(new MilestoneDto()));
        add(addButton);
    }

    List<MilestoneDto> getMilestones() {
        List<MilestoneDto> milestones = new ArrayList<>();
        for (MilestoneRow row : rows) {
            row.milestone.setName(row.name.getValue());
            row.milestone.setDueDate(row.dueDate.getValue());
            row.milestone.setCompleted(Boolean.TRUE.equals(row.completed.getValue()));
            row.milestone.setDescription(row.description.getValue());
            milestones.add(row.milestone);
        }
        return milestones;
    }

    private void addMilestone(MilestoneDto milestone) {
        MilestoneRow row = new MilestoneRow(milestone);
        rows.add(row);
        rowsLayout.add(row.layout);
    }

    private final class MilestoneRow {

        private final MilestoneDto milestone;
        private final TextField name = new TextField(I18n.t("project.field.name"));
        private final DatePicker dueDate = new DatePicker(I18n.t("project.dialog.details.milestone.due"));
        private final Checkbox completed = new Checkbox(I18n.t("project.card.milestones.done"));
        private final TextArea description = new TextArea(I18n.t("project.field.description"));
        private final FormLayout layout = new FormLayout();

        private MilestoneRow(MilestoneDto milestone) {
            this.milestone = milestone;
            name.setValue(milestone.getName() != null ? milestone.getName() : "");
            dueDate.setValue(milestone.getDueDate());
            completed.setValue(milestone.isCompleted());
            description.setValue(milestone.getDescription() != null ? milestone.getDescription() : "");
            layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
            layout.add(name, dueDate, completed, description);

            Button removeButton = new Button(VaadinIcon.TRASH.create());
            removeButton.addClickListener(event -> {
                rows.remove(this);
                rowsLayout.remove(layout);
            });
            layout.add(removeButton);
            layout.addClassName("project-milestone-editor-row");
        }
    }
}
