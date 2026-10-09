package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Read-only view of a {@link ProjectDto}: every DTO field except {@code id}
 * (never displayed) is shown, including its milestones. {@code code} is
 * read-only; audit fields live in their own tab.
 */
public class ProjectDetailsDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ProjectDto dto;

    public ProjectDetailsDialog(ProjectDto dto) {
        super(I18n.t("project.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String date(LocalDate d) {
        return d == null ? "-" : d.format(FORMATTER);
    }

    private static String dateTime(LocalDateTime value) {
        return value != null ? value.format(DATE_TIME_FORMATTER) : "-";
    }

    private void buildContent() {
        // General information
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.FOLDER, I18n.t("project.field.name"), dash(dto.getName()));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("project.field.code"), dash(dto.getCode()));
        PilotEnumTag.addDetailField(infoGrid, VaadinIcon.CHART_LINE, I18n.t("project.field.status"),
                dto.getStatus(), "project.status");
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("project.field.responsible"), dash(dto.getResponsible()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.startDate"), date(dto.getStartDate()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.endDate"), date(dto.getEndDate()));
        addFieldToGrid(infoGrid, VaadinIcon.MONEY, I18n.t("project.field.budget"),
                dto.getBudget() != null ? String.format("%.0f €", dto.getBudget()) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.FILE_TEXT, I18n.t("project.field.description"),
                dash(dto.getDescription()));
        addTab(I18n.t("project.dialog.details.section.general"),
                createSection(I18n.t("project.dialog.details.section.general"), infoGrid));

        // Progress (computed from the milestones)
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

        // Milestones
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
            item.add(new Span(I18n.t("common.audit.createdBy") + ": " + dash(m.getCreatedBy())));
            item.add(new Span(I18n.t("common.audit.updatedAt") + ": " + dateTime(m.getUpdateDate())));
            item.add(new Span(I18n.t("common.audit.updatedBy") + ": " + dash(m.getUpdatedBy())));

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

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
