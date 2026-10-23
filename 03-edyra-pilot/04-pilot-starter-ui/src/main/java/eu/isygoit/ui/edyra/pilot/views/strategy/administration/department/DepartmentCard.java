package eu.isygoit.ui.edyra.pilot.views.strategy.administration.department;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.DepartmentsPanel;

import java.util.List;

public class DepartmentCard extends BaseCard<AdministrationView, Void> {

    private final DepartmentMinDto department;
    private final DepartmentsPanel panel;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public DepartmentCard(AdministrationView parentView,
                          DepartmentsPanel panel,
                          DepartmentMinDto department,
                          Runnable onRefresh) {
        super(parentView, null);
        this.department = department;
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

        Span nameSpan = buildTitleSpan(department.getName(), department.getName());
        nameSpan.addClassName("card__title");

        boolean active = IEnumEnabledBinaryStatus.Types.ENABLED.equals(department.getStatus());
        Span activeChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                active ? I18n.t("department.active") : I18n.t("department.inactive"),
                active ? "ACTIVE" : "INACTIVE");

        titleRow.add(nameSpan, activeChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("department.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDepartmentDetailsDialog(department));

        Button editBtn = createEditButton(I18n.t("department.edit.tooltip"),
                () -> parentView.openDepartmentUpdateDialog(department));

        Button toggleBtn = createToggleButton(
                department.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED,
                I18n.t("department.toggle.enable.tooltip"),
                I18n.t("department.toggle.disable.tooltip"),
                () -> parentView.toggleActiveDepartment(department));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("department.delete.tooltip"));
        deleteBtn.addClickListener(e -> parentView.deleteDepartment(department));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.CLUSTER,
                I18n.t("department.field.type"),
                I18n.t("department.type." + department.getDepartmentType())));

        if (department.getResponsibleStaffCode() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER_STAR,
                    I18n.t("department.field.responsible"),
                    department.getResponsibleStaffCode()));
        }

        if (department.getSite() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.BUILDING,
                    I18n.t("department.field.site"),
                    department.getSite()));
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
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, department.getCode());
    }
}