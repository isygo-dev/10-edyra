package eu.isygoit.ui.edyra.pilot.views.schoollife.canteen;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;

@RouteScope
@Route(value = "edyra-pilot/canteen", layout = EdyraPilotMainLayout.class)
@PermitAll
public class CanteenOverviewView extends VerticalLayout {

    public CanteenOverviewView() {
        setSizeFull();
        addClassName("school-life-view");
        addClassName("canteen-overview-view");

        add(new com.vaadin.flow.component.html.H2(I18n.t("canteen.overview.title")));
        add(new com.vaadin.flow.component.html.Paragraph(I18n.t("canteen.overview.subtitle")));

        Button menus = navigationButton(VaadinIcon.CUTLERY, "canteen.overview.menus",
                "edyra-pilot/canteen/menus");
        Button reservations = navigationButton(VaadinIcon.CALENDAR_CLOCK, "canteen.overview.reservations",
                "edyra-pilot/canteen/reservations");
        Button billing = navigationButton(VaadinIcon.MONEY, "canteen.overview.billing",
                "edyra-pilot/canteen/billing");
        HorizontalLayout actions = new HorizontalLayout(menus, reservations, billing);
        add(actions);
    }

    private Button navigationButton(VaadinIcon icon, String labelKey, String route) {
        Button button = new Button(I18n.t(labelKey), icon.create());
        button.addClickListener(event -> getUI().ifPresent(ui -> ui.navigate(route)));
        return button;
    }
}
