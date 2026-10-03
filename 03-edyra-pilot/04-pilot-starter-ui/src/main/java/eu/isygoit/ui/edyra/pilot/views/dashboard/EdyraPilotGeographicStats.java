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
        pin.getStyle().set("color", "#0C66E4");
        H4 title = new H4(I18n.t("edyra.pilot.dashboard.locations.title"));
        title.getStyle().set("margin", "0").set("color", "#172B4D");
        heading.add(pin, title);

        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.locations.subtitle"));
        subtitle.getStyle().set("color", "#626F86")
                .set("font-size", "var(--lumo-font-size-xs)");
        summary.getStyle().set("color", "#44546F")
                .set("font-size", "var(--lumo-font-size-s)")
                .set("font-weight", "600");

        mapContainer.setWidthFull();
        mapContainer.setHeight("320px");
        mapContainer.addClassName("edyra-dashboard-location-map");
        locationList.addClassName("edyra-dashboard-location-list");
        add(heading, subtitle, summary, mapContainer, locationList);
    }

    public void loadStatistics() {
        render(dashboardStatsService.getDashboardStats());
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
            mapEmpty.getStyle().set("color", "#626F86");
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
            empty.getStyle().set("color", "#626F86");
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
        details.getStyle().set("flex-wrap", "wrap");

        Span city = new Span(location.getCity());
        city.getStyle().set("font-weight", "600").set("color", "#172B4D");
        String locality = joinLocationParts(location.getPostalCode(), location.getCountry());
        Span address = new Span(locality);
        address.getStyle().set("color", "#626F86")
                .set("font-size", "var(--lumo-font-size-xs)");

        double percentage = totalStudents == 0 ? 0 : 100.0 * location.getCount() / totalStudents;
        Span count = new Span(NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount())
                + " · " + String.format(Locale.getDefault(), "%.0f%%", percentage));
        count.getStyle().set("color", "#44546F")
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("font-weight", "600")
                .set("white-space", "nowrap");
        VerticalLayout cityLabel = new VerticalLayout(city, address);
        cityLabel.setPadding(false);
        cityLabel.setSpacing(false);
        cityLabel.getStyle().set("min-width", "0").set("flex", "1 1 120px");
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
