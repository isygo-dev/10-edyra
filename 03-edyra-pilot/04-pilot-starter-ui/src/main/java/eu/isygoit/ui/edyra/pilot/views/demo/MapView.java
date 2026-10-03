package eu.isygoit.ui.edyra.pilot.views.demo;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.map.LeafletMap;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;

@Route(value = "edyra-pilot/map-demo", layout = EdyraPilotMainLayout.class)
public class MapView extends VerticalLayout implements HasDynamicTitle {

    @Override
    public String getPageTitle() {
        return I18n.t("demo.map.page.title");
    }

    public MapView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2(I18n.t("demo.map.title")),
                new Span(I18n.t("demo.map.description")));

        LeafletMap map = new LeafletMap();
        map.setWidthFull();
        map.setHeight("600px");
        map.setCenter(44.8378, -0.5792);
        map.setZoom(12);
        map.addMarker(44.8378, -0.5792,
                "<strong>EDYRA Pilot</strong><br>Bordeaux, France");
        add(map);
        expand(map);
    }
}
