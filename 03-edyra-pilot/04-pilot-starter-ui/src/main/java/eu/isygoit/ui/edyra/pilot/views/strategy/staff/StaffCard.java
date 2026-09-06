package eu.isygoit.ui.edyra.pilot.views.strategy.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class StaffCard extends BaseCard<StaffView, Void> {

    private final StaffDto staff;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StaffCard(StaffView parentView, StaffDto staff, Runnable onRefresh) {
        super(parentView, null);
        this.staff = staff;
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

        String fullName = staff.getFirstName() + " " + staff.getLastName();
        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");

        // Role chip
        String roleLabel = I18n.t("staff.role." + staff.getRole().name());
        Span roleChip = buildRoleChip(roleLabel, staff.getRole());

        // Status chip
        String statusLabel = I18n.t("staff.status." + staff.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, staff.getStatus());

        titleRow.add(nameSpan, roleChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("staff.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(staff));

        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"), () -> parentView.openUpdateDialog(staff));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("staff.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteStaff(staff));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Code
        bodyContainer.add(createInfoRow(VaadinIcon.CODE, I18n.t("staff.field.code"), staff.getCode()));

        // Department
        String dept = staff.getDepartment() != null ? staff.getDepartment() : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.BUILDING, I18n.t("staff.field.department"), dept));

        // Email
        bodyContainer.add(createInfoRow(VaadinIcon.ENVELOPE, I18n.t("staff.field.email"), staff.getEmail()));

        // Phone
        bodyContainer.add(createInfoRow(VaadinIcon.PHONE, I18n.t("staff.field.phone"), staff.getPhone()));
    }

    // ─── Helper ────────────────────────────────────────────────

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

    // ─── Chip builders ─────────────────────────────────────────

    private Span buildRoleChip(String label, StaffDto.StaffRole role) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + role.name().toLowerCase());
        return chip;
    }

    private Span buildStatusChip(String label, StaffDto.StaffStatus status) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        String modifier = getStatusCssModifier(status);
        if (modifier != null) {
            chip.addClassName("status-chip--" + modifier);
        }
        return chip;
    }

    private String getStatusCssModifier(StaffDto.StaffStatus status) {
        return switch (status) {
            case ACTIVE -> "active";
            case ON_LEAVE -> "on-leave";
            case UNPAID_LEAVE -> "unpaid-leave";
            case SICK_LEAVE -> "sick";
            case TRAINING -> "training";
            case SUSPENDED -> "suspended";
            case RESIGNED -> "resigned";
            case RETIRED -> "retired";
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}