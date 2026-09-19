package eu.isygoit.ui.edyra.pilot.views.academic.student;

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
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Card view for a single {@link StudentDto}.
 * <p>
 * Renders the identity header (name + gender + status chips), a compact
 * summary body (identity, contact, academic, parents, medical), and the
 * standard action buttons (details / edit / delete).
 */
public class StudentCard extends BaseCard<StudentView, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StudentDto student;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StudentCard(StudentView parentView, StudentDto student, Runnable onRefresh) {
        super(parentView, null);
        this.student = student;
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
     * Header — name + gender chip + status chip
     * ================================================================== */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ==================================================================
     * Action buttons
     * ================================================================== */

    private static String levelsLabel(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "";
        return list.stream()
                .map(StudentCard::levelLabel)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(", "));
    }

    /* ==================================================================
     * Body rows
     * ================================================================== */

    private static String levelLabel(SchoolLevelDto level) {
        if (level == null) return null;
        String name = level.getName() != null ? level.getName() : "";
        String code = level.getCode() != null ? level.getCode() : "";
        if (name.isBlank() && code.isBlank()) return null;
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    /* ==================================================================
     * Chips
     * ================================================================== */

    private static String classesLabel(List<SchoolClassDto> list) {
        if (list == null || list.isEmpty()) return "";
        return list.stream()
                .map(c -> c == null ? null : nzOrNull(c.getName()))
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String parentsLabel(List<StudentParentLinkDto> links) {
        if (links == null || links.isEmpty()) return "";
        return links.stream()
                .map(StudentCard::familyLabel)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" | "));
    }

    /**
     * Compact family label for the card, e.g.
     * {@code "M. Mohamed Trabelsi (père) – Mme Leila Trabelsi (mère)"}.
     * The per-concern flags ({@code primaryContact}, etc.) are intentionally
     * left to the details dialog to keep the card readable.
     */
    private static String familyLabel(StudentParentLinkDto link) {
        if (link == null) return null;
        StringBuilder sb = new StringBuilder();
        String father = personLabel(link.getFatherRef(), I18n.t("student.parent.role.father"));
        String mother = personLabel(link.getMotherRef(), I18n.t("student.parent.role.mother"));
        if (father != null) sb.append(father);
        if (mother != null) {
            if (sb.length() > 0) sb.append(" – ");
            sb.append(mother);
        }
        if (link.getPrimaryContact() != null
                && link.getPrimaryContact() != IEnumParentSelection.Types.NONE) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("[").append(I18n.t("student.parent.primary." + link.getPrimaryContact().name())).append("]");
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    /* ==================================================================
     * Row helper
     * ================================================================== */

    private static String personLabel(eu.isygoit.dto.data.ParentMinDto p, String role) {
        if (p == null) return null;
        String name = (nzOrNull(p.getFirstName()) + " " + nzOrNull(p.getLastName())).trim();
        if (name.isBlank()) return null;
        return name + " (" + role + ")";
    }

    /* ==================================================================
     * Formatters
     * ================================================================== */

    private static String nzOrNull(String s) {
        return s == null ? "" : s; }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        String fullName = (nz(student.getFirstName()) + " " + nz(student.getLastName())).trim();
        Span titleSpan = buildTitleSpan(fullName, fullName);
        titleSpan.addClassName("card__title");

        Span genderChip = buildGenderChip();
        Span statusChip = buildStatusChip(student.getStatus());

        left.add(titleSpan, genderChip, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("student.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(student));

        Button editBtn = createEditButton(I18n.t("student.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(student));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("student.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteStudent(student));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        /* ── Identity ─────────────────────────────────────────────── */
        bodyContainer.add(createIconRow(VaadinIcon.CODE, I18n.t("student.card.code"),
                nz(student.getCode())));

        if (student.getBirthDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("student.card.birth.date"),
                    student.getBirthDate().format(DATE_FMT)));
        }

        if (student.getNationality() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.FLAG, I18n.t("student.card.nationality"),
                    nz(student.getNationality())));
        }

        /* ── Contact ──────────────────────────────────────────────── */
        bodyContainer.add(createIconRow(VaadinIcon.ENVELOPE, I18n.t("student.card.email"),
                nz(student.getEmail())));
        bodyContainer.add(createIconRow(VaadinIcon.PHONE, I18n.t("student.card.phone"),
                nz(student.getPhone())));

        /* ── Academic ─────────────────────────────────────────────── */
        if (student.getStudentCategory() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.ARCHIVE, I18n.t("student.card.category"),
                    nz(student.getStudentCategory())));
        }

        if (student.getEnrollmentDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.DATE_INPUT, I18n.t("student.card.enrollment.date"),
                    student.getEnrollmentDate().format(DATE_FMT)));
        }

        String levels = levelsLabel(student.getLevels());
        if (!levels.isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.LEVEL_UP, I18n.t("student.card.levels"), levels));
        }

        String classes = classesLabel(student.getClasses());
        if (!classes.isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.GRID, I18n.t("student.card.classes"), classes));
        }

        /* ── Parents ──────────────────────────────────────────────── */
        String parents = parentsLabel(student.getParents());
        if (!parents.isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.USER_HEART, I18n.t("student.card.parents"), parents));
        }

        /* ── Medical (only when relevant) ─────────────────────────── */
        if (student.getBloodType() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.DROP, I18n.t("student.card.blood.type"),
                    nz(student.getBloodType())));
        }
        if (student.getAllergies() != null && !student.getAllergies().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.WARNING, I18n.t("student.card.allergies"),
                    student.getAllergies()));
        }

        /* ── Flags (only when set) ────────────────────────────────── */
        if (Boolean.TRUE.equals(student.getHasSpecialNeeds())) {
            bodyContainer.add(createIconRow(VaadinIcon.INFO_CIRCLE, I18n.t("student.card.special.needs"),
                    I18n.t("student.card.yes")));
        }
        if (Boolean.TRUE.equals(student.getHasScholarship())) {
            bodyContainer.add(createIconRow(VaadinIcon.STAR, I18n.t("student.card.scholarship"),
                    nz(student.getScholarshipReference())));
        }
    }

    private Span buildGenderChip() {
        if (student.getGender() == null) return new Span();
        String label = I18n.t("gender." + student.getGender().name());
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + student.getGender().name().toLowerCase());
        return chip;
    }

    private Span buildStatusChip(IEnumStudentStatus.Types status) {
        String label = status == null ? "-" : I18n.t("student.status." + status.name());
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + statusCss(status));
        return chip;
    }

    /**
     * Exhaustive CSS mapping for every {@link IEnumStudentStatus.Types} value.
     */
    private String statusCss(IEnumStudentStatus.Types status) {
        if (status == null) return "other";
        return switch (status) {
            case APPLICANT -> "applicant";
            case PRE_ENROLLED -> "pre-enrolled";
            case ACTIVE -> "active";
            case PROBATIONARY -> "probationary";
            case ON_LEAVE -> "on-leave";
            case MEDICAL_LEAVE -> "medical-leave";
            case EXCHANGE -> "exchange";
            case SUSPENDED -> "suspended";
            case GRADUATED -> "graduated";
            case TRANSFERRED -> "transferred";
            case WITHDRAWN -> "withdrawn";
            case DROPPED_OUT -> "dropped-out";
            case EXPELLED -> "expelled";
            case OTHER -> "other";
        };
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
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

        Span valueSpan = new Span(value == null || value.isBlank() ? "-" : value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}