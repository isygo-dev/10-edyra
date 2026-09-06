package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.compliance.IncidentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ComplianceService;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident.dialog.DeleteIncidentDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident.dialog.UpdateIncidentDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.IncidentPanel;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class IncidentCard extends BaseCard<IncidentPanel, Void> {

    private final IncidentDto incident;
    private final ComplianceService service;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public IncidentCard(IncidentPanel parentView, ComplianceService service,
                        IncidentDto incident, Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.incident = incident;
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
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span codeSpan = new Span(incident.getCode());
        codeSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        Span titleSpan = buildTitleSpan(incident.getTitle(), incident.getTitle());
        titleSpan.addClassName("card__title");

        String severityLabel = I18n.t("incident.severity." + incident.getSeverity().name());
        Span severityChip = buildSeverityChip(severityLabel, incident.getSeverity());

        String statusLabel = I18n.t("incident.status." + incident.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, incident.getStatus());

        titleRow.add(codeSpan, titleSpan, severityChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("incident.edit.tooltip"),
                () -> new UpdateIncidentDialog(service, incident, onRefresh).open());
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("incident.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> new DeleteIncidentDialog(service, incident, onRefresh).open());
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("incident.field.reportedDate"),
                incident.getReportedDate() != null ? incident.getReportedDate().format(formatter) : "-"));
        if (incident.getResolvedDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("incident.field.resolvedDate"),
                    incident.getResolvedDate().format(formatter)));
        }
        bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("incident.field.reportedBy"), incident.getReportedBy()));
        if (incident.getAssignedTo() != null && !incident.getAssignedTo().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("incident.field.assignedTo"), incident.getAssignedTo()));
        }
        if (incident.getResolutionNotes() != null && !incident.getResolutionNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT, I18n.t("incident.field.resolutionNotes"), incident.getResolutionNotes()));
        }
        if (incident.getDescription() != null && !incident.getDescription().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.FILE_TEXT, I18n.t("incident.field.description"), incident.getDescription()));
        }
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private Span buildSeverityChip(String label, IncidentDto.IncidentSeverity severity) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        String modifier = severity.name().toLowerCase();
        chip.addClassName("status-chip--severity-" + modifier);
        return chip;
    }

    private Span buildStatusChip(String label, IncidentDto.IncidentStatus status) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        String modifier = status.name().toLowerCase();
        chip.addClassName("status-chip--incident-" + modifier);
        return chip;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}