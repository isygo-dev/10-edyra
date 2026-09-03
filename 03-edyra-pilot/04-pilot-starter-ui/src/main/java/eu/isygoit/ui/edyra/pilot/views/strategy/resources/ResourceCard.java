package eu.isygoit.ui.edyra.pilot.views.strategy.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ResourceCard extends BaseCard<ResourcesView, Void> {

    private final ResourceDto resource;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ResourceCard(ResourcesView parentView, ResourceDto resource, Runnable onRefresh) {
        super(parentView, null);
        this.resource = resource;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("resource-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "resource-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("resource-card__title-row");

        Span codeSpan = new Span(resource.getCode());
        codeSpan.getStyle().set("font-weight", "700");
        codeSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        Span nameSpan = buildTitleSpan(resource.getName(), resource.getName());

        // Status chip
        String statusLabel = I18n.t("resource.status." + resource.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, statusLabel);
        applyChipColor(statusChip, getChipColorForStatus(resource.getStatus()));

        titleRow.add(nameSpan, codeSpan, statusChip);
        return titleRow;
    }

    private ChipColor getChipColorForStatus(ResourceDto.ResourceStatus status) {
        return switch (status) {
            case AVAILABLE -> ChipColor.SUCCESS;
            case ASSIGNED -> ChipColor.INFO;
            case MAINTENANCE -> ChipColor.WARNING;
            case RETIRED -> ChipColor.NEUTRAL;
        };
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("resource.edit.tooltip"), () -> parentView.openUpdateDialog(resource));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("resource.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteResource(resource));

        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Catégorie
        String categoryLabel = I18n.t("resource.category." + resource.getCategory().name());
        bodyContainer.add(createInfoRow(VaadinIcon.TAG, I18n.t("resource.field.category"), categoryLabel));

        // Sous-catégorie
        if (resource.getSubCategory() != null && !resource.getSubCategory().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.FOLDER, I18n.t("resource.field.subCategory"), resource.getSubCategory()));
        }

        // Localisation
        if (resource.getLocation() != null && !resource.getLocation().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.MAP_MARKER, I18n.t("resource.field.location"), resource.getLocation()));
        }

        // Affectation
        if (resource.getAssignedTo() != null && !resource.getAssignedTo().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("resource.field.assignedTo"), resource.getAssignedTo()));
        }

        // Date d'acquisition
        if (resource.getAcquisitionDate() != null) {
            String date = resource.getAcquisitionDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("resource.field.acquisitionDate"), date));
        }

        // Coût
        if (resource.getPurchaseCost() != null) {
            String cost = String.format("%.2f €", resource.getPurchaseCost());
            bodyContainer.add(createInfoRow(VaadinIcon.MONEY, I18n.t("resource.field.purchaseCost"), cost));
        }

        // Description (si présente)
        if (resource.getDescription() != null && !resource.getDescription().isEmpty()) {
            HorizontalLayout row = new HorizontalLayout();
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.setSpacing(true);
            row.setWidthFull();
            row.addClassName("meta-row");

            Span descLabel = new Span(I18n.t("resource.field.description") + ":");
            descLabel.getStyle().set("font-weight", "500");
            Span descValue = new Span(resource.getDescription());
            descValue.getStyle().set("color", "var(--lumo-secondary-text-color)");
            row.add(descLabel, descValue);
            row.expand(descValue);
            bodyContainer.add(row);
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
        valSpan.getStyle().set("color", "var(--lumo-primary-text-color)");
        row.add(valSpan);
        row.expand(valSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}