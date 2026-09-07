package eu.isygoit.ui.edyra.pilot.views.analysis.projects;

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
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProjectCard extends BaseCard<ProjectView, Void> {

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

    @Override
    protected Component buildTitle() {
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        Icon projectIcon = VaadinIcon.FOLDER.create();
        projectIcon.addClassName("project-icon");

        Span titleSpan = buildTitleSpan(project.getName(), project.getName());
        titleSpan.addClassName("card__title-text");

        // Status chip
        String statusKey = "project.status." + project.getStatus().toLowerCase();
        Span statusChip = buildStatusChip(I18n.t(statusKey), project.getStatus());
        statusChip.addClassName("status-badge");

        header.add(projectIcon, titleSpan, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("project.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(project));

        Button editBtn = createEditButton(I18n.t("project.card.edit.tooltip"), () -> parentView.openUpdateDialog(project));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("project.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteProject(project));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Responsible
        bodyContainer.add(createIconRow(VaadinIcon.USER, I18n.t("project.card.responsible"), project.getResponsible()));

        // Dates
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dates = project.getStartDate().format(formatter) + " → " + project.getEndDate().format(formatter);
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("project.card.dates"), dates));

        // Budget
        bodyContainer.add(createIconRow(VaadinIcon.MONEY, I18n.t("project.card.budget"), String.format("%.0f €", project.getBudget())));

        // Progress bar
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
        progressBar.setValue(project.getProgress() / 100.0);
        progressBar.setWidth("100px");
        progressBar.addClassName("progress-bar-small");

        Span progressValue = new Span(project.getProgress() + "%");
        progressValue.addClassName(LumoUtility.FontSize.XSMALL);
        progressValue.addClassName(LumoUtility.FontWeight.SEMIBOLD);

        progressRow.add(progressIcon, progressLabel, progressBar, progressValue);
        bodyContainer.add(progressRow);

        // Milestones count
        int total = project.getMilestones().size();
        long completed = project.getMilestones().stream().filter(ProjectDto.MilestoneDto::isCompleted).count();
        bodyContainer.add(createIconRow(VaadinIcon.CLIPBOARD, I18n.t("project.card.milestones"),
                completed + "/" + total + " " + I18n.t("project.card.milestones.done")));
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

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // Nothing specific
    }
}