package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProjectDetailsDialog extends DetailsViewDialog {

    private final ProjectDto dto;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ProjectDetailsDialog(ProjectDto dto) {
        super(I18n.t("project.dialog.details.title", dto.getName()));
        this.dto = dto;
        setWidth("700px");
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
        addFieldToGrid(infoGrid, VaadinIcon.FOLDER, I18n.t("project.field.name"), dto.getName());
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("project.field.responsible"), dto.getResponsible());
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.startDate"),
                dto.getStartDate().format(formatter));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.endDate"),
                dto.getEndDate().format(formatter));
        addFieldToGrid(infoGrid, VaadinIcon.MONEY, I18n.t("project.field.budget"),
                String.format("%.0f €", dto.getBudget()));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("project.field.status"),
                I18n.t("project.status." + dto.getStatus().toLowerCase()));
        content.add(createSection(I18n.t("project.dialog.details.section.general"), infoGrid));

        // ─── Progress ──────────────────────────────────────────────────────
        Div progressDiv = new Div();
        progressDiv.setWidthFull();
        ProgressBar bar = new ProgressBar();
        bar.setValue(dto.getProgress() / 100.0);
        bar.setWidthFull();
        com.vaadin.flow.component.html.Span progressText = new com.vaadin.flow.component.html.Span(dto.getProgress() + "%");
        progressText.addClassName("progress-text");
        progressDiv.add(bar, progressText);
        content.add(createSection(I18n.t("project.dialog.details.section.progress"), progressDiv));

        // ─── Description ──────────────────────────────────────────────────
        if (dto.getDescription() != null && !dto.getDescription().isEmpty()) {
            Div descDiv = new Div();
            descDiv.setText(dto.getDescription());
            descDiv.addClassName("detail-description");
            content.add(createSection(I18n.t("project.field.description"), descDiv));
        }

        // ─── Milestones ────────────────────────────────────────────────────
        if (dto.getMilestones() != null && !dto.getMilestones().isEmpty()) {
            Div milestonesDiv = new Div();
            milestonesDiv.setWidthFull();
            milestonesDiv.addClassName("milestones-list");
            for (ProjectDto.MilestoneDto m : dto.getMilestones()) {
                Div item = new Div();
                item.addClassName("milestone-item");
                com.vaadin.flow.component.html.Span icon = new com.vaadin.flow.component.html.Span(
                        m.isCompleted() ? "✅" : "⏳");
                icon.addClassName("milestone-icon");
                com.vaadin.flow.component.html.Span name = new com.vaadin.flow.component.html.Span(m.getName());
                name.addClassName("milestone-name");
                com.vaadin.flow.component.html.Span due = new com.vaadin.flow.component.html.Span(
                        I18n.t("project.dialog.details.milestone.due") + " " + m.getDueDate().format(formatter));
                due.addClassName("milestone-due");
                item.add(icon, name, due);
                if (m.getDescription() != null && !m.getDescription().isEmpty()) {
                    com.vaadin.flow.component.html.Span desc = new com.vaadin.flow.component.html.Span(m.getDescription());
                    desc.addClassName("milestone-desc");
                    item.add(desc);
                }
                milestonesDiv.add(item);
            }
            content.add(createSection(I18n.t("project.dialog.details.section.milestones"), milestonesDiv));
        }

        add(content);
    }
}