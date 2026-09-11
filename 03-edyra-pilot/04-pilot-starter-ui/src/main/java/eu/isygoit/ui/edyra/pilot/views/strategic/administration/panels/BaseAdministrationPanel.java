package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panneau générique pour la gestion des entités (années, niveaux, périodes, règlements).
 *
 * @param <T> Type de l'entité DTO
 */
public abstract class BaseAdministrationPanel<T> extends VerticalLayout {

    protected final Div cardsContainer = new Div();
    protected final TextField searchField = new TextField();
    protected final ProgressBar loadingBar = new ProgressBar();
    protected final Button addButton;
    protected final Runnable onRefreshCallback;
    public List<T> currentItems = new ArrayList<>();
    protected List<T> allItems = new ArrayList<>();

    public BaseAdministrationPanel(Runnable onRefreshCallback) {
        this.onRefreshCallback = onRefreshCallback;
        setPadding(true);
        setSpacing(true);
        setWidthFull();

        // Add button built first — the toolbar references it
        addButton = new Button(getAddButtonLabel(), new Icon(VaadinIcon.PLUS_CIRCLE));
        addButton.addClassName("toolbar-add-btn");
        addButton.addClickListener(e -> openCreateDialog());

        // Toolbar uses addButton + searchField
        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        // Cards container
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        // Loading bar
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Search field — same label-based shape as the additional filters,
        // so the whole toolbar renders on a single visual row.
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(getSearchPlaceholder());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());
    }

    // ----------------------------------------------------------------
    // Toolbar
    // ----------------------------------------------------------------

    protected HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        // END aligns the bottom of each field — i.e. the inputs, since
        // Vaadin renders the label above the input. This keeps the search
        // field, all filter combos, and the add button on the same baseline.
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        searchField.setWidth("220px");
        searchField.addClassName("toolbar-search");

        // Left cluster — search + optional filters
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(Alignment.END);
        left.setSpacing(true);
        left.setPadding(false);
        left.addClassName("toolbar-left");
        left.add(searchField);

        Component extraFilters = buildAdditionalFilters();
        if (extraFilters != null) {
            left.add(extraFilters);
        }

        // Right cluster — add button, bottom-aligned so it sits on the
        // same row as the inputs.
        HorizontalLayout right = new HorizontalLayout(addButton);
        right.setAlignItems(Alignment.END);
        right.setPadding(false);
        right.addClassName("toolbar-right");

        toolbar.add(left, right);
        return toolbar;
    }

    /**
     * Optional hook for subclasses that need extra filter controls on the
     * toolbar (e.g. group / cycle / status combos).
     * <p>
     * Return {@code null} (the default) to keep the toolbar as-is.
     * The returned component is appended to the left side of the toolbar,
     * next to the search field. Use {@code setAlignItems(Alignment.END)}
     * inside the returned component so its fields line up with the search
     * field.
     */
    protected Component buildAdditionalFilters() {
        return null;
    }

    // ----------------------------------------------------------------
    // Refresh & filtering
    // ----------------------------------------------------------------

    public void refresh() {
        showLoading(true);
        try {
            allItems = fetchItems();
            filterItems();
            if (onRefreshCallback != null) {
                onRefreshCallback.run();
            }
        } catch (Exception e) {
            showError(getLoadErrorMessage() + " : " + e.getMessage());
        } finally {
            showLoading(false);
        }
    }

    protected void filterItems() {
        String search = searchField.getValue();
        if (search == null || search.isEmpty()) {
            currentItems = new ArrayList<>(allItems);
        } else {
            String lower = search.toLowerCase();
            currentItems = allItems.stream()
                    .filter(item -> getSearchKey(item).toLowerCase().contains(lower))
                    .collect(Collectors.toList());
        }
        renderCards();
    }

    protected void renderCards() {
        cardsContainer.removeAll();
        if (currentItems.isEmpty()) {
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            empty.add(new H4(I18n.t("common.empty.title")),
                    new Paragraph(I18n.t("common.empty.description")));
            cardsContainer.add(empty);
            return;
        }
        for (T item : currentItems) {
            cardsContainer.add(createCard(item));
        }
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        addButton.setEnabled(!show);
    }

    protected void showError(String message) {
        com.vaadin.flow.component.notification.Notification.show(message, 6000,
                        com.vaadin.flow.component.notification.Notification.Position.BOTTOM_END)
                .addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_ERROR);
    }

    // ---- Abstract methods ----

    protected abstract String getSearchPlaceholder();

    protected abstract String getAddButtonLabel();

    protected abstract String getLoadErrorMessage();

    protected abstract List<T> fetchItems();

    protected abstract String getSearchKey(T item);

    protected abstract Component createCard(T item);

    protected abstract void openCreateDialog();

    public abstract void deleteItem(T item);

    public abstract void updateItem(T item);

    public abstract void viewItem(T item);
}