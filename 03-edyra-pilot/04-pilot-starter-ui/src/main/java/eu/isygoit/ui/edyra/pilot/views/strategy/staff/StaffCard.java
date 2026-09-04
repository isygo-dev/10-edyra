package eu.isygoit.ui.edyra.pilot.views.strategy.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.text.DecimalFormat;
import java.util.List;

@CssImport("./styles/split/16-staff.css")
public class StaffCard extends BaseCard<StaffView, Void> {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");

    private final StaffDto staff;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StaffCard(StaffView parentView, StaffDto staff, Runnable onRefresh) {
        super(parentView, null);
        this.staff = staff;
        this.onRefresh = onRefresh;

        // Use common card body style
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card"; // relies on 19-cards.css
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

        // Role chip (uses status-chip base with custom modifier)
        String roleLabel = I18n.t("staff.role." + staff.getRole().name());
        Span roleChip = buildRoleChip(roleLabel, staff.getRole());

        // Status chip (uses standard status-chip from 20-chips.css)
        String statusLabel = I18n.t("staff.status." + staff.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, staff.getStatus());

        titleRow.add(nameSpan, roleChip, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"), () -> parentView.openUpdateDialog(staff));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("staff.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteStaff(staff));
        return List.of(editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Code + Department
        bodyContainer.add(createDoubleRow(VaadinIcon.CODE,
                staff.getCode(),
                staff.getDepartment() != null ? staff.getDepartment() : ""));

        // Email
        bodyContainer.add(createInfoRow(VaadinIcon.ENVELOPE,
                I18n.t("staff.field.email"),
                staff.getEmail()));

        // Phone
        bodyContainer.add(createInfoRow(VaadinIcon.PHONE,
                I18n.t("staff.field.phone"),
                staff.getPhone()));

        // Contract type
        String contractLabel = staff.getContractType() != null
                ? I18n.t("staff.contract." + staff.getContractType().name())
                : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.FILE,
                I18n.t("staff.field.contractType"),
                contractLabel));

        // Workload
        String workload = staff.getWorkload() != null
                ? DECIMAL_FORMAT.format(staff.getWorkload()) + " h/w"
                : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.CLOCK,
                I18n.t("staff.field.workload"),
                workload));

        // Qualifications
        if (staff.getQualifications() != null && !staff.getQualifications().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.GRAB,
                    I18n.t("staff.field.qualifications"),
                    staff.getQualifications()));
        }

        // Remaining leave days
        String leaveDays = staff.getRemainingLeaveDays() != null
                ? staff.getRemainingLeaveDays() + " days"
                : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR,
                I18n.t("staff.field.remainingLeave"),
                leaveDays));

        // Trainings
        if (staff.getTrainings() != null && !staff.getTrainings().isEmpty()) {
            String trainings = String.join(", ", staff.getTrainings());
            bodyContainer.add(createInfoRow(VaadinIcon.BOOK,
                    I18n.t("staff.field.trainings"),
                    trainings));
        }
    }

    // ─── Helper rows using common meta-row styling ────────────────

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

    private HorizontalLayout createDoubleRow(VaadinIcon icon, String value1, String value2) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span val1 = new Span(value1);
        val1.addClassName("card__row-value");
        Span sep = new Span("|");
        sep.addClassName("card__row-sep");
        Span val2 = new Span(value2);
        val2.addClassName("card__row-value");

        row.add(iconComponent, val1, sep, val2);
        row.expand(val2);
        return row;
    }

    // ─── Chip builders ─────────────────────────────────────────────

    private Span buildRoleChip(String label, StaffDto.StaffRole role) {
        Span chip = new Span(label);
        chip.addClassName("status-chip");
        // use a modifier like status-chip--teacher, status-chip--admin, etc.
        String modifier = role.name().toLowerCase();
        chip.addClassName("status-chip--" + modifier);
        return chip;
    }

    private Span buildStatusChip(String label, StaffDto.StaffStatus status) {
        Span chip = new Span(label);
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