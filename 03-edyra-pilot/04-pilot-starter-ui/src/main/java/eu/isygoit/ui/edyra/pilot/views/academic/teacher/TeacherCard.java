package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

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
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

/**
 * Card view for a single {@link TeacherMinDto}.
 * <p>
 * Hero row: circular avatar (from the linked staff's image when available),
 * full name + status chip + code chip. Body: email, phone, specialization,
 * linked staff info.
 */
public class TeacherCard extends BaseCard<TeacherView, Void> {

    private final TeacherMinDto teacher;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public TeacherCard(TeacherView parentView, TeacherMinDto teacher, Runnable onRefresh) {
        super(parentView, null);
        this.teacher = teacher;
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
     * Hero
     * ================================================================== */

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

        String fullName = teacher.getFullName() != null ? teacher.getFullName() : "";
        if (fullName.isBlank() && teacher.getStaffRef() != null) {
            fullName = (nz(teacher.getStaffRef().getFirstName()) + " "
                    + nz(teacher.getStaffRef().getLastName())).trim();
        }

        HorizontalLayout nameRow = new HorizontalLayout();
        nameRow.setAlignItems(FlexComponent.Alignment.CENTER);
        nameRow.setSpacing(true);
        nameRow.getStyle().set("gap", "8px");

        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");
        nameRow.add(nameSpan, buildStatusChip());

        HorizontalLayout subRow = new HorizontalLayout();
        subRow.setAlignItems(FlexComponent.Alignment.CENTER);
        subRow.setSpacing(true);
        subRow.getStyle().set("gap", "10px");

        if (teacher.getCode() != null && !teacher.getCode().isBlank()) {
            Span codeChip = new Span(teacher.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            codeChip.getElement().setAttribute("title", I18n.t("teacher.field.code"));
            subRow.add(codeChip);
        }

        if (teacher.getStaffRef() != null && !teacher.getStaffRef().getFullName().isBlank()) {
            Span staffChip = new Span(I18n.t("teacher.card.staff") + " " + teacher.getStaffRef().getFullName());
            staffChip.addClassName("status-chip");
            staffChip.addClassName("status-chip--info");
            staffChip.getElement().setAttribute("title", I18n.t("teacher.field.staff"));
            subRow.add(staffChip);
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

        // Prefer the linked staff's image
        String path = null;
        StaffMinDto staffRef = teacher.getStaffRef();
        if (staffRef != null && staffRef.getImagePath() != null && !staffRef.getImagePath().isBlank()) {
            path = staffRef.getImagePath();
        }

        if (path != null && !path.isBlank()) {
            Image img = new Image(path, "");
            img.setWidth("100%");
            img.setHeight("100%");
            img.getStyle().set("object-fit", "cover");
            wrap.add(img);
        } else {
            Icon icon = VaadinIcon.USER_STAR.create();
            icon.setSize("34px");
            icon.getStyle().set("color", "var(--lumo-contrast-40pct)");
            wrap.add(icon);
        }
        return wrap;
    }

    /* ==================================================================
     * Actions
     * ================================================================== */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("teacher.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(teacher));

        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(teacher));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("teacher.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteTeacher(teacher));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    /* ==================================================================
     * Body
     * ================================================================== */

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        if (teacher.getEmail() != null && !teacher.getEmail().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.ENVELOPE,
                    I18n.t("teacher.card.email"), teacher.getEmail()));
        }
        if (teacher.getPhone() != null && !teacher.getPhone().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("teacher.card.phone"), teacher.getPhone()));
        }

        // Teacher-specific fields available on TeacherDto only — but shown when present
        if (teacher instanceof eu.isygoit.dto.data.TeacherDto full) {
            if (full.getSpecialization() != null && !full.getSpecialization().isBlank()) {
                bodyContainer.add(createIconRow(VaadinIcon.SPECIALIST,
                        I18n.t("teacher.card.specialization"), full.getSpecialization()));
            }
            if (full.getQualifications() != null && !full.getQualifications().isEmpty()) {
                bodyContainer.add(createIconRow(VaadinIcon.TASKS,
                        I18n.t("teacher.card.qualifications"),
                        String.join(", ", full.getQualifications())));
            }
            if (full.getHireDate() != null) {
                bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                        I18n.t("teacher.card.hire.date"),
                        full.getHireDate().toLocalDate().toString()));
            }
        }

        // Linked staff role chip info
        StaffMinDto staffRef = teacher.getStaffRef();
        if (staffRef != null) {
            String staffName = (nz(staffRef.getFirstName()) + " " + nz(staffRef.getLastName())).trim();
            if (!staffName.isBlank()) {
                bodyContainer.add(createIconRow(VaadinIcon.USER,
                        I18n.t("teacher.card.staff.name"), staffName));
            }
        }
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

    private Span buildStatusChip() {
        IEnumTeacherStatus.Types status = teacher.getStatus();
        String key = status != null ? status.name() : "UNKNOWN";
        String label = status != null
                ? I18n.t("teacher.status." + status.name().toLowerCase())
                : "-";
        return buildStatusChip(label, key);
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "" : s;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}