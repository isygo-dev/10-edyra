package eu.isygoit.ui.edyra.pilot.views.strategic.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ResourceService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.CreateResourceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.DeleteResourceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.ResourceDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.UpdateResourceDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/resources", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des ressources")
@PermitAll
public class ResourcesView extends ManagementVerticalView {

    private final ResourceService service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("resource.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final ComboBox<IEnumResourceCategory.Types> categoryFilter = new ComboBox<>();
    private final ComboBox<IEnumResourceStatus.Types> statusFilter = new ComboBox<>();

    // ─── Data ──────────────────────────────────────────────────────
    private List<ResourceDto> allResources = new ArrayList<>();
    private List<ResourceDto> currentResources = new ArrayList<>();

    @Autowired
    public ResourcesView(ResourceService service) {
        this.service = service;

        setSizeFull();
        // Chrome, padding and responsive behaviour come from the shared
        // .administration-view rules — do NOT set Vaadin's own padding or
        // spacing, they would fight the container-query-driven CSS.
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("resources-view");

        // ─── Header — same markup as AdministrationView / SettingsView ─
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("resource.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("resource.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell — same structure as BaseAdministrationPanel ──
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        loadResources();
    }

    // ==================================================================
    // Toolbar — search + add, mirrors BaseAdministrationPanel
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("resource.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterResources());

        createBtn.addClassName("toolbar-add-btn");
        createBtn.addClickListener(e -> new CreateResourceDialog(this, service, this::loadResources).open());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createBtn);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Filter row — its own full-width row, below the toolbar
    // ==================================================================

    private Component buildFilterBar() {
        categoryFilter.setPlaceholder(I18n.t("resource.filter.category"));
        categoryFilter.setItems(IEnumResourceCategory.Types.values());
        categoryFilter.setItemLabelGenerator(cat -> I18n.t("resource.category." + cat.name()));
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.addValueChangeListener(e -> filterResources());

        statusFilter.setPlaceholder(I18n.t("resource.filter.status"));
        statusFilter.setItems(IEnumResourceStatus.Types.values());
        statusFilter.setItemLabelGenerator(status -> I18n.t("resource.status." + status.name()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> filterResources());

        HorizontalLayout filters = new HorizontalLayout(categoryFilter, statusFilter);
        filters.setSpacing(false);
        filters.setPadding(false);
        filters.setAlignItems(Alignment.END);
        filters.addClassName("panel__filters");
        return filters;
    }

    // ==================================================================
    // Load / Filter / Render
    // ==================================================================

    private void loadResources() {
        showLoading(true);
        try {
            allResources = service.findAll();
            filterResources();
        } catch (Exception e) {
            log.error("Erreur chargement ressources", e);
            Notification.show(I18n.t("resource.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void filterResources() {
        String search = searchField.getValue();
        IEnumResourceCategory.Types category = categoryFilter.getValue();
        IEnumResourceStatus.Types status = statusFilter.getValue();

        currentResources = allResources.stream()
                .filter(r -> {
                    if (search != null && !search.isEmpty()) {
                        String lower = search.toLowerCase();
                        return r.getName().toLowerCase().contains(lower) ||
                                r.getCode().toLowerCase().contains(lower);
                    }
                    return true;
                })
                .filter(r -> category == null || r.getCategory() == category)
                .filter(r -> status == null || r.getStatus() == status)
                .collect(Collectors.toList());

        renderCards();
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentResources.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (ResourceDto dto : currentResources) {
            cardsContainer.add(new ResourceCard(this, dto, this::loadResources));
        }
    }

    /**
     * Same markup contract as BaseAdministrationPanel.buildEmptyState so the
     * .panel__empty rules in components/_panel.scss apply without overrides.
     */
    private Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.CUBE.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("resource.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("resource.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        // Dim/disable the grid while loading — same contract as
        // BaseAdministrationPanel.showLoading. Do NOT hide the grid: the
        // .is-loading class handles the visual state.
        cardsContainer.setClassName("is-loading", show);
        createBtn.setEnabled(!show);
    }

    // ==================================================================
    // Actions appelées depuis les cartes
    // ==================================================================

    public void openDetailsDialog(ResourceDto dto) {
        new ResourceDetailsViewDialog(dto).open();
    }

    public void deleteResource(ResourceDto dto) {
        new DeleteResourceDialog(this, service, dto, this::loadResources).open();
    }

    public void openUpdateDialog(ResourceDto dto) {
        new UpdateResourceDialog(this, service, dto, this::loadResources).open();
    }
}