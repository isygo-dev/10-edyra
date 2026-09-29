package eu.isygoit.ui.edyra.pilot.views.academic.parent;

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
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Card view for a single {@link ParentDto}.
 * <p>
 * Hero row: circular profile photo + full name (with title) + gender chip +
 * code + occupation. Body: contact, personal info, professional info,
 * preferences. Actions: details / edit / delete.
 */
public class ParentCard extends BaseCard<ParentView, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ParentDto parent;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public ParentCard(ParentView parentView, ParentDto parent, Runnable onRefresh) {
        super(parentView, null);
        this.parent = parent;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ==================================================================
     * Hero — photo + name + gender chip + code
     * ================================================================== */

    @Override
    protected String cardCssClassName() {
        return "card";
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

        String fullName = (nz(parent.getFirstName()) + " " + nz(parent.getLastName())).trim();
        if (parent.getTitle() != null && !parent.getTitle().isBlank()) {
            fullName = parent.getTitle() + " " + fullName;
        }

        HorizontalLayout nameRow = new HorizontalLayout();
        nameRow.setAlignItems(FlexComponent.Alignment.CENTER);
        nameRow.setSpacing(true);
        nameRow.getStyle().set("gap", "8px");

        Span nameSpan = buildTitleSpan(fullName, fullName);
        nameSpan.addClassName("card__title");
        nameRow.add(nameSpan, buildGenderChip());

        HorizontalLayout subRow = new HorizontalLayout();
        subRow.setAlignItems(FlexComponent.Alignment.CENTER);
        subRow.setSpacing(true);
        subRow.getStyle().set("gap", "10px");

        if (parent.getCode() != null && !parent.getCode().isBlank()) {
            Span codeChip = new Span(parent.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            codeChip.getElement().setAttribute("title", I18n.t("parent.card.code"));
            subRow.add(codeChip);
        }

        if (parent.getOccupation() != null && !parent.getOccupation().isBlank()) {
            Span job = new Span(parent.getOccupation());
            job.getStyle()
                    .set("font-size", "12px")
                    .set("color", "var(--lumo-secondary-text-color)");
            subRow.add(job);
        }

        info.add(nameRow, subRow);

        hero.add(avatar, info);
        hero.expand(info);
        return hero;
    }

    /* ==================================================================
     * Actions
     * ================================================================== */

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

        String path = parent.getImagePath();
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

    /* ==================================================================
     * Body — only real ParentDto fields
     * ================================================================== */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("parent.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(parent));

        Button editBtn = createEditButton(I18n.t("parent.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(parent));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("parent.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteParent(parent));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    /* ==================================================================
     * Row helper
     * ================================================================== */

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        if (parent.getEmail() != null && !parent.getEmail().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.ENVELOPE,
                    I18n.t("parent.card.email"), parent.getEmail()));
        }
        if (parent.getPhone() != null && !parent.getPhone().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("parent.card.phone"), parent.getPhone()));
        }
        if (parent.getPhoneAlt() != null && !parent.getPhoneAlt().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("parent.card.phone.alt"), parent.getPhoneAlt()));
        }
        if (parent.getBirthDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("parent.card.birth.date"),
                    parent.getBirthDate().format(DATE_FMT)));
        }
        if (parent.getNationality() != null && !parent.getNationality().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.FLAG,
                    I18n.t("parent.card.nationality"), parent.getNationality()));
        }
        if (parent.getCity() != null && !parent.getCity().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.MAP_MARKER,
                    I18n.t("parent.card.city"), parent.getCity()));
        }
        if (parent.getEmployer() != null && !parent.getEmployer().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.BUILDING,
                    I18n.t("parent.card.employer"), parent.getEmployer()));
        }
        if (parent.getPreferredLanguage() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.GLOBE,
                    I18n.t("parent.card.preferred.language"),
                    I18n.t("language." + parent.getPreferredLanguage().name())));
        }
    }

    /* ==================================================================
     * Chips
     * ================================================================== */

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

    private Span buildGenderChip() {
        if (parent.getGender() == null) return new Span();
        String label = I18n.t("gender." + parent.getGender().name());
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--" + parent.getGender().name().toLowerCase());
        return chip;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}