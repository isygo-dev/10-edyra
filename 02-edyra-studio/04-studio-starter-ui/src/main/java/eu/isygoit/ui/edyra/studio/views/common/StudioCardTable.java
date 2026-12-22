package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import eu.isygoit.ui.common.component.ManagementGridSupport;
import eu.isygoit.ui.common.component.ManagementViewModeSwitch;
import eu.isygoit.ui.common.component.PagerBar;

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
public final class StudioCardTable<T> {

    /**
     * Items per page, for the cards and the table alike.
     */
    public static final int PAGE_SIZE = 20;
    private final Div cardsContainer;
    private final Grid<T> grid = new Grid<>();
    private final ManagementViewModeSwitch modeSwitch;
    private List<T> allItems = List.of();
    private Function<T, Component> cardFactory;
    private Component emptyState;
    private int page;
    private boolean supported;
    private boolean tableMode;
    private Runnable onModeChange = () -> {
    };
    /**
     * @param cardsContainer the container the panel fills with cards
     * @param modeKey        unique key of the panel, to remember its mode
     */
    public StudioCardTable(Div cardsContainer, String modeKey) {
        this.cardsContainer = cardsContainer;
        this.modeSwitch = new ManagementViewModeSwitch(modeKey, table -> {
            tableMode = table;
            onModeChange.run();
        });
        this.modeSwitch.setVisible(false);
        this.grid.setVisible(false);
    }    private final PagerBar pager = new PagerBar(this::goToPage);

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
        modeSwitch.setVisible(supported);
        if (!supported) {
            return false;
        }
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setAllRowsVisible(true);
        grid.setWidthFull();
        grid.addClassName("management-grid");
        grid.setVisible(false);
        tableMode = modeSwitch.isTableMode();
        return true;
    }

    public Grid<T> grid() {
        return grid;
    }

    /**
     * The switch to put in the toolbar, hidden when the panel has no table.
     */
    public Component modeSwitch() {
        return modeSwitch;
    }

    public boolean isSupported() {
        return supported;
    }

    /**
     * Shows the items as cards or as rows; an empty list shows the empty state in both modes.
     */
    public void render(List<T> items, Function<T, Component> cardFactory, Component emptyState) {
        this.allItems = items;
        this.cardFactory = cardFactory;
        this.emptyState = emptyState;
        int pages = Math.max(1, (int) Math.ceil(items.size() / (double) PAGE_SIZE));
        page = Math.min(page, pages - 1);
        draw();
    }

    private void goToPage(int target) {
        page = target;
        draw();
    }

    /**
     * Draws the current page of the items and updates the pager with the total record count.
     */
    private void draw() {
        cardsContainer.removeAll();
        boolean asTable = supported && tableMode && !allItems.isEmpty();
        int from = Math.min(page * PAGE_SIZE, allItems.size());
        List<T> pageItems = allItems.subList(from, Math.min(allItems.size(), from + PAGE_SIZE));
        if (allItems.isEmpty()) {
            cardsContainer.add(emptyState);
        } else if (asTable) {
            grid.setItems(pageItems);
        } else {
            pageItems.forEach(item -> cardsContainer.add(cardFactory.apply(item)));
        }
        cardsContainer.setVisible(!asTable);
        if (supported) {
            grid.setVisible(asTable);
        }
        attachPager();
        pager.update(page, PAGE_SIZE, allItems.size());
    }

    /**
     * Puts the pager right after the cards (and the table) the first time it is needed.
     */
    private void attachPager() {
        if (pager.getParent().isPresent()) {
            return;
        }
        cardsContainer.getParent().ifPresent(parent -> {
            var element = parent.getElement();
            int index = Math.max(element.indexOfChild(cardsContainer.getElement()),
                    element.indexOfChild(grid.getElement()));
            element.insertChild(index + 1, pager.getElement());
        });
    }

    /**
     * Actions column made of the buttons of the item's card.
     */
    public Grid.Column<T> cardActionsColumn(Function<T, Component> cardFactory) {
        return grid.addComponentColumn(item -> {
            Component bar = findByClass(cardFactory.apply(item), "wams-card__button-bar");
            List<Component> actions = bar == null ? List.of() : bar.getChildren().toList();
            return ManagementGridSupport.buildActionsCell(actions);
        }).setHeader("").setAutoWidth(true).setFlexGrow(0);
    }




}
