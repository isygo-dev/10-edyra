package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.map.LeafletMap;
import org.springframework.web.util.HtmlUtils;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class EdyraPilotGeographicStats extends VerticalLayout {

    private final DashboardStatsMockService dashboardStatsService;
    private final Div mapContainer = new Div();
    private final Div locationList = new Div();
    private final Span summary = new Span();

    public EdyraPilotGeographicStats(DashboardStatsMockService dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        EdyraPilotDashboardStyles.applySurface(this);

        HorizontalLayout heading = new HorizontalLayout();
        heading.setWidthFull();
        heading.setAlignItems(FlexComponent.Alignment.CENTER);
        heading.setSpacing(true);

        var pin = VaadinIcon.MAP_MARKER.create();
        pin.addClassName("edyra-dashboard-geographic-stats-pin-b82692d");
        H4 title = new H4(I18n.t("edyra.pilot.dashboard.locations.title"));
        title.addClassName("edyra-dashboard-geographic-stats-title-af92f08");
        heading.add(pin, title);

        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.locations.subtitle"));
        subtitle.addClassName("edyra-dashboard-geographic-stats-subtitle-7f1c457");
        summary.addClassName("edyra-dashboard-geographic-stats-summary-a2c2539");

        mapContainer.setWidthFull();
        mapContainer.setHeight("320px");
        mapContainer.addClassName("edyra-dashboard-location-map");
        locationList.addClassName("edyra-dashboard-location-list");
        add(heading, subtitle, summary, mapContainer, locationList);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getGeographicStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        render(stats);
    }

    private void render(DashboardStatsDto stats) {
        List<DashboardStatsDto.StudentLocationCount> locations = stats.getStudentLocationBreakdown();
        locationList.removeAll();
        mapContainer.removeAll();
        List<DashboardStatsDto.StudentLocationCount> mappableLocations = locations.stream()
                .filter(location -> location.getLatitude() != null && location.getLongitude() != null)
                .toList();
        if (mappableLocations.isEmpty()) {
            Span mapEmpty = new Span(I18n.t(locations.isEmpty()
                    ? "edyra.pilot.dashboard.locations.empty"
                    : "edyra.pilot.dashboard.locations.map.unmapped"));
            mapEmpty.addClassName("edyra-dashboard-geographic-stats-map-empty-5018f25");
            mapContainer.add(mapEmpty);
        } else {
            LeafletMap map = new LeafletMap();
            map.setSizeFull();
            double latitude = mappableLocations.stream()
                    .mapToDouble(DashboardStatsDto.StudentLocationCount::getLatitude).average().orElseThrow();
            double longitude = mappableLocations.stream()
                    .mapToDouble(DashboardStatsDto.StudentLocationCount::getLongitude).average().orElseThrow();
            map.setCenter(latitude, longitude);
            map.setZoom(mappableLocations.size() > 1 ? 12 : 14);
            mappableLocations.forEach(location -> map.addMarker(
                    location.getLatitude(), location.getLongitude(), popupHtml(location)));
            mapContainer.add(map);
        }
        long totalStudents = locations.stream().mapToLong(DashboardStatsDto.StudentLocationCount::getCount).sum();
        summary.setText(NumberFormat.getIntegerInstance(Locale.getDefault()).format(totalStudents)
                + " " + I18n.t("edyra.pilot.dashboard.locations.students")
                + " · " + locations.size() + " " + I18n.t("edyra.pilot.dashboard.locations.localities"));

        if (locations.isEmpty()) {
            Span empty = new Span(I18n.t("edyra.pilot.dashboard.locations.empty"));
            empty.addClassName("edyra-dashboard-geographic-stats-empty-5018f25");
            locationList.add(empty);
            return;
        }

        locations.forEach(location -> locationList.add(buildLocationRow(location, totalStudents)));
    }

    private VerticalLayout buildLocationRow(DashboardStatsDto.StudentLocationCount location, long totalStudents) {
        VerticalLayout row = new VerticalLayout();
        row.addClassName("edyra-dashboard-location-row");
        row.setWidthFull();
        row.setPadding(false);
        row.setSpacing(false);

        HorizontalLayout details = new HorizontalLayout();
        details.setWidthFull();
        details.setAlignItems(FlexComponent.Alignment.CENTER);
        details.setSpacing(true);
        details.addClassName("edyra-dashboard-geographic-stats-details-f0298ab");

        Span city = new Span(location.getCity());
        city.addClassName("edyra-dashboard-geographic-stats-city-cfd18b0");
        String locality = joinLocationParts(location.getPostalCode(), location.getCountry());
        Span address = new Span(locality);
        address.addClassName("edyra-dashboard-geographic-stats-address-7f1c457");

        double percentage = totalStudents == 0 ? 0 : 100.0 * location.getCount() / totalStudents;
        Span count = new Span(NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount())
                + " · " + String.format(Locale.getDefault(), "%.0f%%", percentage));
        count.addClassName("edyra-dashboard-geographic-stats-count-71b8bbf");
        VerticalLayout cityLabel = new VerticalLayout(city, address);
        cityLabel.setPadding(false);
        cityLabel.setSpacing(false);
        cityLabel.addClassName("edyra-dashboard-geographic-stats-city-label-862e430");
        details.add(cityLabel, count);
        details.expand(cityLabel);

        ProgressBar share = new ProgressBar(0, 1);
        share.setValue(totalStudents == 0 ? 0 : (double) location.getCount() / totalStudents);
        share.setWidthFull();
        share.getElement().setAttribute("theme", "primary");
        share.getElement().setAttribute("aria-label",
                city.getText() + " " + String.format(Locale.getDefault(), "%.0f%%", percentage));
        row.add(details, share);
        return row;
    }

    private String popupHtml(DashboardStatsDto.StudentLocationCount location) {
        return "<strong>" + HtmlUtils.htmlEscape(location.getCity()) + "</strong><br>"
                + HtmlUtils.htmlEscape(joinLocationParts(location.getPostalCode(), location.getCountry()))
                + "<br>" + NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount())
                + " " + HtmlUtils.htmlEscape(I18n.t("edyra.pilot.dashboard.locations.students"));
    }

    private String joinLocationParts(String postalCode, String country) {
        if (postalCode == null || postalCode.isBlank()) {
            return country == null || country.isBlank() ? "—" : country;
        }
        return country == null || country.isBlank() ? postalCode : postalCode + " · " + country;
    }
}
