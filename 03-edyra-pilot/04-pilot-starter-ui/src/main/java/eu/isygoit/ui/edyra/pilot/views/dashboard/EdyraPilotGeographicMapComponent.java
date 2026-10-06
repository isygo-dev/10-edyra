package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.map.LeafletMap;
import org.springframework.web.util.HtmlUtils;

import java.text.NumberFormat;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;

/**
 * Shared geographic summary and student-location map.
 * <p>
 * Two presentations:
 * <ul>
 *   <li>{@link Presentation#DASHBOARD} — compact embed for the dashboard grid:
 *       heading + subtitle + summary + list + map stacked vertically.</li>
 *   <li>{@link Presentation#FULL_PAGE} — hero layout for the dedicated page:
 *       a single-line summary bar above a full-height body. The map fills the
 *       remaining width and the locality list sits in a fixed-width sidebar
 *       of exactly the same height.</li>
 * </ul>
 */
public class EdyraPilotGeographicMapComponent extends VerticalLayout {

    private static final String LOCATION_LIST_ID = "dashboard-location-list";

    private final Presentation presentation;
    private final Div mapContainer = new Div();
    private final Div locationList = new Div();
    private final Span summary = new Span();
    private final Button viewAllButton =
            new Button(I18n.t("common.action.view"), VaadinIcon.ANGLE_DOWN.create());
    private final ProgressBar loadingBar = new ProgressBar();

    public EdyraPilotGeographicMapComponent(Presentation presentation) {
        this.presentation = presentation;
        setWidthFull();
        setPadding(false);
        setSpacing(true);
        addClassName("student-geographic-map-content");

        // --- Shared building blocks ---------------------------------------
        summary.addClassName("edyra-dashboard-geographic-stats-summary-a2c2539");

        mapContainer.setWidthFull();
        mapContainer.addClassName("edyra-dashboard-location-map");

        locationList.addClassName("edyra-dashboard-location-list");
        locationList.addClassName("dashboard-location-list");
        locationList.setId(LOCATION_LIST_ID);

        viewAllButton.setVisible(false);
        viewAllButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        viewAllButton.addClassName("dashboard-location-list__view-all");
        viewAllButton.getElement().setAttribute("aria-label",
                I18n.t("common.action.view") + " " + I18n.t("edyra.pilot.dashboard.locations.title"));
        viewAllButton.getElement().setAttribute("aria-controls", LOCATION_LIST_ID);
        viewAllButton.getElement().setAttribute("aria-expanded", "false");
        viewAllButton.addClickListener(event -> toggleLocationList());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.addClassName("student-location-map-page__loading");
        loadingBar.getElement().setAttribute("aria-label",
                I18n.t("edyra.pilot.dashboard.locations.title"));

        if (presentation == Presentation.FULL_PAGE) {
            buildFullPage();
        } else {
            buildDashboard();
        }
    }

    // -----------------------------------------------------------------------
    // Layout construction
    // -----------------------------------------------------------------------

    private void buildFullPage() {
        setSizeFull();
        addClassName("student-location-map-page");
        mapContainer.addClassName("student-location-map-page__canvas");
        mapContainer.getElement().setAttribute("role", "region");
        mapContainer.getElement().setAttribute("aria-label",
                I18n.t("edyra.pilot.dashboard.locations.title"));

        // Compact single-line summary bar
        HorizontalLayout summaryBar = new HorizontalLayout(summary);
        summaryBar.setWidthFull();
        summaryBar.setAlignItems(FlexComponent.Alignment.CENTER);
        summaryBar.setSpacing(true);
        summaryBar.addClassName("student-location-map-page__summary-bar");

        // Locality list section — same HEIGHT as the map
        H4 listTitle = new H4(I18n.t("edyra.pilot.dashboard.locations.title"));
        listTitle.addClassName("student-location-map-page__list-title");

        VerticalLayout listSection = new VerticalLayout(listTitle, locationList);
        listSection.setPadding(false);
        listSection.setSpacing(false);
        listSection.addClassName("student-location-map-page__list");
        listSection.setHeightFull();

        // Body: map + locality list, both stretched to the same height
        HorizontalLayout body = new HorizontalLayout(mapContainer, listSection);
        body.setWidthFull();
        body.setHeightFull();
        body.setSpacing(false);
        body.setAlignItems(FlexComponent.Alignment.STRETCH);
        body.addClassName("student-location-map-page__body");
        body.setFlexGrow(1, mapContainer);   // map eats remaining width
        body.setFlexGrow(0, listSection);    // sidebar keeps its fixed width

        add(summaryBar, loadingBar, body);
        expand(body);
    }

    private void buildDashboard() {
        HorizontalLayout heading = EdyraPilotDashboardStyles.sectionHeader(
                VaadinIcon.MAP_MARKER, I18n.t("edyra.pilot.dashboard.locations.title"));
        heading.addClassName("edyra-dashboard-geographic-stats-heading");

        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.locations.subtitle"));
        subtitle.addClassName("edyra-dashboard-geographic-stats-subtitle-7f1c457");

        mapContainer.addClassName("dashboard-map");
        addClassName("student-geographic-map-content--dashboard");

        add(heading, subtitle, summary, locationList, mapContainer);
    }

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    public void setLoading(boolean loading) {
        if (presentation == Presentation.FULL_PAGE) {
            loadingBar.setVisible(loading);
            mapContainer.getElement().setAttribute("aria-busy", Boolean.toString(loading));
        }
    }

    public void showError(String message) {
        showEmptyState(mapContainer, message);
    }

    public void loadStatistics(DashboardStatsDto stats) {
        List<DashboardStatsDto.StudentLocationCount> locations = stats.getStudentLocationBreakdown();
        List<DashboardStatsDto.StudentLocationCount> mappableLocations = locations.stream()
                .filter(this::hasValidCoordinates)
                .toList();
        long totalStudents = locations.stream()
                .mapToLong(DashboardStatsDto.StudentLocationCount::getCount)
                .sum();
        summary.setText(NumberFormat.getIntegerInstance(Locale.getDefault()).format(totalStudents)
                + " " + I18n.t("edyra.pilot.dashboard.locations.students")
                + " · " + NumberFormat.getIntegerInstance(Locale.getDefault()).format(locations.size())
                + " " + I18n.t("edyra.pilot.dashboard.locations.localities"));

        if (mappableLocations.isEmpty()) {
            String key = locations.isEmpty()
                    ? "edyra.pilot.dashboard.locations.empty"
                    : "edyra.pilot.dashboard.locations.map.unmapped";
            showEmptyState(mapContainer, I18n.t(key));
        } else {
            LeafletMap map = new LeafletMap();
            map.setSizeFull();
            fitMap(map, mappableLocations);
            mappableLocations.forEach(location -> map.addMarker(
                    location.getLatitude(), location.getLongitude(), popupHtml(location)));
            mapContainer.removeAll();
            mapContainer.add(map);
        }

        renderLocationList(locations, totalStudents);
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    private void renderLocationList(List<DashboardStatsDto.StudentLocationCount> locations,
                                    long totalStudents) {
        locationList.removeAll();
        if (locations.isEmpty()) {
            locationList.add(emptyState(I18n.t("edyra.pilot.dashboard.locations.empty")));
            return;
        }

        locations.forEach(location -> locationList.add(buildLocationRow(location, totalStudents)));

        // The full-page sidebar is always fully expanded; only the dashboard
        // embed uses the "view all" toggle.
        if (presentation == Presentation.FULL_PAGE) {
            viewAllButton.setVisible(false);
            return;
        }

        viewAllButton.setVisible(locations.size() > 5);
        locationList.getElement().getClassList().remove("dashboard-location-list--expanded");
        viewAllButton.getElement().setAttribute("aria-expanded", "false");
        viewAllButton.setIcon(VaadinIcon.ANGLE_DOWN.create());
        if (viewAllButton.isVisible()) {
            locationList.add(viewAllButton);
        }
    }

    private VerticalLayout buildLocationRow(DashboardStatsDto.StudentLocationCount location,
                                            long totalStudents) {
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

    private boolean hasValidCoordinates(DashboardStatsDto.StudentLocationCount location) {
        Double latitude = location.getLatitude();
        Double longitude = location.getLongitude();
        return latitude != null && longitude != null
                && Double.isFinite(latitude) && latitude >= -90 && latitude <= 90
                && Double.isFinite(longitude) && longitude >= -180 && longitude <= 180;
    }

    private void fitMap(LeafletMap map, List<DashboardStatsDto.StudentLocationCount> locations) {
        DoubleSummaryStatistics latitudes = locations.stream()
                .mapToDouble(DashboardStatsDto.StudentLocationCount::getLatitude).summaryStatistics();
        DoubleSummaryStatistics longitudes = locations.stream()
                .mapToDouble(DashboardStatsDto.StudentLocationCount::getLongitude).summaryStatistics();
        double centerLatitude = (latitudes.getMin() + latitudes.getMax()) / 2;
        double centerLongitude = (longitudes.getMin() + longitudes.getMax()) / 2;
        double span = Math.max(latitudes.getMax() - latitudes.getMin(),
                (longitudes.getMax() - longitudes.getMin()) * Math.cos(Math.toRadians(centerLatitude)));
        int zoom = span == 0 ? 14
                : Math.max(3, Math.min(14, (int) Math.floor(Math.log(360 / span) / Math.log(2)) - 1));
        map.setCenter(centerLatitude, centerLongitude);
        map.setZoom(zoom);
    }

    private String popupHtml(DashboardStatsDto.StudentLocationCount location) {
        String city = HtmlUtils.htmlEscape(location.getCity());
        String count = NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount());
        return "<strong>" + city + "</strong><br>" + count + " "
                + HtmlUtils.htmlEscape(I18n.t("edyra.pilot.dashboard.locations.students"));
    }

    private String joinLocationParts(String postalCode, String country) {
        if (postalCode == null || postalCode.isBlank()) {
            return country == null || country.isBlank() ? "—" : country;
        }
        return country == null || country.isBlank() ? postalCode : postalCode + " · " + country;
    }

    private void showEmptyState(Div container, String message) {
        container.removeAll();
        container.add(emptyState(message));
    }

    private Div emptyState(String message) {
        return EdyraPilotDashboardStyles.emptyState(VaadinIcon.MAP_MARKER, message);
    }

    public enum Presentation {
        DASHBOARD,
        FULL_PAGE
    }
}