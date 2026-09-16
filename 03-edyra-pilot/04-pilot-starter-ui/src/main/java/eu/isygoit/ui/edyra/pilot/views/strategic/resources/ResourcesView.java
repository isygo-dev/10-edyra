package eu.isygoit.ui.edyra.pilot.views.strategic.resources;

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
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.filters.FilterBar;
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

    // ─── Filter state — owned by FilterBar via the listeners below ─
    private IEnumResourceCategory.Types selectedCategory;
    private IEnumResourceStatus.Types selectedStatus;

    // ─── Data ──────────────────────────────────────────────────────
    private List<ResourceDto> allResources = new ArrayList<>();
    private List<ResourceDto> currentResources = new ArrayList<>();

    @Autowired
    public ResourcesView(ResourceService service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("resources-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("resource.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("resource.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildFilterBar());
        panel.add(buildToolbar());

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
    // Toolbar — same construction as BaseAdministrationPanel.buildToolbar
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
    // Filter bar — FilterBar component, NOT a raw HorizontalLayout.
    // Its own structure and .panel__filters styling come from the shared
    // component, exactly like BaseAdministrationPanel uses it.
    // ==================================================================

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::loadResources);

        bar.addEnumFilter("resource.filter.category",
                IEnumResourceCategory.Types.values(),
                cat -> I18n.t("resource.category." + cat.name()),
                v -> {
                    selectedCategory = v;
                    filterResources();
                });

        bar.addEnumFilter("resource.filter.status",
                IEnumResourceStatus.Types.values(),
                status -> I18n.t("resource.status." + status.name()),
                v -> {
                    selectedStatus = v;
                    filterResources();
                });

        return bar;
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

        currentResources = allResources.stream()
                .filter(r -> {
                    if (search != null && !search.isEmpty()) {
                        String lower = search.toLowerCase();
                        return r.getName().toLowerCase().contains(lower) ||
                                r.getCode().toLowerCase().contains(lower);
                    }
                    return true;
                })
                .filter(r -> selectedCategory == null || r.getCategory() == selectedCategory)
                .filter(r -> selectedStatus == null || r.getStatus() == selectedStatus)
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
        cardsContainer.setClassName("is-loading", show);
        createBtn.setEnabled(!show);
    }

    // ==================================================================
    // Actions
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