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
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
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

/**
 * EDYRA PILOT — Ressources.
 *
 * <p>Structure alignée sur {@code SettingsView} :
 * <ul>
 *     <li>{@code administration-header} → titre + sous-titre</li>
 *     <li>{@code admin-panel} → conteneur toolbar + filtres + grille</li>
 *     <li>{@code administration-toolbar} → recherche + action principale</li>
 *     <li>Aucun padding / spacing Vaadin — la mise en page vient du CSS partagé</li>
 * </ul>
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/resources", layout = EdyraPilotMainLayout.class)
@PermitAll
public class ResourcesView extends ManagementVerticalView implements HasDynamicTitle {

    /**
     * API only — plus de dépendance directe à ResourceServiceApi,
     * conformément au contrat exposé par SettingsView.
     */
    private final ResourceServiceApi service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("resource.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

    // ─── Filter state ──────────────────────────────────────────────
    private IEnumResourceCategory.Types selectedCategory;
    private IEnumResourceStatus.Types selectedStatus;

    // ─── Data ──────────────────────────────────────────────────────
    private List<ResourceMinDto> allResources = new ArrayList<>();
    private List<ResourceMinDto> currentResources = new ArrayList<>();

    @Autowired
    public ResourcesView(ResourceServiceApi service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("resources-view");

        // ─── Header — identique à SettingsView ──────────────────────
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
    // Toolbar — même contrat que SettingsView (search + action principale)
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
        createBtn.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
        createBtn.addClickListener(e -> new CreateResourceDialog(this, service, this::loadResources).open());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createBtn);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ==================================================================
    // Filter bar — composant FilterBar partagé, mêmes enums que le DTO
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
            var response = service.findAllList();
            allResources = response.getBody() != null ? response.getBody() : new ArrayList<>();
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
                .filter(r -> matchesSearch(r, search))
                .filter(r -> selectedCategory == null || r.getCategory() == selectedCategory)
                .filter(r -> selectedStatus == null || r.getStatus() == selectedStatus)
                .collect(Collectors.toList());

        renderCards();
    }

    private boolean matchesSearch(ResourceMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(r.getName(), lower)
                || contains(r.getCode(), lower)
                || contains(r.getSubCategory(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();
        if (currentResources.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (ResourceMinDto dto : currentResources) {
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

    public void openDetailsDialog(ResourceMinDto dto) {
        new ResourceDetailsViewDialog(fetchFull(dto)).open();
    }

    public void deleteResource(ResourceMinDto dto) {
        new DeleteResourceDialog(this, service, dto, this::loadResources).open();
    }

    public void openUpdateDialog(ResourceMinDto dto) {
        new UpdateResourceDialog(this, service, fetchFull(dto), this::loadResources).open();
    }

    private ResourceDto fetchFull(ResourceMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load resource {} details", dto.getId(), e);
        }
        return ResourceDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .category(dto.getCategory())
                .subCategory(dto.getSubCategory())
                .status(dto.getStatus())
                .quantity(dto.getQuantity())
                .unit(dto.getUnit())
                .serviceId(dto.getServiceId())
                .classId(dto.getClassId())
                .build();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("resource.view.title");
    }
}