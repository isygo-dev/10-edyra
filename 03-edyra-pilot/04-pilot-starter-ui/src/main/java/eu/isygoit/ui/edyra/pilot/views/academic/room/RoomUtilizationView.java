package eu.isygoit.ui.edyra.pilot.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.dto.data.RoomUtilizationReportDto;
import eu.isygoit.dto.data.RoomUtilizationRowDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCardTable;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/room-utilization", layout = EdyraPilotMainLayout.class)
@PermitAll
public class RoomUtilizationView extends ManagementVerticalView implements HasDynamicTitle {

    private final RoomServiceApi roomService;
    private final SchoolSiteServiceApi siteService;
    private final DatePicker fromField = new DatePicker(I18n.t("room.utilization.filter.from"));
    private final DatePicker toField = new DatePicker(I18n.t("room.utilization.filter.to"));
    private final ComboBox<IEnumRoomType.Types> typeField =
            new ComboBox<>(I18n.t("room.utilization.filter.type"));
    private final ComboBox<SchoolSiteMinDto> siteField =
            new ComboBox<>(I18n.t("room.utilization.filter.site"));
    private final TextField searchField = new TextField();
    private final Div cardsContainer = new Div();
    private final PilotCardTable<RoomUtilizationRowDto> display =
            new PilotCardTable<>(cardsContainer, RoomUtilizationView.class.getName());
    private final Span dataNotice = new Span();
    private final ProgressBar loadingBar = new ProgressBar();
    private List<RoomUtilizationRowDto> reportRows = List.of();

    @Autowired
    public RoomUtilizationView(RoomServiceApi roomService, SchoolSiteServiceApi siteService) {
        this.roomService = roomService;
        this.siteService = siteService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("room-utilization-view");

        Div header = new Div();
        header.addClassName("administration-header");
        H2 title = new H2(I18n.t("room.utilization.title"));
        Paragraph subtitle = new Paragraph(I18n.t("room.utilization.subtitle"));
        subtitle.addClassName("administration-subtitle");
        header.add(title, subtitle);

        LocalDate today = LocalDate.now();
        fromField.setValue(today.withDayOfYear(1));
        toField.setValue(today.withDayOfYear(today.lengthOfYear()));
        fromField.addClassName("filter-control");
        toField.addClassName("filter-control");
        typeField.setItems(IEnumRoomType.Types.values());
        typeField.setItemLabelGenerator(type -> I18n.t("room.type." + type.name()));
        typeField.addClassName("filter-control");
        typeField.setClearButtonVisible(true);
        siteField.addClassName("filter-control");
        siteField.setClearButtonVisible(true);
        loadSites();

        dataNotice.addClassName("room-utilization-notice");
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.addClassName("panel__loading");

        display.configure(this::configureGrid, this::renderRows);
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");

        add(header, buildPanel());
        loadReport();
    }

    private Component buildPanel() {
        Div panel = new Div();
        panel.addClassName("admin-panel");
        panel.add(buildFilterBar(), buildResultsToolbar(), dataNotice, loadingBar,
                cardsContainer, display.grid());
        return panel;
    }

    private FilterBar buildFilterBar() {
        FilterBar filters = new FilterBar();
        filters.addControl(fromField, () -> fromField.clear());
        filters.addControl(toField, () -> toField.clear());
        filters.addControl(typeField, typeField::clear);
        filters.addControl(siteField, siteField::clear);
        filters.setOnRefresh(this::loadReport);
        filters.setOnClear(() -> {
            LocalDate today = LocalDate.now();
            fromField.setValue(today.withDayOfYear(1));
            toField.setValue(today.withDayOfYear(today.lengthOfYear()));
            typeField.clear();
            siteField.clear();
            loadReport();
        });
        return filters;
    }

    private Component buildResultsToolbar() {
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("room.utilization.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(event -> renderRows());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, display.modeSwitch());
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private boolean configureGrid(Grid<RoomUtilizationRowDto> grid) {
        grid.addColumn(this::roomLabel)
                .setHeader(I18n.t("room.utilization.column.room")).setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(row -> valueOrUnavailable(row.getBuilding()))
                .setHeader(I18n.t("room.utilization.column.building")).setAutoWidth(true);
        grid.addColumn(row -> valueOrUnavailable(row.getSiteName()))
                .setHeader(I18n.t("room.utilization.column.site")).setAutoWidth(true);
        grid.addColumn(row -> row.getType() == null ? unavailable()
                        : I18n.t("room.type." + row.getType().name()))
                .setHeader(I18n.t("room.utilization.column.type")).setAutoWidth(true);
        grid.addColumn(row -> row.getCapacity() == null ? unavailable() : row.getCapacity().toString())
                .setHeader(I18n.t("room.utilization.column.capacity")).setAutoWidth(true);
        grid.addColumn(this::equipmentSummary)
                .setHeader(I18n.t("room.utilization.column.equipment")).setAutoWidth(true);
        grid.addColumn(row -> row.getRoomStatus() == null ? unavailable()
                        : I18n.t("room.status." + row.getRoomStatus().name()))
                .setHeader(I18n.t("room.utilization.column.room.status")).setAutoWidth(true);
        grid.addColumn(row -> scheduledNow(row.getScheduledNow()))
                .setHeader(I18n.t("room.utilization.column.scheduled.now")).setAutoWidth(true);
        grid.addColumn(row -> hours(row, row.getActivePlannedHours()))
                .setHeader(I18n.t("room.utilization.column.active.hours")).setAutoWidth(true);
        grid.addColumn(row -> hours(row, row.getDraftPlannedHours()))
                .setHeader(I18n.t("room.utilization.column.draft.hours")).setAutoWidth(true);
        grid.addColumn(row -> row.isAvailabilityAvailable()
                        ? I18n.t("room.utilization.hours", row.getAvailableHours().toPlainString())
                        : unavailable())
                .setHeader(I18n.t("room.utilization.column.available.hours")).setAutoWidth(true);
        grid.addColumn(row -> rate(row.isTimeUtilizationAvailable(),
                        row.getActiveTimeUtilizationPercent()))
                .setHeader(I18n.t("room.utilization.column.time.rate")).setAutoWidth(true);
        grid.addColumn(row -> rate(row.isSeatHourUtilizationAvailable(),
                        row.getActiveSeatHourUtilizationPercent()))
                .setHeader(I18n.t("room.utilization.column.seat.rate")).setAutoWidth(true);
        grid.setMinHeight("300px");
        grid.setWidthFull();
        grid.addClassName("room-utilization-grid");
        return true;
    }

    private void loadReport() {
        LocalDate from = fromField.getValue();
        LocalDate to = toField.getValue();
        if (from == null || to == null || from.isAfter(to)) {
            reportRows = List.of();
            updateDataNotice("");
            renderRows();
            showError(I18n.t("room.utilization.filter.invalid.period"));
            return;
        }
        loadingBar.setVisible(true);
        try {
            RoomUtilizationReportDto report =
                    roomService.utilization(from, to, typeField.getValue(),
                            siteField.getValue() == null ? null : siteField.getValue().getCode());
            if (report == null || report.getRooms() == null) {
                throw new IllegalStateException("Room utilization report returned no data");
            }
            reportRows = new ArrayList<>(report.getRooms());
            StringBuilder notice = new StringBuilder();
            if (reportRows.stream().anyMatch(row -> !row.isAvailabilityAvailable()
                    || !row.isTimeUtilizationAvailable() || !row.isSeatHourUtilizationAvailable())) {
                notice.append(I18n.t("room.utilization.data.notice"));
            }
            if (!report.isSiteFilterAvailable() && siteField.getValue() == null) {
                if (notice.length() > 0) {
                    notice.append(' ');
                }
                notice.append(I18n.t("room.utilization.site.notice"));
            }
            updateDataNotice(notice.toString());
            renderRows();
        } catch (Exception exception) {
            reportRows = List.of();
            updateDataNotice("");
            renderRows();
            showError(I18n.t("room.utilization.load.error", exception.getMessage()));
        } finally {
            loadingBar.setVisible(false);
        }
    }

    private void loadSites() {
        try {
            var response = siteService.findAllList();
            List<SchoolSiteMinDto> sites = response == null ? null : response.getBody();
            if (sites == null) {
                throw new IllegalStateException("School site list returned no data");
            }
            siteField.setItems(sites);
            siteField.setItemLabelGenerator(site -> site.getName() == null
                    ? site.getCode() : site.getName());
            siteField.setEnabled(sites.size() > 1);
            if (sites.size() <= 1) {
                siteField.setPlaceholder(I18n.t("room.utilization.site.unavailable"));
            }
        } catch (Exception exception) {
            siteField.setEnabled(false);
            siteField.setPlaceholder(I18n.t("room.utilization.site.unavailable"));
            showError(I18n.t("school.site.load.error", exception.getMessage()));
        }
    }

    private void renderRows() {
        String query = searchField.getValue() == null ? "" : searchField.getValue().trim();
        List<RoomUtilizationRowDto> filtered = reportRows.stream()
                .filter(row -> matchesSearch(row, query))
                .toList();
        display.render(filtered, row -> new RoomUtilizationCard(this, row), emptyState());
    }

    private boolean matchesSearch(RoomUtilizationRowDto row, String query) {
        if (query.isBlank()) {
            return true;
        }
        String needle = query.toLowerCase(Locale.ROOT);
        return contains(row.getCode(), needle)
                || contains(row.getName(), needle)
                || contains(row.getBuilding(), needle)
                || contains(row.getSiteName(), needle)
                || contains(row.getType() == null ? null : row.getType().name(), needle)
                || contains(equipmentSummary(row), needle);
    }

    private boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private Component emptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");
        Div icon = new Div(VaadinIcon.BUILDING.create());
        icon.addClassName("panel__empty__icon");
        com.vaadin.flow.component.html.H4 title =
                new com.vaadin.flow.component.html.H4(I18n.t("common.empty.title"));
        title.addClassName("panel__empty__title");
        Paragraph description = new Paragraph(I18n.t("room.utilization.empty.description"));
        description.addClassName("panel__empty__description");
        empty.add(icon, title, description);
        return empty;
    }

    private void updateDataNotice(String text) {
        dataNotice.setText(text);
        dataNotice.setVisible(text != null && !text.isBlank());
    }

    private void showError(String message) {
        Notification.show(message, 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    String rate(boolean available, BigDecimal percent) {
        return available && percent != null
                ? I18n.t("room.utilization.percent", percent.toPlainString()) : unavailable();
    }

    String hours(RoomUtilizationRowDto row, BigDecimal hours) {
        if (!row.isPlannedHoursAvailable() || hours == null) {
            return unavailable();
        }
        return I18n.t("room.utilization.hours", hours.toPlainString());
    }

    String roomLabel(RoomUtilizationRowDto row) {
        String code = row.getCode();
        String name = row.getName();
        if (code == null || code.isBlank()) {
            return valueOrUnavailable(name);
        }
        return name == null || name.isBlank() ? code : name + " (" + code + ")";
    }

    String equipmentSummary(RoomUtilizationRowDto row) {
        List<String> equipment = row.getEquipment();
        if (equipment == null) {
            return unavailable();
        }
        List<String> values = new ArrayList<>(equipment);
        if (Boolean.TRUE.equals(row.getHasProjector())) {
            values.add(I18n.t("room.field.has.projector"));
        }
        if (Boolean.TRUE.equals(row.getHasWhiteboard())) {
            values.add(I18n.t("room.field.has.whiteboard"));
        }
        if (Boolean.TRUE.equals(row.getHasWiFi())) {
            values.add(I18n.t("room.field.has.wifi"));
        }
        return values.isEmpty() ? I18n.t("room.utilization.equipment.none") : String.join(", ", values);
    }

    String scheduledNow(Boolean scheduled) {
        if (scheduled == null) {
            return unavailable();
        }
        return I18n.t(scheduled ? "room.utilization.occupied.now" : "room.utilization.free.now");
    }

    String unavailable() {
        return I18n.t("room.utilization.unavailable");
    }

    String valueOrUnavailable(String value) {
        return value == null || value.isBlank() ? unavailable() : value;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("room.utilization.title");
    }
}
