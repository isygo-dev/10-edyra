package eu.isygoit.ui.edyra.pilot.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.card.BusinessCodeBadge;

import java.util.List;

public class SchoolSiteCard extends BaseCard<SchoolSitesView, Void> {

    private final SchoolSiteMinDto site;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolSiteCard(SchoolSitesView parentView, SchoolSiteMinDto site) {
        super(parentView, null);
        this.site = site;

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
        Span title = buildTitleSpan(site.getName() == null || site.getName().isBlank()
                ? "-" : site.getName(), site.getName());
        return title;
    }

    @Override
    protected List<Button> buildActionButtons() {
        return List.of(createEditButton(I18n.t("school.site.edit"),
                () -> parentView.openUpdateDialog(site)));
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        bodyContainer.add(createIconRow(VaadinIcon.CLOCK, I18n.t("school.site.column.timezone"),
                site.getTimeZone()));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String rawValue) {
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

        Span value = new Span(rawValue == null || rawValue.isBlank()
                ? I18n.t("room.utilization.unavailable") : rawValue);
        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");
        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        BusinessCodeBadge.prependIfPresent(headerLeft, site.getCode());
    }
}
