package eu.isygoit.ui.edyra.pilot.views.strategic.staff;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumWorkload;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Card view for a single {@link StaffDto}.
 * <p>
 * Renders the identity header (name + role + status chips), a compact
 * summary body, and the standard action buttons (details / edit / delete).
 */
public class StaffCard extends BaseCard<StaffView, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

    /* ==================================================================
     * Header — name + role chip + status chip
     * ================================================================== */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ==================================================================
     * Action buttons
     * ================================================================== */

    private static String workloadLabel(IEnumWorkload.Types workload) {
        return workload == null ? "-" : I18n.t("staff.workload." + workload.name());
    }

    /* ==================================================================
     * Body rows
     * ================================================================== */

    private static String subjectLabel(SubjectDto s) {
        if (s == null) return "-";
        if (s.getCode() != null && !s.getCode().isBlank()) return s.getCode();
        if (s.getName() != null && !s.getName().isBlank()) return s.getName();
        return "-";
    }

    /* ==================================================================
     * Chips — one safe fallback branch each
     * ================================================================== */

    private static String levelsLabel(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream()
                .map(l -> l.getCode() != null ? l.getCode() : l.getName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        String fullName = (nz(staff.getFirstName()) + " " + nz(staff.getLastName())).trim();
        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");

        Span roleChip = buildRoleChip(staff.getRole());
        Span statusChip = buildStatusChip(staff.getStatus());

        titleRow.add(nameSpan, roleChip, statusChip);
        return titleRow;
    }

    /* ==================================================================
     * CSS modifiers — now exhaustive for every enum value
     * ================================================================== */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("staff.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(staff));

        Button editBtn = createEditButton(I18n.t("staff.edit.tooltip"),
                () -> parentView.openUpdateDialog(staff));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("staff.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteStaff(staff));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Identification
        bodyContainer.add(createInfoRow(VaadinIcon.CODE, I18n.t("staff.field.code"), nz(staff.getCode())));
        bodyContainer.add(createInfoRow(VaadinIcon.BRIEFCASE, I18n.t("staff.field.jobTitle"),
                nz(staff.getJobTitle())));
        bodyContainer.add(createInfoRow(VaadinIcon.BUILDING, I18n.t("staff.field.service"),
                nz(staff.getService())));
        bodyContainer.add(createInfoRow(VaadinIcon.MAP_MARKER, I18n.t("staff.field.site"),
                nz(staff.getSite())));

        // Contact
        bodyContainer.add(createInfoRow(VaadinIcon.ENVELOPE, I18n.t("staff.field.email"),
                nz(staff.getEmail())));
        bodyContainer.add(createInfoRow(VaadinIcon.PHONE, I18n.t("staff.field.phone"),
                nz(staff.getPhone())));

        // Contract
        bodyContainer.add(createInfoRow(VaadinIcon.FILE, I18n.t("staff.field.contractType"),
                staff.getContractType() != null
                        ? I18n.t("staff.contract." + staff.getContractType().name())
                        : "-"));

        bodyContainer.add(createInfoRow(VaadinIcon.CLOCK, I18n.t("staff.field.workload"),
                workloadLabel(staff.getWorkload())));

        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, I18n.t("staff.field.hireDate"),
                staff.getHireDate() != null ? staff.getHireDate().format(DATE_FMT) : "-"));

        // Teaching profile — only shown when relevant
        if (staff.getMainSubject() != null || (staff.getTeachingLevels() != null && !staff.getTeachingLevels().isEmpty())) {
            bodyContainer.add(createInfoRow(VaadinIcon.BOOK, I18n.t("staff.field.mainSubject"),
                    subjectLabel(staff.getMainSubject())));
            bodyContainer.add(createInfoRow(VaadinIcon.BOOK, I18n.t("staff.field.teachingLevels"),
                    levelsLabel(staff.getTeachingLevels())));
        }
    }

    /* ==================================================================
     * Row helper
     * ================================================================== */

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

    /* ==================================================================
     * Small formatters
     * ================================================================== */

    private Span buildRoleChip(IEnumStaffRole.Types role) {
        String label = role == null ? "-" : I18n.t("staff.role." + role.name());
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + (role == null ? "other" : roleCss(role)));
        return chip;
    }

    private Span buildStatusChip(IEnumStaffStatus.Types status) {
        String label = status == null ? "-" : I18n.t("staff.status." + status.name());
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + statusCss(status));
        return chip;
    }

    private String roleCss(IEnumStaffRole.Types role) {
        return switch (role) {
            case TEACHER -> "teacher";
            case RESEARCHER -> "researcher";
            case MANAGEMENT -> "management";
            case ADMINISTRATIVE -> "administrative";
            case TECHNICAL -> "technical";
            case SERVICE -> "service";
            case HEALTH -> "health";
            case COUNSELLING -> "counselling";
            case LIBRARY -> "library";
            case SUPPORT -> "support";
            case OTHER -> "other";
        };
    }

    private String statusCss(IEnumStaffStatus.Types status) {
        if (status == null) return "other";
        return switch (status) {
            case ACTIVE -> "active";
            case PROBATION -> "probation";
            case ON_LEAVE -> "on-leave";
            case UNPAID_LEAVE -> "unpaid-leave";
            case SICK_LEAVE -> "sick";
            case MATERNITY_LEAVE -> "maternity";
            case PATERNITY_LEAVE -> "paternity";
            case TRAINING -> "training";
            case SUSPENDED -> "suspended";
            case RESIGNED -> "resigned";
            case TERMINATED -> "terminated";
            case RETIRED -> "retired";
            case OTHER -> "other";
        };
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}