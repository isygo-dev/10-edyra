package eu.isygoit.ui.edyra.pilot.views.strategy.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.ResourceService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.resources.dialog.CreateResourceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.resources.dialog.DeleteResourceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.resources.dialog.UpdateResourceDialog;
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

    private final Div cardsContainer = new Div();
    private final Button createBtn = new Button(I18n.t("resource.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final TextField searchField = new TextField();
    private final ComboBox<ResourceDto.ResourceCategory> categoryFilter = new ComboBox<>();
    private final ComboBox<ResourceDto.ResourceStatus> statusFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    private List<ResourceDto> allResources = new ArrayList<>();
    private List<ResourceDto> currentResources = new ArrayList<>();

    @Autowired
    public ResourcesView(ResourceService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("resource.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        createBtn.addClickListener(e -> new CreateResourceDialog(this, service, this::loadResources).open());

        searchField.setPlaceholder(I18n.t("resource.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterResources());

        categoryFilter.setPlaceholder(I18n.t("resource.filter.category"));
        categoryFilter.setItems(ResourceDto.ResourceCategory.values());
        categoryFilter.setItemLabelGenerator(cat -> I18n.t("resource.category." + cat.name()));
        categoryFilter.addValueChangeListener(e -> filterResources());

        statusFilter.setPlaceholder(I18n.t("resource.filter.status"));
        statusFilter.setItems(ResourceDto.ResourceStatus.values());
        statusFilter.setItemLabelGenerator(status -> I18n.t("resource.status." + status.name()));
        statusFilter.addValueChangeListener(e -> filterResources());

        loadResources();
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("resource-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(Alignment.END);

        searchField.setWidth("200px");
        categoryFilter.setWidth("160px");
        statusFilter.setWidth("140px");

        leftGroup.add(searchField, categoryFilter, statusFilter);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(Alignment.END);
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(createBtn);

        toolbar.add(leftGroup, rightGroup);
        return toolbar;
    }

    private void loadResources() {
        showLoading(true);
        try {
            allResources = service.findAll();
            filterResources();
        } catch (Exception e) {
            log.error("Erreur chargement ressources", e);
            Notification.show(I18n.t("resource.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private void filterResources() {
        String search = searchField.getValue();
        ResourceDto.ResourceCategory category = categoryFilter.getValue();
        ResourceDto.ResourceStatus status = statusFilter.getValue();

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
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.CUBE.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("resource.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("resource.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            empty.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(empty);
            return;
        }
        for (ResourceDto dto : currentResources) {
            ResourceCard card = new ResourceCard(this, dto, this::loadResources);
            cardsContainer.add(card);
        }
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        createBtn.setEnabled(!show);
    }

    // ─── Actions appelées depuis les cartes ─────────────────────────────────

    public void openDetailsDialog(ResourceDto dto) {
        new eu.isygoit.ui.edyra.pilot.views.strategy.resources.dialog.ResourceDetailsViewDialog(dto).open();
    }

    public void deleteResource(ResourceDto dto) {
        new DeleteResourceDialog(this, service, dto, this::loadResources).open();
    }

    public void openUpdateDialog(ResourceDto dto) {
        new UpdateResourceDialog(this, service, dto, this::loadResources).open();
    }
}