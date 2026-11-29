package eu.isygoit.ui.edyra.studio.views.schoollife.canteen;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.ui.common.view.ViewTitleUtils;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.schoollife.SchoolLifeViewSupport;
import jakarta.annotation.security.PermitAll;

@SpringComponent
@RouteScope
@Route(value = "edyra-studio/canteen", layout = EdyraStudioMainLayout.class)
@PermitAll
public class CanteenOverviewView extends VerticalLayout implements HasDynamicTitle {

    public CanteenOverviewView() {
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-life-view");
        addClassName("canteen-overview-view");

        Button menus = navigationButton(VaadinIcon.CUTLERY, "canteen.overview.menus",
                "edyra-studio/canteen/menus");
        Button reservations = navigationButton(VaadinIcon.CALENDAR_CLOCK, "canteen.overview.reservations",
                "edyra-studio/canteen/reservations");
        Button billing = navigationButton(VaadinIcon.MONEY, "canteen.overview.billing",
                "edyra-studio/canteen/billing");

        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");
        panel.add(SchoolLifeViewSupport.toolbar(null, menus, reservations, billing));

        add(SchoolLifeViewSupport.header("canteen.overview.title", "canteen.overview.subtitle"), panel);
    }

    @Override
    public String getPageTitle() {
        return ViewTitleUtils.humanize(getClass());
    }

    private Button navigationButton(VaadinIcon icon, String labelKey, String route) {
        return SchoolLifeViewSupport.toolbarAction(labelKey, icon,
                () -> getUI().ifPresent(ui -> ui.navigate(route)));
    }
}
