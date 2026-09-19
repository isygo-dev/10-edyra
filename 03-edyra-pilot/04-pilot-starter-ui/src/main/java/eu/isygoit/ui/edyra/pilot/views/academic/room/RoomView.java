package eu.isygoit.ui.edyra.pilot.views.academic.room;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.CreateRoomDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.DeleteRoomDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.RoomDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.UpdateRoomDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/rooms", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des salles et locaux")
@PermitAll
public class RoomView extends ManagementVerticalView {

    private final RoomServiceApi service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("room.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<IEnumRoomType.Types> typeFilter = new ComboBox<>();
    private final ComboBox<IEnumRoomStatus.Types> statusFilter = new ComboBox<>();
    private final ComboBox<String> buildingFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    private List<RoomDto> allRooms = new ArrayList<>();
    private List<RoomDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;

    // Filter state — enum-typed
    private String currentSearch = "";
    private IEnumRoomType.Types currentType = null;
    private IEnumRoomStatus.Types currentStatus = null;
    private String currentBuilding = null;

    @Autowired
    public RoomView(RoomServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("room.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        add(buildToolbar());

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        searchField.setPlaceholder(I18n.t("room.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        // Enum-typed type filter
        typeFilter.setItems(IEnumRoomType.Types.values());
        typeFilter.setItemLabelGenerator(t -> I18n.t("room.type." + t.name()));
        typeFilter.setPlaceholder(I18n.t("room.view.filter.type"));
        typeFilter.setClearButtonVisible(true);
        typeFilter.addValueChangeListener(e -> {
            currentType = e.getValue();
            resetPaginationAndLoad();
        });

        // Enum-typed status filter
        statusFilter.setItems(IEnumRoomStatus.Types.values());
        statusFilter.setItemLabelGenerator(s -> I18n.t("room.status." + s.name()));
        statusFilter.setPlaceholder(I18n.t("room.view.filter.status"));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> {
            currentStatus = e.getValue();
            resetPaginationAndLoad();
        });

        // Building filter — populated dynamically from data
        buildingFilter.setPlaceholder(I18n.t("room.view.filter.building"));
        buildingFilter.setClearButtonVisible(true);
        buildingFilter.addValueChangeListener(e -> {
            currentBuilding = e.getValue();
            resetPaginationAndLoad();
        });

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadPage();
            }
        });
        nextButton.addClickListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadPage();
            }
        });

        resetPaginationAndLoad();
    }

    /* ==================================================================
     * Load / Filter / Paginate
     * ================================================================== */

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            // IMappedCrudApi.findAllListFull() → ResponseEntity<List<RoomDto>>
            List<RoomDto> body = service.findAllListFull().getBody();
            allRooms = body != null ? body : new ArrayList<>();

            refreshBuildingChoices();

            List<RoomDto> filtered = allRooms.stream()
                    .filter(this::matchesFilters)
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);
            if (start >= totalElements && totalElements > 0) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }
            currentPageItems = filtered.subList(start, end);

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des salles", e);
            Notification.show(I18n.t("room.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private boolean matchesFilters(RoomDto r) {
        if (currentType != null && r.getType() != currentType) return false;
        if (currentStatus != null && r.getStatus() != currentStatus) return false;
        if (currentBuilding != null && !currentBuilding.equals(r.getBuilding())) return false;
        if (currentSearch != null && !currentSearch.isEmpty()) {
            String searchLower = currentSearch.toLowerCase();
            return containsIgnoreCase(r.getName(), searchLower)
                    || containsIgnoreCase(r.getCode(), searchLower)
                    || containsIgnoreCase(r.getDescription(), searchLower);
        }
        return true;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    /** Refresh the building filter from the loaded dataset. */
    private void refreshBuildingChoices() {
        List<String> buildings = allRooms.stream()
                .map(RoomDto::getBuilding)
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        String previous = buildingFilter.getValue();
        buildingFilter.setItems(buildings);
        if (previous != null && !buildings.contains(previous)) {
            buildingFilter.clear();
        }
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.BUILDING.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("room.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("room.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }
        for (RoomDto dto : currentPageItems) {
            cardsContainer.add(new RoomCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("room.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("room.view.total.count", totalElements));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("room-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        searchField.setWidth("200px");
        typeFilter.setWidth("180px");
        statusFilter.setWidth("160px");
        buildingFilter.setWidth("160px");

        leftGroup.add(searchField, typeFilter, statusFilter, buildingFilter);

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshButton, createButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    /* ==================================================================
     * Actions
     * ================================================================== */

    private void openCreateDialog() {
        new CreateRoomDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteRoom(RoomDto dto) {
        new DeleteRoomDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    /**
     * Change a room's status — inline update via the inherited
     * {@link RoomServiceApi#update(Long, RoomDto)}.
     */
    public void changeStatus(RoomDto dto, IEnumRoomStatus.Types newStatus) {
        showLoading(true);
        try {
            dto.setStatus(newStatus);
            var response = service.update(dto.getId(), dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                Notification.show(I18n.t("room.view.load.error",
                                        "HTTP " + response.getStatusCode().value()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            resetPaginationAndLoad();
            Notification.show(I18n.t("room.status.change.success", dto.getName(), newStatus.name()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("room.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /**
     * Duplicate a room — inline create with a suffixed code via the
     * inherited {@link RoomServiceApi#create(RoomDto)}.
     */
    public void duplicateRoom(RoomDto dto) {
        showLoading(true);
        try {
            RoomDto copy = RoomDto.builder()
                    .name((dto.getName() != null ? dto.getName() : "") + " (copie)")
                    .code(buildDuplicatedCode(dto.getCode()))
                    .type(dto.getType())
                    .capacity(dto.getCapacity())
                    .floor(dto.getFloor())
                    .building(dto.getBuilding())
                    .description(dto.getDescription())
                    .hasProjector(dto.getHasProjector())
                    .hasWhiteboard(dto.getHasWhiteboard())
                    .hasWiFi(dto.getHasWiFi())
                    .status(IEnumRoomStatus.Types.AVAILABLE)
                    .build();

            var response = service.create(copy);
            if (!response.getStatusCode().is2xxSuccessful()) {
                Notification.show(I18n.t("room.view.load.error",
                                        "HTTP " + response.getStatusCode().value()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            resetPaginationAndLoad();
            Notification.show(I18n.t("room.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("room.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "ROOM";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String candidate = base + "-" + suffix;
        if (candidate.length() > 20) {
            candidate = candidate.substring(candidate.length() - 20);
        }
        return candidate;
    }

    public void openDetailsDialog(RoomDto dto) {
        new RoomDetailsViewDialog(dto).open();
    }

    public void updateRoom(RoomDto dto) {
        new UpdateRoomDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    /** Back-compat alias used by {@link RoomCard}. */
    public void openUpdateDialog(RoomDto dto) {
        updateRoom(dto);
    }
}