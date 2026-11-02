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
import com.vaadin.flow.component.select.Select;
import eu.isygoit.dto.data.StaffGeographicStatsDto;
import eu.isygoit.dto.data.StudentGeographicStatsDto;
import eu.isygoit.dto.data.TeacherGeographicStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.LeafletMap;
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
    private static final String STUDENT_LAYER = "STUDENT";
    private static final String TEACHER_LAYER = "TEACHER";
    private static final String STAFF_LAYER = "STAFF";

    private final Presentation presentation;
    private final Div mapContainer = new Div();
    private final Div locationList = new Div();
    private final Span summary = new Span();
    private final Select<String> typeFilter = new Select<>();
    private final Button viewAllButton =
            new Button(I18n.t("common.action.view"), VaadinIcon.ANGLE_DOWN.create());
    private final ProgressBar loadingBar = new ProgressBar();
    private String selectedLayer = STUDENT_LAYER;

    public EdyraPilotGeographicMapComponent(Presentation presentation) {
        this.presentation = presentation;
        setWidthFull();
        setPadding(false);
        setSpacing(true);
        addClassName("student-geographic-map-content");

        // --- Shared building blocks ---------------------------------------
        summary.addClassName("edyra-dashboard-geographic-stats-summary-a2c2539");

        typeFilter.setLabel(I18n.t("edyra.pilot.dashboard.locations.filter"));
        typeFilter.setItems(STUDENT_LAYER, TEACHER_LAYER, STAFF_LAYER);
        typeFilter.setItemLabelGenerator(this::layerLabel);
        typeFilter.setValue(selectedLayer);
        typeFilter.setWidth("14rem");
        typeFilter.addValueChangeListener(event -> {
            if (event.getValue() != null && !event.getValue().equals(selectedLayer)) {
                selectedLayer = event.getValue();
                renderSelectedLayer();
            }
        });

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
        HorizontalLayout summaryBar = new HorizontalLayout(summary, typeFilter);
        summaryBar.setWidthFull();
        summaryBar.setAlignItems(FlexComponent.Alignment.CENTER);
        summaryBar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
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

        HorizontalLayout summaryBar = new HorizontalLayout(summary, typeFilter);
        summaryBar.setWidthFull();
        summaryBar.setAlignItems(FlexComponent.Alignment.CENTER);
        summaryBar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        summaryBar.setSpacing(true);

        add(heading, subtitle, summaryBar, locationList, mapContainer);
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

    public void loadStudentStatistics(StudentGeographicStatsDto stats) {
        loadLayer(STUDENT_LAYER, stats.getLocationBreakdown());
    }

    public void loadTeacherStatistics(TeacherGeographicStatsDto stats) {
        loadLayer(TEACHER_LAYER, stats.getLocationBreakdown());
    }

    public void loadStaffStatistics(StaffGeographicStatsDto stats) {
        loadLayer(STAFF_LAYER, stats.getLocationBreakdown());
    }

    private synchronized void loadLayer(String type, List<?> locations) {
        dataLayers.put(type, locations == null ? List.of() : locations);

        if (activeMap == null) {
            activeMap = new LeafletMap();
            activeMap.setSizeFull();
            mapContainer.removeAll();
            mapContainer.add(activeMap);
        }

        renderSelectedLayer();
    }

    private synchronized void renderSelectedLayer() {
        if (activeMap == null) {
            activeMap = new LeafletMap();
            activeMap.setSizeFull();
            mapContainer.removeAll();
            mapContainer.add(activeMap);
        }

        activeMap.clearMarkers();

        List<?> locations = dataLayers.getOrDefault(selectedLayer, List.of());
        String color = switch (selectedLayer) {
            case STUDENT_LAYER -> LeafletMap.GREEN_MARKER_URL;
            case TEACHER_LAYER -> LeafletMap.BLUE_MARKER_URL;
            case STAFF_LAYER -> LeafletMap.ORANGE_MARKER_URL;
            default -> LeafletMap.BLUE_MARKER_URL;
        };
        locations.forEach(loc -> {
            if (STUDENT_LAYER.equals(selectedLayer) && loc instanceof StudentGeographicStatsDto.LocationCount s) {
                if (hasValidCoords(s.getLatitude(), s.getLongitude())) {
                    activeMap.addMarker(s.getLatitude(), s.getLongitude(), popupHtml(s), color);
                }
            } else if (TEACHER_LAYER.equals(selectedLayer)
                    && loc instanceof TeacherGeographicStatsDto.LocationCount t) {
                if (hasValidCoords(t.getLatitude(), t.getLongitude())) {
                    activeMap.addMarker(t.getLatitude(), t.getLongitude(), popupTeacherHtml(t), color);
                }
            } else if (STAFF_LAYER.equals(selectedLayer) && loc instanceof StaffGeographicStatsDto.LocationCount st) {
                if (hasValidCoords(st.getLatitude(), st.getLongitude())) {
                    activeMap.addMarker(st.getLatitude(), st.getLongitude(), popupStaffHtml(st), color);
                }
            }
        });

        fitMapToLocations(activeMap, locations);
        renderSelectedLocationList(locations);
    }

    private LeafletMap activeMap;
    private final java.util.Map<String, List<?>> dataLayers = new java.util.HashMap<>();

    private boolean hasValidCoords(Double lat, Double lon) {
        return lat != null && lon != null
                && Double.isFinite(lat) && lat >= -90 && lat <= 90
                && Double.isFinite(lon) && lon >= -180 && lon <= 180;
    }

    private void fitMapToLocations(LeafletMap map, List<?> locations) {
        DoubleSummaryStatistics latitudes = new DoubleSummaryStatistics();
        DoubleSummaryStatistics longitudes = new DoubleSummaryStatistics();

        locations.forEach(loc -> {
            Double lat = null;
            Double lon = null;
            if (loc instanceof StudentGeographicStatsDto.LocationCount s) {
                lat = s.getLatitude();
                lon = s.getLongitude();
            } else if (loc instanceof TeacherGeographicStatsDto.LocationCount t) {
                lat = t.getLatitude();
                lon = t.getLongitude();
            } else if (loc instanceof StaffGeographicStatsDto.LocationCount st) {
                lat = st.getLatitude();
                lon = st.getLongitude();
            }

            if (hasValidCoords(lat, lon)) {
                latitudes.accept(lat);
                longitudes.accept(lon);
            }
        });

        if (latitudes.getCount() > 0) {
            double centerLatitude = (latitudes.getMin() + latitudes.getMax()) / 2;
            double centerLongitude = (longitudes.getMin() + longitudes.getMax()) / 2;
            double span = Math.max(latitudes.getMax() - latitudes.getMin(),
                    (longitudes.getMax() - longitudes.getMin()) * Math.cos(Math.toRadians(centerLatitude)));
            int zoom = span == 0 ? 12
                    : Math.max(3, Math.min(13, (int) Math.floor(Math.log(360 / span) / Math.log(2)) - 1));
            map.setCenter(centerLatitude, centerLongitude);
            map.setZoom(zoom);
        }
    }

    private void renderSelectedLocationList(List<?> locations) {
        locationList.removeAll();
        long totalCount = getTotalCount(locations);
        summary.setText(NumberFormat.getIntegerInstance(Locale.getDefault()).format(totalCount)
                + " " + layerLabel(selectedLayer));

        locations.forEach(loc -> {
            if (STUDENT_LAYER.equals(selectedLayer) && loc instanceof StudentGeographicStatsDto.LocationCount s) {
                locationList.add(buildLocationRow(s, totalCount));
            } else if (TEACHER_LAYER.equals(selectedLayer)
                    && loc instanceof TeacherGeographicStatsDto.LocationCount t) {
                locationList.add(buildTeacherLocationRow(t, totalCount));
            } else if (STAFF_LAYER.equals(selectedLayer) && loc instanceof StaffGeographicStatsDto.LocationCount st) {
                locationList.add(buildStaffLocationRow(st, totalCount));
            }
        });

        if (presentation != Presentation.FULL_PAGE) {
            viewAllButton.setVisible(locationList.getComponentCount() > 5);
            if (viewAllButton.isVisible()) {
                locationList.add(viewAllButton);
            }
        }
    }

    private long getTotalCount(List<?> locations) {
        return locations.stream().mapToLong(loc -> {
            if (loc instanceof StudentGeographicStatsDto.LocationCount s) return s.getCount();
            if (loc instanceof TeacherGeographicStatsDto.LocationCount t) return t.getCount();
            if (loc instanceof StaffGeographicStatsDto.LocationCount st) return st.getCount();
            return 0;
        }).sum();
    }

    private String layerLabel(String type) {
        return switch (type) {
            case STUDENT_LAYER -> I18n.t("edyra.pilot.dashboard.locations.students");
            case TEACHER_LAYER -> I18n.t("edyra.pilot.dashboard.locations.teachers");
            case STAFF_LAYER -> I18n.t("edyra.pilot.dashboard.locations.staff");
            default -> type;
        };
    }

    private VerticalLayout buildStaffLocationRow(StaffGeographicStatsDto.LocationCount location, long totalCount) {
        VerticalLayout row = buildBaseLocationRow(location.getCity(), location.getPostalCode(), location.getCountry(), location.getCount(), totalCount);
        row.getChildren().filter(c -> c instanceof ProgressBar).map(c -> (ProgressBar) c)
                .forEach(pb -> pb.getElement().setAttribute("theme", "contrast"));
        return row;
    }

    private VerticalLayout buildBaseLocationRow(String cityName, String postalCode, String country, long countVal, long totalCount) {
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

        Span city = new Span(cityName);
        city.addClassName("edyra-dashboard-geographic-stats-city-cfd18b0");

        String locality = joinLocationParts(postalCode, country);
        Span address = new Span(locality);
        address.addClassName("edyra-dashboard-geographic-stats-address-7f1c457");

        double percentage = totalCount == 0 ? 0 : 100.0 * countVal / totalCount;
        Span count = new Span(NumberFormat.getIntegerInstance(Locale.getDefault()).format(countVal)
                + " · " + String.format(Locale.getDefault(), "%.0f%%", percentage));
        count.addClassName("edyra-dashboard-geographic-stats-count-71b8bbf");

        VerticalLayout cityLabel = new VerticalLayout(city, address);
        cityLabel.setPadding(false);
        cityLabel.setSpacing(false);

        details.add(cityLabel, count);
        details.expand(cityLabel);

        ProgressBar share = new ProgressBar(0, 1);
        share.setValue(totalCount == 0 ? 0 : (double) countVal / totalCount);
        share.setWidthFull();

        row.add(details, share);
        return row;
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------


    private VerticalLayout buildLocationRow(StudentGeographicStatsDto.LocationCount location,
                                            long totalCount) {
        VerticalLayout row = buildBaseLocationRow(location.getCity(), location.getPostalCode(), location.getCountry(), location.getCount(), totalCount);
        row.getChildren().filter(c -> c instanceof ProgressBar).map(c -> (ProgressBar) c)
                .forEach(pb -> pb.getElement().setAttribute("theme", "success"));
        return row;
    }

    private VerticalLayout buildTeacherLocationRow(TeacherGeographicStatsDto.LocationCount location,
                                                   long totalCount) {
        VerticalLayout row = buildBaseLocationRow(location.getCity(), location.getPostalCode(), location.getCountry(), location.getCount(), totalCount);
        row.getChildren().filter(c -> c instanceof ProgressBar).map(c -> (ProgressBar) c)
                .forEach(pb -> pb.getElement().setAttribute("theme", "primary"));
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

    private String popupHtml(StudentGeographicStatsDto.LocationCount location) {
        String city = HtmlUtils.htmlEscape(location.getCity());
        String count = NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount());
        return "<strong>" + city + "</strong><br>" + count + " "
                + HtmlUtils.htmlEscape(I18n.t("edyra.pilot.dashboard.locations.students"));
    }

    private String popupTeacherHtml(TeacherGeographicStatsDto.LocationCount location) {
        String city = HtmlUtils.htmlEscape(location.getCity());
        String count = NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount());
        return "<strong>" + city + "</strong><br>" + count + " "
                + HtmlUtils.htmlEscape(I18n.t("edyra.pilot.dashboard.locations.teachers"));
    }

    private String popupStaffHtml(StaffGeographicStatsDto.LocationCount location) {
        String city = HtmlUtils.htmlEscape(location.getCity());
        String count = NumberFormat.getIntegerInstance(Locale.getDefault()).format(location.getCount());
        return "<strong>" + city + "</strong><br>" + count + " "
                + HtmlUtils.htmlEscape(I18n.t("edyra.pilot.dashboard.locations.staff"));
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