package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class ProjectDetailsDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ProjectDto dto;

    public ProjectDetailsDialog(ProjectDto dto) {
        super(I18n.t("project.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String date(LocalDate d) {
        return d == null ? "-" : d.format(FORMATTER);
    }

    private void buildContent() {
        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.FOLDER, I18n.t("project.field.name"), nz(dto.getName()));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("budget.field.code"), nz(dto.getCode()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("project.field.responsible"), nz(dto.getResponsible()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.startDate"), date(dto.getStartDate()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.endDate"), date(dto.getEndDate()));
        addFieldToGrid(infoGrid, VaadinIcon.MONEY, I18n.t("project.field.budget"),
                dto.getBudget() != null ? String.format("%.0f €", dto.getBudget()) : "-");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.CHART_LINE, I18n.t("project.field.status"),
                dto.getStatus(), "project.status");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"), dateTime(dto.getCreateDate()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("common.audit.createdBy"), nz(dto.getCreatedBy()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.updatedAt"), dateTime(dto.getUpdateDate()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"), nz(dto.getUpdatedBy()));
        addTab(I18n.t("project.dialog.details.section.general"),
                createSection(I18n.t("project.dialog.details.section.general"), infoGrid));

        // ─── Progress ──────────────────────────────────────────────────────
        Div progressDiv = new Div();
        progressDiv.setWidthFull();
        ProgressBar bar = new ProgressBar();
        int progress = dto.getProgress() != null ? dto.getProgress() : 0;
        bar.setValue(progress / 100.0);
        bar.setWidthFull();
        Span progressText = new Span(progress + "%");
        progressText.addClassName("progress-text");
        progressDiv.add(bar, progressText);
        addTab(I18n.t("project.dialog.details.section.progress"),
                createSection(I18n.t("project.dialog.details.section.progress"), progressDiv));

        // ─── Description ──────────────────────────────────────────────────
        Div descDiv = new Div();
        descDiv.setText(dto.getDescription() != null && !dto.getDescription().isBlank()
                ? dto.getDescription() : "-");
        descDiv.addClassName("detail-description");
        addTab(I18n.t("project.field.description"),
                createSection(I18n.t("project.field.description"), descDiv));

        // ─── Milestones ───────────────────────────────────────────────────
        List<MilestoneDto> milestones = dto.getMilestones() != null
                ? dto.getMilestones() : Collections.emptyList();
        Div milestonesDiv = new Div();
        milestonesDiv.setWidthFull();
        milestonesDiv.addClassName("milestones-list");
        for (MilestoneDto m : milestones) {
                Div item = new Div();
                item.addClassName("milestone-item");

                Span icon = new Span(m.isCompleted() ? "✅" : "⏳");
                icon.addClassName("milestone-icon");

                Span name = new Span(m.getName() != null ? m.getName() : "");
                name.addClassName("milestone-name");

                if (m.getProject() != null && !m.getProject().isBlank()) {
                    Span project = new Span(I18n.t("project.field.name") + ": " + m.getProject());
                    project.addClassName("milestone-project");
                    item.add(project);
                }
                item.add(new Span(I18n.t("common.audit.createdAt") + ": " + dateTime(m.getCreateDate())));
                item.add(new Span(I18n.t("common.audit.createdBy") + ": " + nz(m.getCreatedBy())));
                item.add(new Span(I18n.t("common.audit.updatedAt") + ": " + dateTime(m.getUpdateDate())));
                item.add(new Span(I18n.t("common.audit.updatedBy") + ": " + nz(m.getUpdatedBy())));

                Span due = new Span(I18n.t("project.dialog.details.milestone.due")
                        + " " + date(m.getDueDate()));
                due.addClassName("milestone-due");

                item.add(icon, name, due);
                if (m.getDescription() != null && !m.getDescription().isBlank()) {
                    Span desc = new Span(m.getDescription());
                    desc.addClassName("milestone-desc");
                    item.add(desc);
                }
                milestonesDiv.add(item);
        }
        if (milestones.isEmpty()) {
            milestonesDiv.setText("-");
        }
        addTab(I18n.t("project.dialog.details.section.milestones"),
                createSection(I18n.t("project.dialog.details.section.milestones"), milestonesDiv));
    }

    private static String dateTime(LocalDateTime value) {
        return value != null ? value.format(DATE_TIME_FORMATTER) : "-";
    }
}