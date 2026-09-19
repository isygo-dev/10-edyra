package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class ProjectDetailsDialog extends DetailsViewDialog {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

    /** Enum-aware status label — null-safe. */
    private static String statusLabel(eu.isygoit.enums.IEnumProjectStatus.Types s) {
        return s == null ? "-" : I18n.t("project.status." + s.name().toLowerCase());
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.FOLDER, I18n.t("project.field.name"), nz(dto.getName()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("project.field.responsible"), nz(dto.getResponsible()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.startDate"), date(dto.getStartDate()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("project.field.endDate"), date(dto.getEndDate()));
        addFieldToGrid(infoGrid, VaadinIcon.MONEY, I18n.t("project.field.budget"),
                dto.getBudget() != null ? String.format("%.0f €", dto.getBudget()) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("project.field.status"),
                statusLabel(dto.getStatus()));
        content.add(createSection(I18n.t("project.dialog.details.section.general"), infoGrid));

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
        content.add(createSection(I18n.t("project.dialog.details.section.progress"), progressDiv));

        // ─── Description ──────────────────────────────────────────────────
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descDiv = new Div();
            descDiv.setText(dto.getDescription());
            descDiv.addClassName("detail-description");
            content.add(createSection(I18n.t("project.field.description"), descDiv));
        }

        // ─── Milestones ───────────────────────────────────────────────────
        List<MilestoneDto> milestones = dto.getMilestones() != null
                ? dto.getMilestones() : Collections.emptyList();
        if (!milestones.isEmpty()) {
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
            content.add(createSection(I18n.t("project.dialog.details.section.milestones"), milestonesDiv));
        }

        add(content);
    }
}