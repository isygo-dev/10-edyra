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
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident.dialog.DeleteIncidentDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident.dialog.UpdateIncidentDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.compliance.panels.IncidentPanel;

import java.util.List;

public class IncidentCard extends BaseCard<IncidentPanel, Void> {

    private final IncidentDto incident;
    private final IncidentServiceApi service;
    private final AnnexServiceApi annexService;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public IncidentCard(IncidentPanel parentView,
                        IncidentServiceApi service,
                        AnnexServiceApi annexService,
                        IncidentDto incident, Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.annexService = annexService;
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
        codeSpan.addClassName("edyra-strategic-compliance-incident-incident-card-code-span-93e325f");

        Span titleSpan = buildTitleSpan(incident.getTitle(), incident.getTitle());
        titleSpan.addClassName("card__title");

        Span severityChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofOrUnknown(
                incident.getSeverity(), "incident.severity");
        Span statusChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofOrUnknown(
                incident.getStatus(), "incident.status");

        titleRow.add(codeSpan, titleSpan, severityChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("incident.details.tooltip"),
                () -> new eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident.dialog.IncidentDetailsViewDialog(incident).open()));

        Button editBtn = createEditButton(I18n.t("incident.edit.tooltip"),
                () -> new UpdateIncidentDialog(service, annexService, incident, onRefresh).open());
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("incident.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> new DeleteIncidentDialog(service, incident, onRefresh).open());
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("incident.field.issuer"),
                incident.getIssuer()));
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("incident.field.reportedDate"),
                incident.getReportedDate() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(incident.getReportedDate())) : "-"));
        if (incident.getResolvedDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("incident.field.resolvedDate"),
                    BidiLtr.wrap(LocaleAwareDateFormat.format(incident.getResolvedDate()))));
        }
        bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("incident.field.reportedBy"), incident.getReportedBy()));
        if (incident.getAssignedTo() != null && !incident.getAssignedTo().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("incident.field.assignedTo"), incident.getAssignedTo()));
        }
        if (incident.getResolutionNotes() != null && !incident.getResolutionNotes().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.COMMENT, I18n.t("incident.field.resolutionNotes"), incident.getResolutionNotes()));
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

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, incident.getCode());
    }
}
