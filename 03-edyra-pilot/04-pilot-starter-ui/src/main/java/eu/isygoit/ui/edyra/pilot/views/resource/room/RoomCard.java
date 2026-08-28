package eu.isygoit.ui.edyra.pilot.views.resource.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class RoomCard extends BaseCard<RoomView, Void> {

    private final RoomDto room;
    private final Runnable onRefresh;

    private Span titleSpan;
    private Span statusChip;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private ContextMenu currentContextMenu;

    public RoomCard(RoomView parentView, RoomDto room, Runnable onRefresh) {
        super(parentView, null);
        this.room = room;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("room-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "room-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("room-card__title-row");

        String displayName = room.getCode() + " - " + room.getName();
        titleSpan = buildTitleSpan(displayName, displayName);

        statusChip = buildStatusChip(room.getStatus().name(), room.getStatus().name());
        applyChipColor(statusChip, ChipColor.fromStatus(room.getStatus().name()));

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("room.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(room));

        Button editBtn = createEditButton(I18n.t("room.card.edit.tooltip"), () -> parentView.openUpdateDialog(room));

        Button duplicateBtn = createIconButton(VaadinIcon.COPY, I18n.t("room.card.duplicate.tooltip"));
        duplicateBtn.addClickListener(e -> parentView.duplicateRoom(room));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("room.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteRoom(room));

        Button moreBtn = createIconButton(VaadinIcon.ELLIPSIS_DOTS_V, I18n.t("room.card.more.tooltip"));
        attachContextMenu(moreBtn);

        return List.of(detailsBtn, editBtn, duplicateBtn, deleteBtn, moreBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createIconRow(VaadinIcon.BUILDING, I18n.t("room.card.building"), room.getBuilding()));
        bodyContainer.add(createIconRow(VaadinIcon.FLAG_O, I18n.t("room.card.floor"), room.getFloor()));
        bodyContainer.add(createIconRow(VaadinIcon.USERS, I18n.t("room.card.capacity"), String.valueOf(room.getCapacity())));
        bodyContainer.add(createIconRow(VaadinIcon.COGS, I18n.t("room.card.type"), room.getType()));

        // Équipements
        StringBuilder equipment = new StringBuilder();
        if (room.getHasProjector()) equipment.append("Projecteur ");
        if (room.getHasWhiteboard()) equipment.append("Tableau blanc ");
        if (room.getHasWiFi()) equipment.append("WiFi ");
        if (equipment.length() > 0) {
            bodyContainer.add(createIconRow(VaadinIcon.TOOLS, I18n.t("room.card.equipment"), equipment.toString().trim()));
        }

        if (room.getDescription() != null && !room.getDescription().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.FILE_TEXT, I18n.t("room.card.description"), room.getDescription()));
        }
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("room-card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("room-card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("room-card__row-value");
        valueSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private void attachContextMenu(Button button) {
        if (currentContextMenu != null) {
            currentContextMenu.setTarget(null);
            currentContextMenu.removeAll();
        }

        ContextMenu contextMenu = new ContextMenu();
        contextMenu.setTarget(button);
        contextMenu.setOpenOnClick(true);
        populateContextMenu(contextMenu);
        currentContextMenu = contextMenu;
    }

    private void populateContextMenu(ContextMenu contextMenu) {
        contextMenu.getItems().clear();

        // Changer le statut
        MenuItem statusItem = contextMenu.addItem(I18n.t("room.card.menu.change.status"));
        statusItem.getSubMenu().addItem(I18n.t("room.status.available"), e -> parentView.changeStatus(room, RoomDto.RoomStatus.AVAILABLE));
        statusItem.getSubMenu().addItem(I18n.t("room.status.occupied"), e -> parentView.changeStatus(room, RoomDto.RoomStatus.OCCUPIED));
        statusItem.getSubMenu().addItem(I18n.t("room.status.under_maintenance"), e -> parentView.changeStatus(room, RoomDto.RoomStatus.UNDER_MAINTENANCE));
        statusItem.getSubMenu().addItem(I18n.t("room.status.closed"), e -> parentView.changeStatus(room, RoomDto.RoomStatus.CLOSED));

        // Réserver (simulé)
        MenuItem bookItem = createMenuItem(contextMenu, VaadinIcon.CALENDAR, I18n.t("room.card.menu.book"));
        bookItem.addClickListener(e -> {
            Notification.show(I18n.t("room.card.menu.book.notif", room.getName()))
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);;
        });
    }

    private MenuItem createMenuItem(ContextMenu menu, VaadinIcon icon, String label) {
        HorizontalLayout layout = new HorizontalLayout(icon.create(), new Span(label));
        layout.setSpacing(true);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return menu.addItem(layout);
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // Rien de spécifique
    }
}