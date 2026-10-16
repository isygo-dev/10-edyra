package eu.isygoit.ui.edyra.pilot.views.analysis.reports;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class ReportCard extends BaseCard<ReportView, Void> {

    private final ReportMinDto report;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ReportCard(ReportView parentView, ReportMinDto report, Runnable onRefresh) {
        super(parentView, null);
        this.report = report;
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
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        // Nom du rapport
        Span titleSpan = buildTitleSpan(report.getName(), report.getName());

        // Badge de statut (actif/inactif) – même style que Student
        String statusLabel = report.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? I18n.t("report.status.active") : I18n.t("report.status.inactive");
        Span statusChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                statusLabel, report.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? "ACTIVE" : "INACTIVE");

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button viewBtn = createIconButton(VaadinIcon.EYE, I18n.t("report.action.view"));
        viewBtn.addClickListener(e -> parentView.openDetailsDialog(report));

        Button generateBtn = createIconButton(VaadinIcon.PLAY, I18n.t("report.action.generate"));
        generateBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        generateBtn.addClickListener(e -> parentView.generateReport(report));

        Button editBtn = createEditButton(I18n.t("report.action.edit"), () -> parentView.openUpdateDialog(report));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("report.action.delete"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.openDeleteDialog(report));

        return List.of(viewBtn, generateBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Type
        bodyContainer.add(createIconRow(VaadinIcon.TEXT_LABEL, I18n.t("report.field.type"),
                report.getType() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(report.getType(), "report.type")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN")));

        // Programmation
        bodyContainer.add(createIconRow(VaadinIcon.CLOCK, I18n.t("report.field.schedule"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofValue(
                        report.getSchedule() != null ? report.getSchedule() : "NONE", "report.schedule")));

        // Format
        bodyContainer.add(createIconRow(VaadinIcon.FILE, I18n.t("report.field.format"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofValue(
                        report.getFormat(), "report.format")));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        return createIconRow(icon, label, new Span(value != null ? value : ""));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, Component value) {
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

        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // Rien de spécifique
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, report.getCode());
    }
}
