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
import eu.isygoit.dto.data.CanteenBillingEntryMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioMoney;
import eu.isygoit.ui.edyra.studio.views.schoollife.canteen.CanteenBillingView;

import java.util.List;

public class CanteenBillingCard
        extends BaseCodeAssignableCard<CanteenBillingView, Void, CanteenBillingEntryMinDto> {

    private final CanteenBillingEntryMinDto entry;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public CanteenBillingCard(CanteenBillingView parentView, CanteenBillingEntryMinDto entry) {
        super(parentView, null, entry);
        this.entry = entry;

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

        String student = entry.getStudentCode() != null ? entry.getStudentCode() : "—";
        left.add(buildTitleSpan(student, student));
        return left;
    }

    @Override
    protected String codeOf(CanteenBillingEntryMinDto object) {
        return object.getCode();
    }

    @Override
    protected Span buildStatusTag() {
        return entry.getType() != null
                ? StudioEnumTag.of(entry.getType(), "canteen.billing.type")
                : StudioEnumTag.ofLabel("-", "UNKNOWN");
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("canteen.billing.details"));
        detailsBtn.addClickListener(e -> parentView.viewDetails(entry));

        Button editBtn = createEditButton(I18n.t("canteen.billing.edit"),
                () -> parentView.edit(entry));

        Button deleteBtn = createDeleteButton(I18n.t("canteen.billing.delete"),
                () -> parentView.delete(entry));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        if (entry.getTransactionDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("canteen.billing.field.date"),
                    entry.getTransactionDate().toString()));
        }
        bodyContainer.add(createIconRow(VaadinIcon.MONEY,
                I18n.t("canteen.billing.field.amount"),
                StudioMoney.format(entry.getAmount())));
        if (entry.getReference() != null && !entry.getReference().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.FILE_TEXT,
                    I18n.t("canteen.billing.field.reference"),
                    entry.getReference()));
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