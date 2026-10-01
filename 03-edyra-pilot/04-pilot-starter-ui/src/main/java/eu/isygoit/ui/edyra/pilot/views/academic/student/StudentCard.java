package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard.ChipColor;
import eu.isygoit.ui.common.card.BaseStatusCard;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link StudentMinDto}.
 *
 * <p>Layout:
 * <ul>
 *   <li><b>Header</b> — avatar + (full name over email), all on the
 *       <b>same line</b>, vertically centered as one unit.</li>
 *   <li><b>Body</b>   — gender tag, then icon rows for phone,
 *                       admission number, registration number.</li>
 *   <li><b>Footer</b> — status tag on the left, action buttons on the right.</li>
 * </ul>
 *
 * <p>Fields of {@link StudentMinDto} represented:
 * <pre>
 *   title               -> prefix of full name in the header
 *   gender              -> tag (info)
 *   admissionNumber     -> icon row (CLIPBOARD_CHECK)
 *   registrationNumber  -> icon row (FILE_TEXT_O)
 *   status              -> footer tag (left-aligned)
 *   firstName           -> part of full name
 *   lastName            -> part of full name
 *   email               -> under the full name in the header
 *   phone               -> icon row (PHONE)
 *   imagePath           -> avatar
 * </pre>
 */
public class StudentCard extends BaseStatusCard<StudentView, Void> {

    private final StudentMinDto student;
    private final Runnable onRefresh;

    public StudentCard(StudentView parentView, StudentMinDto student, Runnable onRefresh) {
        super(parentView, null);
        this.student = student;
        this.onRefresh = onRefresh;
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /* ══════════════════════════════════════════════════════════════
     * Header — avatar + (full name over email), all on the SAME line,
     *          vertically centered as a single unit
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildTitle() {
        HorizontalLayout hero = new HorizontalLayout();
        hero.setAlignItems(FlexComponent.Alignment.CENTER);
        hero.setSpacing(true);
        hero.setWidthFull();
        hero.addClassName("card__title-row");
        hero.getStyle().set("gap", "14px");
        hero.getStyle().set("flex-wrap", "nowrap");

        Component avatar = buildAvatar();
        Component info   = buildNameAndEmailBlock();

        hero.add(avatar, info);
        hero.expand(info);
        return hero;
    }

    /** Vertical block: full name on top, email underneath — treated as one flex item. */
    private Component buildNameAndEmailBlock() {
        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.setWidthFull();
        info.getStyle().set("gap", "4px");
        info.getStyle().set("min-width", "0");

        // Full name (title + firstName + lastName)
        String fullName = buildFullName();
        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");
        nameSpan.getStyle().set("line-height", "1.2");
        nameSpan.getStyle().set("white-space", "normal");
        info.add(nameSpan);

        // Email
        if (StringUtils.hasText(student.getEmail())) {
            Span email = new Span(student.getEmail());
            email.addClassName(LumoUtility.FontSize.XSMALL);
            email.addClassName(LumoUtility.TextColor.SECONDARY);
            email.getStyle().set("word-break", "break-all");
            info.add(email);
        }
        return info;
    }

    /** {@code title + firstName + lastName} — title is optional. */
    private String buildFullName() {
        String base = (nz(student.getFirstName()) + " " + nz(student.getLastName())).trim();
        return StringUtils.hasText(student.getTitle())
                ? student.getTitle().trim() + " " + base
                : base;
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
                .set("align-self", "center")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.06)");

        String path = student.getImagePath();
        if (StringUtils.hasText(path)) {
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

    /* ══════════════════════════════════════════════════════════════
     * Body — gender tag then icon rows (code & id removed)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        // 1. Tags row: gender only
        HorizontalLayout tags = buildTagsRow();
        if (tags != null) {
            add(tags);
        }

        // 2. Phone
        if (StringUtils.hasText(student.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("student.card.phone"), student.getPhone()));
        }

        // 3. Admission number
        if (StringUtils.hasText(student.getAdmissionNumber())) {
            add(createIconRow(VaadinIcon.CLIPBOARD_CHECK,
                    I18n.t("student.card.admissionNumber"), student.getAdmissionNumber()));
        }

        // 4. Registration number
        if (StringUtils.hasText(student.getRegistrationNumber())) {
            add(createIconRow(VaadinIcon.FILE_TEXT_O,
                    I18n.t("student.card.registrationNumber"), student.getRegistrationNumber()));
        }
    }

    /** Row of tags — currently only the gender tag (info). */
    private HorizontalLayout buildTagsRow() {
        if (student.getGender() == null) {
            return null;
        }
        HorizontalLayout row = new HorizontalLayout();
        row.setSpacing(true);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassName("card__tags-row");

        String key = "student.gender." + student.getGender().name().toLowerCase();
        Span gender = buildStatusChip(I18n.t(key), ChipColor.INFO);
        gender.getElement().setAttribute("title", I18n.t("student.card.gender"));
        row.add(gender);
        return row;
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

        Span valueSpan = new Span(nz(value));
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");
        valueSpan.getStyle().set("word-break", "break-word");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    /* ══════════════════════════════════════════════════════════════
     * Footer status tag — left side; actions right side (BaseStatusCard)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Span buildStatusTag() {
        IEnumStudentStatus.Types status = student.getStatus();
        if (status == null) {
            return null;
        }
        String name  = status.name();
        String label = I18n.t("student.status." + name.toLowerCase());
        Span chip = buildStatusChip(label, ChipColor.fromStatus(name));
        chip.getElement().setAttribute("title", label);
        return chip;
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createDetailsButton(I18n.t("student.card.view.tooltip"),
                () -> parentView.openDetailsDialog(student));

        Button editBtn = createEditButton(I18n.t("student.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(student));

        Button deleteBtn = createDeleteButton(I18n.t("student.card.delete.tooltip"),
                () -> parentView.deleteStudent(student));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}