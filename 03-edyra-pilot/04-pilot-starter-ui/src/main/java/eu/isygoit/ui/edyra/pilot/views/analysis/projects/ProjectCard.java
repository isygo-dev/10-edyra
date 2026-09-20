package eu.isygoit.ui.edyra.pilot.views.analysis.projects;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class ProjectCard extends BaseCard<ProjectView, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ProjectDto project;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ProjectCard(ProjectView parentView, ProjectDto project, Runnable onRefresh) {
        super(parentView, null);
        this.project = project;
        this.onRefresh = onRefresh;
        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String date(LocalDate d) {
        return d == null ? "-" : d.format(DATE_FMT);
    }

    /** Enum-aware status label — null-safe. */
    private static String statusLabel(IEnumProjectStatus.Types s) {
        return s == null ? "-" : I18n.t("project.status." + s.name().toLowerCase());
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        Icon projectIcon = VaadinIcon.FOLDER.create();
        projectIcon.addClassName("project-icon");

        Span titleSpan = buildTitleSpan(nz(project.getName()), nz(project.getName()));
        titleSpan.addClassName("card__title-text");

        // Enum name → CSS token (stable, space-free); translated label → display text
        IEnumProjectStatus.Types status = project.getStatus();
        String statusKey = status != null ? status.name() : "";
        String statusLabel = status != null
                ? I18n.t("project.status." + status.name().toLowerCase())
                : "-";
        Span statusChip = buildStatusChip(statusLabel, statusKey);
        statusChip.addClassName("status-badge");

        header.add(projectIcon, titleSpan, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("project.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(project));

        Button editBtn = createEditButton(I18n.t("project.card.edit.tooltip"),
                () -> parentView.updateProject(project));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("project.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteProject(project));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createIconRow(VaadinIcon.USER, I18n.t("project.card.responsible"),
                nz(project.getResponsible())));

        String dates = date(project.getStartDate()) + " → " + date(project.getEndDate());
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("project.card.dates"), dates));

        bodyContainer.add(createIconRow(VaadinIcon.MONEY, I18n.t("project.card.budget"),
                project.getBudget() != null ? String.format("%.0f €", project.getBudget()) : "-"));

        int progress = project.getProgress() != null ? project.getProgress() : 0;
        bodyContainer.add(createProgressRow(progress));

        List<MilestoneDto> milestones = project.getMilestones() != null
                ? project.getMilestones() : Collections.emptyList();
        int total = milestones.size();
        long completed = milestones.stream().filter(MilestoneDto::isCompleted).count();
        bodyContainer.add(createIconRow(VaadinIcon.CLIPBOARD, I18n.t("project.card.milestones"),
                completed + "/" + total + " " + I18n.t("project.card.milestones.done")));
    }

    private HorizontalLayout createProgressRow(int progress) {
        HorizontalLayout progressRow = new HorizontalLayout();
        progressRow.setAlignItems(FlexComponent.Alignment.CENTER);
        progressRow.setSpacing(true);
        progressRow.setWidthFull();
        progressRow.addClassName("meta-row");

        Icon progressIcon = VaadinIcon.CHART_LINE.create();
        progressIcon.addClassName("card__row-icon");

        Span progressLabel = new Span(I18n.t("project.card.progress") + ":");
        progressLabel.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        progressLabel.addClassName(LumoUtility.FontSize.XSMALL);
        progressLabel.addClassName("card__row-label");

        ProgressBar progressBar = new ProgressBar();
        progressBar.setValue(progress / 100.0);
        progressBar.setWidth("100px");
        progressBar.addClassName("progress-bar-small");

        Span progressValue = new Span(progress + "%");
        progressValue.addClassName(LumoUtility.FontSize.XSMALL);
        progressValue.addClassName(LumoUtility.FontWeight.SEMIBOLD);

        progressRow.add(progressIcon, progressLabel, progressBar, progressValue);
        return progressRow;
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value != null ? value : "");
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}