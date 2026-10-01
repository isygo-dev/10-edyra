package eu.isygoit.ui.edyra.pilot.views.strategic.staff;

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
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

/**
 * Card view for a single {@link StaffMinDto}.
 * <p>
 * Hero row (top → bottom): circular profile photo + full name + role chip +
 * status chip + code. Then a compact summary body and the standard
 * details / edit / delete actions.
 */
public class StaffCard extends BaseCard<StaffView, Void> {

    private final StaffMinDto staff;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public StaffCard(StaffView parentView, StaffMinDto staff, Runnable onRefresh) {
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
     * Header — circular avatar + name + chips + code
     * ================================================================== */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ==================================================================
     * Actions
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

    /* ==================================================================
     * Body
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

        String fullName = (nz(staff.getFirstName()) + " " + nz(staff.getLastName())).trim();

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

        Span codeChip = new Span(nz(staff.getCode()));
        codeChip.addClassName("status-chip");
        codeChip.addClassName("status-chip--neutral");
        codeChip.getElement().setAttribute("title", I18n.t("staff.field.code"));
        subRow.add(codeChip);

        info.add(nameRow, subRow);

        hero.add(avatar, info);
        hero.expand(info);
        return hero;
    }

    /* ==================================================================
     * Chips
     * ================================================================== */

    private Span buildActiveChip() {
        IEnumEnabledBinaryStatus.Types active = Boolean.TRUE.equals(staff.getStatus()) ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED;
        String label = active == IEnumEnabledBinaryStatus.Types.ENABLED ? I18n.t("common.active") : I18n.t("common.inactive");
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(IEnumEnabledBinaryStatus.Types.ENABLED.equals(active) ? "status-chip--success" : "status-chip--contrast");
        return chip;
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

        String path = staff.getImagePath();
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

        if (staff.getEmail() != null && !staff.getEmail().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.ENVELOPE,
                    I18n.t("staff.field.email"), nz(staff.getEmail())));
        }
        if (staff.getPhone() != null && !staff.getPhone().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.PHONE,
                    I18n.t("staff.field.phone"), nz(staff.getPhone())));
        }
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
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

    private Span buildStatusChip(IEnumStaffStatus.Types status) {
        String statusKey = status != null ? status.name() : "UNKNOWN";
        String statusLabel = status == null ? "-" : I18n.t("staff.status." + status.name());
        return buildStatusChip(statusLabel, statusKey);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}