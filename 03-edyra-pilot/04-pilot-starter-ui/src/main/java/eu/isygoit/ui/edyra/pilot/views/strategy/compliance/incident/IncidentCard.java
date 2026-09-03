package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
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

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(false);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("incident-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "incident-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();
        titleRow.getStyle().setFlexWrap(Style.FlexWrap.WRAP);

        Span codeSpan = new Span(incident.getCode());
        codeSpan.getStyle().set("font-weight", "700");
        codeSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        Span titleSpan = buildTitleSpan(incident.getTitle(), incident.getTitle());
        titleSpan.addClassName("incident-card__title");

        // Severity chip
        String severityLabel = I18n.t("incident.severity." + incident.getSeverity().name());
        Span severityChip = buildStatusChip(severityLabel, severityLabel);
        applyChipColor(severityChip, getChipColorForSeverity(incident.getSeverity()));

        // Status chip
        String statusLabel = I18n.t("incident.status." + incident.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, statusLabel);
        applyChipColor(statusChip, getChipColorForStatus(incident.getStatus()));

        titleRow.add(codeSpan, titleSpan, severityChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("incident.edit.tooltip"), () -> {
            new UpdateIncidentDialog(service, incident, onRefresh).open();
        });
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("incident.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            new DeleteIncidentDialog(service, incident, onRefresh).open();
        });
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
        row.setWidthFull();
        row.addClassName("meta-row");
        row.add(icon.create());
        row.add(new Span(label + ":"));
        Span valSpan = new Span(value);
        valSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        valSpan.getStyle().set("color", "var(--lumo-primary-text-color)");
        row.add(valSpan);
        row.expand(valSpan);
        return row;
    }

    private ChipColor getChipColorForSeverity(IncidentDto.IncidentSeverity severity) {
        return switch (severity) {
            case LOW -> ChipColor.SUCCESS;
            case MEDIUM -> ChipColor.INFO;
            case HIGH -> ChipColor.WARNING;
            case CRITICAL -> ChipColor.ERROR;
        };
    }

    private ChipColor getChipColorForStatus(IncidentDto.IncidentStatus status) {
        return switch (status) {
            case REPORTED -> ChipColor.WARNING;
            case INVESTIGATING -> ChipColor.INFO;
            case RESOLVED -> ChipColor.SUCCESS;
            case CLOSED -> ChipColor.NEUTRAL;
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}