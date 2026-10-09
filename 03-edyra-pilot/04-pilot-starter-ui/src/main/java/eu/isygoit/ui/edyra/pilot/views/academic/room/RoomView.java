package eu.isygoit.ui.edyra.pilot.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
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
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Gestion des salles.
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/rooms", layout = EdyraPilotMainLayout.class)
@PermitAll
public class RoomView extends ManagementVerticalView implements HasDynamicTitle {

    private final RoomServiceApi service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(I18n.t("room.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumRoomType.Types currentType;
    private IEnumRoomStatus.Types currentStatus;

    // ─── Data ──────────────────────────────────────────────────────
    private List<RoomMinDto> allRooms = new ArrayList<>();
    private List<RoomMinDto> currentRooms = new ArrayList<>();

    @Autowired
    public RoomView(RoomServiceApi service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("room-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("room.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("room.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        loadRooms();
    }

    private HorizontalLayout buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("room.view.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterRooms());

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createButton);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadRooms);

        bar.addEnumFilter("room.view.filter.type",
                IEnumRoomType.Types.values(),
                t -> I18n.t("room.type." + t.name()),
                v -> {
                    currentType = v;
                    filterRooms();
                });

        bar.addEnumFilter("room.view.filter.status",
                IEnumRoomStatus.Types.values(),
                s -> I18n.t("room.status." + s.name()),
                v -> {
                    currentStatus = v;
                    filterRooms();
                });

        return bar;
    }

    public void loadRooms() {
        showLoading(true);
        try {
            var response = service.findAllList();
            allRooms = response.getBody() != null ? response.getBody() : new ArrayList<>();
            filterRooms();
        } catch (Exception e) {
            log.error("Erreur chargement salles", e);
            Notification.show(I18n.t("room.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void filterRooms() {
        String search = searchField.getValue();

        currentRooms = allRooms.stream()
                .filter(r -> matchesSearch(r, search))
                .filter(r -> currentType == null || r.getType() == currentType)
                .filter(r -> currentStatus == null || r.getStatus() == currentStatus)
                .collect(Collectors.toList());

        renderCards();
    }

    private boolean matchesSearch(RoomMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(r.getName(), lower)
                || contains(r.getCode(), lower)
                || contains(r.getType() != null ? r.getType().name() : null, lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentRooms.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (RoomMinDto dto : currentRooms) {
            cardsContainer.add(new RoomCard(this, dto, this::loadRooms));
        }
    }

    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.BUILDING.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("room.view.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("room.view.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateRoomDialog(this, service, this::loadRooms).open();
    }

    public void deleteRoom(RoomMinDto dto) {
        new DeleteRoomDialog(this, service, dto, this::loadRooms).open();
    }

    public void changeStatus(RoomMinDto dto, IEnumRoomStatus.Types newStatus) {
        showLoading(true);
        try {
            RoomDto full = fetchFull(dto);
            full.setStatus(newStatus);
            service.update(full.getId(), full);
            loadRooms();
            Notification.show(I18n.t("room.status.change.success", dto.getName(),
                            I18n.t("room.status." + newStatus.name())),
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

    public void duplicateRoom(RoomMinDto dto) {
        showLoading(true);
        try {
            RoomDto copy = RoomDto.builder()
                    .name((dto.getName() != null ? dto.getName() : "") + " (copie)")
                    .code(buildDuplicatedCode(dto.getCode()))
                    .type(dto.getType())
                    .capacity(dto.getCapacity())
                    .status(IEnumRoomStatus.Types.AVAILABLE)
                    .build();

            service.create(copy);
            loadRooms();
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
        return base + "-" + suffix;
    }

    public void openDetailsDialog(RoomMinDto dto) {
        new RoomDetailsViewDialog(fetchFull(dto)).open();
    }

    public void updateRoom(RoomMinDto dto) {
        new UpdateRoomDialog(this, service, fetchFull(dto), this::loadRooms).open();
    }

    public void openUpdateDialog(RoomMinDto dto) {
        updateRoom(dto);
    }

    private RoomDto fetchFull(RoomMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load room {} details", dto.getId(), e);
        }
        return RoomDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .type(dto.getType())
                .capacity(dto.getCapacity())
                .status(dto.getStatus())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("room.view.title");
    }
}