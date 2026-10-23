package eu.isygoit.ui.edyra.pilot.views.strategy.administration.service;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.ServicesPanel;

import java.util.List;

public class ServiceCard extends BaseCard<AdministrationView, Void> {

    private final ServiceMinDto service;
    private final ServicesPanel panel;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ServiceCard(AdministrationView parentView,
                       ServicesPanel panel,
                       ServiceMinDto service,
                       Runnable onRefresh) {
        super(parentView, null);
        this.service = service;
        this.panel = panel;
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

        Span nameSpan = buildTitleSpan(service.getName(), service.getName());
        nameSpan.addClassName("card__title");

        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(service.getStatus());
        Span activeChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                active ? I18n.t("service.active") : I18n.t("service.inactive"),
                active ? "ACTIVE" : "INACTIVE");

        titleRow.add(nameSpan, activeChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("service.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openServiceDetailsDialog(service));

        Button editBtn = createEditButton(I18n.t("service.edit.tooltip"),
                () -> parentView.openServiceUpdateDialog(service));

        Button toggleBtn = createToggleButton(
                service.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED,
                I18n.t("service.toggle.enable.tooltip"),
                I18n.t("service.toggle.disable.tooltip"),
                () -> parentView.toggleActiveService(service));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("service.delete.tooltip"));
        deleteBtn.addClickListener(e -> parentView.deleteService(service));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.CLUSTER,
                I18n.t("service.field.type"),
                I18n.t("service.type." + service.getServiceType())));

        bodyContainer.add(createInfoRow(VaadinIcon.SITEMAP,
                I18n.t("service.field.department"),
                service.getDepartmentCode() != null ? service.getDepartmentCode() : "-"));

        if (service.getResponsibleStaffCode() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER_STAR,
                    I18n.t("service.field.responsible"),
                    service.getResponsibleStaffCode()));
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

        Span valueSpan = new Span(value == null ? "-" : value);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, service.getCode());
    }
}