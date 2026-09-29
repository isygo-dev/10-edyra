package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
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
 * Hero row: circular profile photo + full name + gender chip + status chip +
 * code. Body: birth, nationality, phone, category, enrollment, levels,
 * classes, parents, medical flags.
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

    /* ══════════════════════════════════════════════════════════════
     * Hero
     * ══════════════════════════════════════════════════════════════ */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String nzOrNull(String s) {
        return s == null ? "" : s;
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions
     * ══════════════════════════════════════════════════════════════ */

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

    /* ══════════════════════════════════════════════════════════════
     * Body
     * ══════════════════════════════════════════════════════════════ */

    private static String levelsLabel(List<SchoolLevelDto> list) {
        if (list == null || list.isEmpty()) return "";
        return list.stream()
                .map(StudentCard::levelLabel)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(", "));
    }

    /* ══════════════════════════════════════════════════════════════
     * Chips
     * ══════════════════════════════════════════════════════════════ */

    private Span buildGenderChip() {
        if (student.getGender() == null) return new Span();
        String label = I18n.t("gender." + student.getGender().name());
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + student.getGender().name().toLowerCase());
        return chip;
    }

    private static String levelLabel(SchoolLevelDto level) {
        if (level == null) return null;
        String name = level.getName() != null ? level.getName() : "";
        String code = level.getCode() != null ? level.getCode() : "";
        if (name.isBlank() && code.isBlank()) return null;
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    /* ══════════════════════════════════════════════════════════════
     * Row helper
     * ══════════════════════════════════════════════════════════════ */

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

    /* ══════════════════════════════════════════════════════════════
     * Formatters
     * ══════════════════════════════════════════════════════════════ */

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
        if (sb.length() == 0) {
            // Fall back to write-side codes when nested refs are not populated
            if (link.getFather() != null) sb.append(link.getFather());
            if (link.getMother() != null) {
                if (sb.length() > 0) sb.append(" – ");
                sb.append(link.getMother());
            }
        }
        if (link.getPrimaryContact() != null
                && link.getPrimaryContact() != IEnumParentSelection.Types.NONE) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("[").append(I18n.t("parent.selection." + link.getPrimaryContact().name())).append("]");
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static String personLabel(eu.isygoit.dto.data.ParentMinDto p, String role) {
        if (p == null) return null;
        String name = (nzOrNull(p.getFirstName()) + " " + nzOrNull(p.getLastName())).trim();
        if (name.isBlank()) return null;
        return name + " (" + role + ")";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.setWidthFull();
        hero.addClassName("card__title-row");
        hero.getStyle().set("gap", "14px");

        Component avatar = buildAvatar();

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "4px");
        info.setWidthFull();

        String fullName = (nz(student.getFirstName()) + " " + nz(student.getLastName())).trim();
        if (student.getTitle() != null && !student.getTitle().isBlank()) {
            fullName = student.getTitle() + " " + fullName;
        }

        HorizontalLayout nameRow = new HorizontalLayout();
        nameRow.setAlignItems(FlexComponent.Alignment.CENTER);
        nameRow.setSpacing(true);
        nameRow.getStyle().set("gap", "8px");

        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");
        nameRow.add(nameSpan, buildGenderChip(), buildStatusChip(student.getStatus()));

        HorizontalLayout subRow = new HorizontalLayout();
        subRow.setAlignItems(FlexComponent.Alignment.CENTER);
        subRow.setSpacing(true);
        subRow.getStyle().set("gap", "10px");

        if (student.getCode() != null && !student.getCode().isBlank()) {
            Span codeChip = new Span(student.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            codeChip.getElement().setAttribute("title", I18n.t("student.card.code"));
            subRow.add(codeChip);
        }

        if (student.getEmail() != null && !student.getEmail().isBlank()) {
            Span email = new Span(student.getEmail());
            email.getStyle()
                    .set("font-size", "12px")
                    .set("color", "var(--lumo-secondary-text-color)");
            subRow.add(email);
        }

        info.add(nameRow, subRow);

        hero.add(avatar, info);
        hero.expand(info);
        return hero;
    }

    private Component buildAvatar() {
        Div wrap = new Div();
        wrap.getStyle()
                .set("width", "72px")
                .set("height", "72px")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.06)");

        String path = student.getImagePath();
        if (path != null && !path.isBlank()) {
            Image img = new Image(path, "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.getStyle().set("object-fit", "cover");
            wrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER.create();
            icon.setSize("34px");
            icon.getStyle().set("color", "var(--lumo-contrast-40pct)");
            wrap.add(icon);
        }
        return wrap;
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        if (student.getBirthDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("student.card.birth.date"),
                    student.getBirthDate().format(DATE_FMT)));
        }
        if (student.getNationality() != null && !student.getNationality().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.FLAG,
                    I18n.t("student.card.nationality"), student.getNationality()));
        }
        if (student.getPhone() != null && !student.getPhone().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("student.card.phone"), student.getPhone()));
        }
        if (student.getStudentCategory() != null && !student.getStudentCategory().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.ARCHIVE,
                    I18n.t("student.card.category"), student.getStudentCategory()));
        }
        if (student.getEnrollmentDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.DATE_INPUT,
                    I18n.t("student.card.enrollment.date"),
                    student.getEnrollmentDate().format(DATE_FMT)));
        }
        if (student.getAdmissionNumber() != null && !student.getAdmissionNumber().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.TAG,
                    I18n.t("student.card.admission.number"), student.getAdmissionNumber()));
        }
        if (student.getRegistrationNumber() != null && !student.getRegistrationNumber().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.TAG,
                    I18n.t("student.card.registration.number"), student.getRegistrationNumber()));
        }

        String levels = levelsLabel(student.getLevels());
        if (!levels.isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.LEVEL_UP,
                    I18n.t("student.card.levels"), levels));
        }
        String classes = classesLabel(student.getClasses());
        if (!classes.isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.GRID,
                    I18n.t("student.card.classes"), classes));
        }
        String parents = parentsLabel(student.getParents());
        if (!parents.isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.USER_HEART,
                    I18n.t("student.card.parents"), parents));
        }
        if (student.getBloodType() != null && !student.getBloodType().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.DROP,
                    I18n.t("student.card.blood.type"), student.getBloodType()));
        }
        if (student.getAllergies() != null && !student.getAllergies().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.WARNING,
                    I18n.t("student.card.allergies"), student.getAllergies()));
        }
        if (Boolean.TRUE.equals(student.getHasSpecialNeeds())) {
            bodyContainer.add(createIconRow(VaadinIcon.INFO_CIRCLE,
                    I18n.t("student.card.special.needs"), I18n.t("student.card.yes")));
        }
        if (Boolean.TRUE.equals(student.getHasScholarship())) {
            bodyContainer.add(createIconRow(VaadinIcon.STAR,
                    I18n.t("student.card.scholarship"), nz(student.getScholarshipReference())));
        }
    }

    private Span buildStatusChip(IEnumStudentStatus.Types status) {
        String statusName = status != null ? status.name() : "UNKNOWN";
        String statusLabel = status == null ? "-" : I18n.t("student.status." + status.name());
        return buildStatusChip(statusLabel, statusName);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}