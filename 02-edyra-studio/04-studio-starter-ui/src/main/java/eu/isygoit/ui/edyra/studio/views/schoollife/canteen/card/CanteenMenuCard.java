package eu.isygoit.ui.edyra.studio.views.schoollife.canteen.card;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioMoney;
import eu.isygoit.ui.edyra.studio.views.schoollife.canteen.CanteenMenusView;

import java.util.List;

public class CanteenMenuCard
        extends BaseCodeAssignableCard<CanteenMenusView, Void, CanteenMenuMinDto> {

    private final CanteenMenuMinDto menu;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public CanteenMenuCard(CanteenMenusView parentView, CanteenMenuMinDto menu) {
        super(parentView, null, menu);
        this.menu = menu;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        String title = menu.getTitle() != null ? menu.getTitle() : "—";
        left.add(buildTitleSpan(title, title));
        return left;
    }

    @Override
    protected String codeOf(CanteenMenuMinDto object) {
        return object.getCode();
    }

    @Override
    protected Span buildStatusTag() {
        return StudioEnumTag.ofLabel(
                I18n.t(menu.isPublished()
                        ? "canteen.menu.badge.published"
                        : "canteen.menu.badge.draft"),
                menu.isPublished() ? "PUBLISHED" : "DRAFT");
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("canteen.menu.details"));
        detailsBtn.addClickListener(e -> parentView.viewDetails(menu));

        Button editBtn = createEditButton(I18n.t("canteen.menu.edit"),
                () -> parentView.edit(menu));

        Button deleteBtn = createDeleteButton(I18n.t("canteen.menu.delete"),
                () -> parentView.delete(menu));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        if (menu.getMealDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("canteen.menu.field.date"),
                    menu.getMealDate().toString()));
        }
        bodyContainer.add(createIconRow(VaadinIcon.MONEY,
                I18n.t("canteen.menu.field.price"),
                StudioMoney.format(menu.getPrice())));
        if (menu.getCurrency() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CASH,
                    I18n.t("canteen.menu.field.currency"),
                    menu.getCurrency()));
        }
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value != null ? value : "");
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // No specific behaviour
    }
}