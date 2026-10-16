package eu.isygoit.ui.edyra.pilot.views.academic.room;

import com.vaadin.flow.component.AttachEvent;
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
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class RoomCard extends BaseCard<RoomView, Void> {

    private final RoomMinDto room;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private Span titleSpan;
    private Span statusChip;
    private ContextMenu currentContextMenu;

    public RoomCard(RoomView parentView, RoomMinDto room, Runnable onRefresh) {
        super(parentView, null);
        this.room = room;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        String displayName = nz(room.getCode()) + " - " + nz(room.getName());
        titleSpan = buildTitleSpan(displayName, displayName);

        statusChip = room.getStatus() != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                room.getStatus(), "room.status")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");

        left.add(titleSpan, statusChip);
        return left;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("room.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(room));

        Button editBtn = createEditButton(I18n.t("room.card.edit.tooltip"),
                () -> parentView.updateRoom(room));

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

        bodyContainer.add(createIconRow(VaadinIcon.USERS, I18n.t("room.card.capacity"),
                room.getCapacity() != null ? String.valueOf(room.getCapacity()) : "-"));
        bodyContainer.add(createIconRow(VaadinIcon.COGS, I18n.t("room.card.type"),
                room.getType() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(room.getType(), "room.type")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN")));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        return createIconRow(icon, label, new Span(value != null ? value : ""));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, Component value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");
        value.addClassName("edyra-academic-room-room-card-value-span-35f8f43");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    /* ==================================================================
     * Context menu
     * ================================================================== */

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

        // Change status submenu — enum-typed click handlers
        MenuItem statusItem = contextMenu.addItem(I18n.t("room.card.menu.change.status"));
        statusItem.getSubMenu().addItem(I18n.t("room.status.AVAILABLE"),
                e -> parentView.changeStatus(room, IEnumRoomStatus.Types.AVAILABLE));
        statusItem.getSubMenu().addItem(I18n.t("room.status.OCCUPIED"),
                e -> parentView.changeStatus(room, IEnumRoomStatus.Types.OCCUPIED));
        statusItem.getSubMenu().addItem(I18n.t("room.status.UNDER_MAINTENANCE"),
                e -> parentView.changeStatus(room, IEnumRoomStatus.Types.UNDER_MAINTENANCE));
        statusItem.getSubMenu().addItem(I18n.t("room.status.CLOSED"),
                e -> parentView.changeStatus(room, IEnumRoomStatus.Types.CLOSED));

        // Book (simulated)
        MenuItem bookItem = createMenuItem(contextMenu, VaadinIcon.CALENDAR, I18n.t("room.card.menu.book"));
        bookItem.addClickListener(e -> Notification.show(I18n.t("room.card.menu.book.notif", room.getName()),
                        5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS));
    }

    private MenuItem createMenuItem(ContextMenu menu, VaadinIcon icon, String label) {
        HorizontalLayout layout = new HorizontalLayout(icon.create(), new Span(label));
        layout.setSpacing(true);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return menu.addItem(layout);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, room.getCode());
    }
}
