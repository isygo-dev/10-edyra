package eu.isygoit.ui.edyra.pilot.views.strategy.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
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

        // Use common card body style
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card"; // uses common 19-cards.css
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span nameSpan = buildTitleSpan(resource.getName(), resource.getName());
        nameSpan.addClassName("card__title");

        Span codeSpan = new Span(resource.getCode());
        codeSpan.addClassName("resource-code");
        codeSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        // Status chip (uses base status-chip + custom modifier)
        String statusLabel = I18n.t("resource.status." + resource.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, resource.getStatus());

        titleRow.add(nameSpan, codeSpan, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("resource.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(resource));

        Button editBtn = createEditButton(I18n.t("resource.edit.tooltip"), () -> parentView.openUpdateDialog(resource));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("resource.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteResource(resource));
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Category
        String categoryLabel = I18n.t("resource.category." + resource.getCategory().name());
        bodyContainer.add(createInfoRow(VaadinIcon.TAG, I18n.t("resource.field.category"), categoryLabel));

        // Sub-category
        if (resource.getSubCategory() != null && !resource.getSubCategory().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.FOLDER, I18n.t("resource.field.subCategory"), resource.getSubCategory()));
        }

        // Location
        if (resource.getLocation() != null && !resource.getLocation().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.MAP_MARKER, I18n.t("resource.field.location"), resource.getLocation()));
        }

        // Assigned to
        if (resource.getAssignedTo() != null && !resource.getAssignedTo().isEmpty()) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER, I18n.t("resource.field.assignedTo"), resource.getAssignedTo()));
        }

        // Acquisition date
        if (resource.getAcquisitionDate() != null) {
            String date = resource.getAcquisitionDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("resource.field.acquisitionDate"), date));
        }

        // Purchase cost
        if (resource.getPurchaseCost() != null) {
            String cost = String.format("%.2f €", resource.getPurchaseCost());
            bodyContainer.add(createInfoRow(VaadinIcon.MONEY, I18n.t("resource.field.purchaseCost"), cost));
        }

        // Description (full width, no icon)
        if (resource.getDescription() != null && !resource.getDescription().isEmpty()) {
            HorizontalLayout row = new HorizontalLayout();
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.setSpacing(true);
            row.addClassName("meta-row");

            Span labelSpan = new Span(I18n.t("resource.field.description") + ":");
            labelSpan.addClassName("card__row-label");

            Span valueSpan = new Span(resource.getDescription());
            valueSpan.addClassName("card__row-value");

            row.add(labelSpan, valueSpan);
            row.expand(valueSpan);
            bodyContainer.add(row);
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

    private Span buildStatusChip(String label, ResourceDto.ResourceStatus status) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        String modifier = getStatusCssModifier(status);
        if (modifier != null) {
            chip.addClassName("status-chip--" + modifier);
        }
        return chip;
    }

    private String getStatusCssModifier(ResourceDto.ResourceStatus status) {
        return switch (status) {
            case AVAILABLE -> "available";
            case ASSIGNED -> "assigned";
            case MAINTENANCE -> "maintenance";
            case RETIRED -> "retired";
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}