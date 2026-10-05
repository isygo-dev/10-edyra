package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.map.LeafletMap;
import org.springframework.web.util.HtmlUtils;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class EdyraPilotGeographicStats extends VerticalLayout {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final Div mapContainer = new Div();
    private final Div locationList = new Div();
    private final Span summary = new Span();
    private final Button viewAllButton = new Button(I18n.t("common.action.view"), VaadinIcon.ANGLE_DOWN.create());

    public EdyraPilotGeographicStats(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        EdyraPilotDashboardStyles.applySurface(this);

        HorizontalLayout heading = EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.MAP_MARKER, I18n.t("edyra.pilot.dashboard.locations.title"));
        heading.addClassName("edyra-dashboard-geographic-stats-heading");

        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.locations.subtitle"));
        subtitle.addClassName("edyra-dashboard-geographic-stats-subtitle-7f1c457");
        summary.addClassName("edyra-dashboard-geographic-stats-summary-a2c2539");

        mapContainer.setWidthFull();
        mapContainer.addClassName("edyra-dashboard-location-map");
        mapContainer.addClassName("dashboard-map");
        locationList.addClassName("edyra-dashboard-location-list");
        locationList.addClassName("dashboard-location-list");
        locationList.setId("dashboard-location-list");
        viewAllButton.setVisible(false);
        viewAllButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        viewAllButton.addClassName("dashboard-location-list__view-all");
        viewAllButton.getElement().setAttribute("aria-label",
                I18n.t("common.action.view") + " " + I18n.t("edyra.pilot.dashboard.locations.title"));
        viewAllButton.getElement().setAttribute("aria-controls", locationList.getId().orElseThrow());
        viewAllButton.getElement().setAttribute("aria-expanded", "false");
        viewAllButton.addClickListener(event -> toggleLocationList());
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
            mapContainer.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.MAP_MARKER, I18n.t(locations.isEmpty()
                            ? "edyra.pilot.dashboard.locations.empty"
                            : "edyra.pilot.dashboard.locations.map.unmapped")));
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
            locationList.add(EdyraPilotDashboardStyles.emptyState(
                    VaadinIcon.MAP_MARKER, I18n.t("edyra.pilot.dashboard.locations.empty")));
            return;
        }

        locations.forEach(location -> locationList.add(buildLocationRow(location, totalStudents)));
        viewAllButton.setVisible(locations.size() > 5);
        locationList.getElement().getClassList().remove("dashboard-location-list--expanded");
        viewAllButton.getElement().setAttribute("aria-expanded", "false");
        viewAllButton.setIcon(VaadinIcon.ANGLE_DOWN.create());
        if (viewAllButton.isVisible()) {
            locationList.add(viewAllButton);
        }
    }

    private VerticalLayout buildLocationRow(DashboardStatsDto.StudentLocationCount location, long totalStudents) {
        VerticalLayout row = new VerticalLayout();
        row.addClassName("edyra-dashboard-location-row");
        row.addClassName("dashboard-row");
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
        city.getElement().setAttribute("title", location.getCity());
        String locality = joinLocationParts(location.getPostalCode(), location.getCountry());
        Span address = new Span(locality);
        address.addClassName("edyra-dashboard-geographic-stats-address-7f1c457");
        address.getElement().setAttribute("title", locality);

        double percentage = totalStudents == 0 ? 0 : 100.0 * location.getCount() / totalStudents;
        Span count = new Span(NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount())
                + " · " + String.format(Locale.getDefault(), "%.0f%%", percentage));
        count.addClassName("edyra-dashboard-geographic-stats-count-71b8bbf");
        count.getElement().setAttribute("title", count.getText());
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

    private void toggleLocationList() {
        boolean expanded = locationList.getElement().getClassList()
                .contains("dashboard-location-list--expanded");
        if (expanded) {
            locationList.getElement().getClassList().remove("dashboard-location-list--expanded");
        } else {
            locationList.addClassName("dashboard-location-list--expanded");
        }
        viewAllButton.getElement().setAttribute("aria-expanded", Boolean.toString(!expanded));
        viewAllButton.setIcon(expanded ? VaadinIcon.ANGLE_DOWN.create() : VaadinIcon.ANGLE_UP.create());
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
