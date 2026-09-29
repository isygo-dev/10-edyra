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
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

/**
 * Card view for a single {@link StudentMinDto}.
 */
public class StudentCard extends BaseCard<StudentView, Void> {

    private final StudentMinDto student;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StudentCard(StudentView parentView, StudentMinDto student, Runnable onRefresh) {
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
        HorizontalLayout nameRow = new HorizontalLayout();
        nameRow.setAlignItems(FlexComponent.Alignment.CENTER);
        nameRow.setSpacing(true);
        nameRow.getStyle().set("gap", "8px");

        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");
        nameRow.add(nameSpan, buildActiveChip());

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
        if (student.getPhone() != null && !student.getPhone().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("student.card.phone"), student.getPhone()));
        }
        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("student.card.code"), nz(student.getCode())));
    }

    private Span buildActiveChip() {
        boolean active = Boolean.TRUE.equals(student.getActive());
        return buildStatusChip(active ? I18n.t("common.active") : I18n.t("common.inactive"),
                active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}