package eu.isygoit.ui.edyra.pilot.views.strategy.staff;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.text.DecimalFormat;
import java.util.List;

/**
 * Card component for displaying a staff member in a compact format.
 * Shows key information such as name, role, status, contact details, and workload.
 */
public class StaffCard extends BaseCard<StaffView, Void> {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");

    private final StaffDto staff;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StaffCard(StaffView parentView, StaffDto staff, Runnable onRefresh) {
        super(parentView, null);
        this.staff = staff;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(false);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("staff-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "staff-card";
    }

    /**
     * Builds the card header: full name with role and status chips.
     */
    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();

        String fullName = staff.getFirstName() + " " + staff.getLastName();
        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("staff-card__name");

        // Role chip
        String roleLabel = I18n.t("staff.role." + staff.getRole().name());
        Span roleChip = buildStatusChip(roleLabel, roleLabel);
        applyChipColor(roleChip, getChipColorForRole(staff.getRole()));

        // Status chip
        String statusLabel = I18n.t("staff.status." + staff.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, statusLabel);
        applyChipColor(statusChip, getChipColorForStatus(staff.getStatus()));

        titleRow.add(nameSpan, roleChip, statusChip);
        return titleRow;
    }

    /**
     * Builds action buttons for the card: edit and delete.
     */
    @Override
    protected List<Button> buildActionButtons() {
        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"), () -> parentView.openUpdateDialog(staff));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("staff.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteStaff(staff));

        return List.of(editBtn, deleteBtn);
    }

    /**
     * Builds the body rows with staff details.
     */
    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Code + Department
        bodyContainer.add(createDoubleRow(VaadinIcon.CODE, staff.getCode(), staff.getDepartment() != null ? staff.getDepartment() : ""));

        // Email + Phone
        bodyContainer.add(createDoubleRow(VaadinIcon.ENVELOPE, staff.getEmail(), staff.getPhone()));

        // Contract type + Workload
        String contractLabel = staff.getContractType() != null ? I18n.t("staff.contract." + staff.getContractType().name()) : "-";
        String workload = staff.getWorkload() != null ? DECIMAL_FORMAT.format(staff.getWorkload()) + " h/w" : "-";
        bodyContainer.add(createDoubleRow(VaadinIcon.FILE, contractLabel, workload));

        // Qualifications
        if (staff.getQualifications() != null && !staff.getQualifications().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.GRAB, I18n.t("staff.field.qualifications"), staff.getQualifications()));
        }

        // Remaining leave days
        String leaveDays = staff.getRemainingLeaveDays() != null ? staff.getRemainingLeaveDays() + " days" : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("staff.field.remainingLeave"), leaveDays));

        // Trainings (comma-separated)
        if (staff.getTrainings() != null && !staff.getTrainings().isEmpty()) {
            String trainings = String.join(", ", staff.getTrainings());
            bodyContainer.add(createInfoRow(VaadinIcon.BOOK, I18n.t("staff.field.trainings"), trainings));
        }
    }

    /**
     * Helper: creates a row with an icon, label, and a value.
     */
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

    /**
     * Helper: creates a row with an icon and two values separated by a pipe.
     */
    private HorizontalLayout createDoubleRow(VaadinIcon icon, String value1, String value2) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");
        row.add(icon.create());
        Span val1 = new Span(value1);
        val1.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        val1.getStyle().set("color", "var(--lumo-primary-text-color)");
        Span sep = new Span("|");
        sep.getStyle().set("color", "var(--lumo-secondary-text-color)");
        sep.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        Span val2 = new Span(value2);
        val2.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        val2.getStyle().set("color", "var(--lumo-secondary-text-color)");
        row.add(val1, sep, val2);
        row.expand(val2);
        return row;
    }

    /**
     * Determines the chip color based on the role.
     */
    private ChipColor getChipColorForRole(StaffDto.StaffRole role) {
        return switch (role) {
            case TEACHER -> ChipColor.ERROR;
            case ADMINISTRATIVE -> ChipColor.INFO;
            case TECHNICAL -> ChipColor.WARNING;
            case SERVICE -> ChipColor.SUCCESS;
            case MANAGEMENT -> ChipColor.WARNING;
            default -> ChipColor.NEUTRAL;
        };
    }

    /**
     * Determines the chip color based on the status.
     */
    private ChipColor getChipColorForStatus(StaffDto.StaffStatus status) {
        return switch (status) {
            case ACTIVE -> ChipColor.SUCCESS;
            case ON_LEAVE -> ChipColor.INFO;
            case UNPAID_LEAVE -> ChipColor.WARNING;
            case SICK_LEAVE -> ChipColor.WARNING;
            case TRAINING -> ChipColor.INFO;
            case SUSPENDED -> ChipColor.WARNING;
            case RESIGNED, RETIRED -> ChipColor.NEUTRAL;
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing to do on attach
    }
}