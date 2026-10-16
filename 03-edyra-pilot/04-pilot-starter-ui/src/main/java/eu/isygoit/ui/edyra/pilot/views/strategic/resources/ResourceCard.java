package eu.isygoit.ui.edyra.pilot.views.strategic.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class ResourceCard extends BaseCard<ResourcesView, Void> {

    private final ResourceMinDto resource;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ResourceCard(ResourcesView parentView, ResourceMinDto resource, Runnable onRefresh) {
        super(parentView, null);
        this.resource = resource;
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

        Span nameSpan = buildTitleSpan(resource.getName(), resource.getName());
        nameSpan.addClassName("card__title");

        Span codeSpan = new Span(resource.getCode());
        codeSpan.addClassName("resource-code");
        codeSpan.addClassName("edyra-strategic-resources-resource-card-code-span-93e325f");

        Span statusChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofOrUnknown(
                resource.getStatus(), "resource.status");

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

        // Catégorie
        if (resource.getCategory() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.TAG, I18n.t("resource.field.category"),
                    eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                            resource.getCategory(), "resource.category")));
        }

        // Sous-catégorie
        if (isFilled(resource.getSubCategory())) {
            bodyContainer.add(createInfoRow(VaadinIcon.FOLDER, I18n.t("resource.field.subCategory"), resource.getSubCategory()));
        }

        // Stock (quantité + unité)
        if (resource.getQuantity() != null) {
            String qty = resource.getQuantity() + (isFilled(resource.getUnit()) ? " " + resource.getUnit() : "");
            bodyContainer.add(createInfoRow(VaadinIcon.PACKAGE, I18n.t("resource.field.quantity"), qty));
        }

        // Rattachement : service / classe
        if (resource.getServiceId() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.OFFICE, I18n.t("resource.field.service"),
                    "#" + resource.getServiceId()));
        }
        if (resource.getClassId() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.USERS, I18n.t("resource.field.class"),
                    "#" + resource.getClassId()));
        }

    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        return createInfoRow(icon, label, new Span(value));
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, Component value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        value.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    private boolean isFilled(String value) {
        return value != null && !value.isBlank();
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
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, resource.getCode());
    }
}
