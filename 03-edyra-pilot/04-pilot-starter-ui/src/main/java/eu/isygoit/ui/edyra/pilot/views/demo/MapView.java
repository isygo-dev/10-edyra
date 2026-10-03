package eu.isygoit.ui.edyra.pilot.views.demo;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.common.component.map.LeafletMap;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;

@PageTitle("Leaflet map demo")
@Route(value = "edyra-pilot/map-demo", layout = EdyraPilotMainLayout.class)
public class MapView extends VerticalLayout {

    public MapView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("OpenStreetMap demo"),
                new Span("Free interactive map powered by Leaflet and OpenStreetMap."));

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
