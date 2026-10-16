package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.VaadinSession;
import eu.isygoit.i18n.I18n;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Cards / table switch for the panels that render their own card container (the administration and compliance
 * panels). The paginated views get the same behaviour from {@code AbstractPaginatedView}.
 *
 * <p>The table shows the same items as the cards. Its actions column reuses the button bar of each item's card, so
 * the actions, icons, tooltips and visibility rules stay defined in one place: the card. The chosen mode is kept
 * per panel in the Vaadin session.
 */
public final class PilotCardTable<T> {

    private final Div cardsContainer;
    private final String modeKey;
    private final Grid<T> grid = new Grid<>();
    private final Div switchHost = new Div();

    private boolean supported;
    private boolean tableMode;
    private Button cardsButton;
    private Button tableButton;
    private Runnable onModeChange = () -> {
    };

    /**
     * @param cardsContainer the container the panel fills with cards
     * @param modeKey        unique key of the panel, to remember its mode
     */
    public PilotCardTable(Div cardsContainer, String modeKey) {
        this.cardsContainer = cardsContainer;
        this.modeKey = "view-mode:" + modeKey;
        this.grid.setVisible(false);
    }

    private static Component findByClass(Component root, String cssClass) {
        if (root.getElement().getClassList().contains(cssClass)) {
            return root;
        }
        for (Component child : root.getChildren().toList()) {
            Component found = findByClass(child, cssClass);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /**
     * Declares the columns; the switch only exists when {@code configurer} returns {@code true}. The grid is added
     * right after the cards container by the caller (see {@link #grid()}).
     */
    public boolean configure(Predicate<Grid<T>> configurer, Runnable onModeChange) {
        this.onModeChange = onModeChange;
        supported = configurer.test(grid);
        if (!supported) {
            return false;
        }
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setAllRowsVisible(true);
        grid.setWidthFull();
        grid.addClassName("management-grid");
        grid.setVisible(false);
        Object saved = VaadinSession.getCurrent() == null ? null : VaadinSession.getCurrent().getAttribute(modeKey);
        tableMode = "table".equals(saved);

        cardsButton = modeButton(VaadinIcon.GRID_BIG_O, "common.view.cards", false);
        tableButton = modeButton(VaadinIcon.LIST, "common.view.table", true);
        switchHost.addClassName("view-mode-switch");
        switchHost.add(cardsButton, tableButton);
        refreshButtons();
        return true;
    }

    public Grid<T> grid() {
        return grid;
    }

    /**
     * The switch to put in the toolbar, empty when the panel has no table.
     */
    public Component modeSwitch() {
        return switchHost;
    }

    public boolean isSupported() {
        return supported;
    }

    /**
     * Shows the items as cards or as rows; an empty list shows the empty state in both modes.
     */
    public void render(List<T> items, Function<T, Component> cardFactory, Component emptyState) {
        cardsContainer.removeAll();
        boolean asTable = supported && tableMode && !items.isEmpty();
        if (items.isEmpty()) {
            cardsContainer.add(emptyState);
        } else if (asTable) {
            grid.setItems(items);
        } else {
            items.forEach(item -> cardsContainer.add(cardFactory.apply(item)));
        }
        cardsContainer.setVisible(!asTable);
        if (supported) {
            grid.setVisible(asTable);
        }
    }

    /**
     * Actions column made of the buttons of the item's card.
     */
    public Grid.Column<T> cardActionsColumn(Function<T, Component> cardFactory) {
        return grid.addComponentColumn(item -> {
            Div cell = new Div();
            cell.addClassName("management-grid__actions");
            Component bar = findByClass(cardFactory.apply(item), "wams-card__button-bar");
            if (bar != null) {
                bar.getElement().removeFromParent();
                cell.add(bar);
            }
            return cell;
        }).setHeader("").setAutoWidth(true).setFlexGrow(0);
    }

    private Button modeButton(VaadinIcon icon, String labelKey, boolean table) {
        Button button = new Button(icon.create());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        button.addClassName("view-mode-switch__button");
        button.setTooltipText(I18n.t(labelKey));
        button.setAriaLabel(I18n.t(labelKey));
        button.addClickListener(e -> {
            if (tableMode != table) {
                tableMode = table;
                if (VaadinSession.getCurrent() != null) {
                    VaadinSession.getCurrent().setAttribute(modeKey, table ? "table" : "cards");
                }
                refreshButtons();
                onModeChange.run();
            }
        });
        return button;
    }

    private void refreshButtons() {
        cardsButton.getElement().setAttribute("aria-pressed", String.valueOf(!tableMode));
        tableButton.getElement().setAttribute("aria-pressed", String.valueOf(tableMode));
        cardsButton.setClassName("view-mode-switch__button--active", !tableMode);
        tableButton.setClassName("view-mode-switch__button--active", tableMode);
    }
}
