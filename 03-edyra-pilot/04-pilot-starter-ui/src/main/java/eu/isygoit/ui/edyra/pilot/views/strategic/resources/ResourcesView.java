package eu.isygoit.ui.edyra.pilot.views.strategic.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.CreateResourceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.DeleteResourceDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.ResourceDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog.UpdateResourceDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * EDYRA Pilot — Ressources (pagination côté serveur).
 *
 * <p>Structure alignée sur {@link eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView} :
 * <ul>
 *     <li>{@code administration-header} → titre + sous-titre</li>
 *     <li>{@code admin-panel} → toolbar + FilterBar + pagination + grille</li>
 *     <li>{@code administration-toolbar} → searchField à gauche, createButton à droite</li>
 *     <li>{@code FilterBar} → catégorie + statut (composant partagé)</li>
 *     <li>Pagination Material‑UI rounded héritée de {@link AbstractPaginatedView}</li>
 * </ul>
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/resources", layout = EdyraPilotMainLayout.class)
@PermitAll
public class ResourcesView extends AbstractPaginatedView<ResourceMinDto> {

    private final ResourceServiceApi service;

    // ─── Additional filter state (page‑local) ──────────────────────
    private IEnumResourceCategory.Types selectedCategory;
    private IEnumResourceStatus.Types   selectedStatus;

    @Autowired
    public ResourcesView(ResourceServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<ResourceMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(ResourceMinDto item) {
        return new ResourceCard(this, item, this::refresh);
    }

    @Override
    protected boolean matchesSearch(ResourceMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(r.getName(), lower)
                || contains(r.getCode(), lower)
                || contains(r.getSubCategory(), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(ResourceMinDto r) {
        if (selectedCategory != null && r.getCategory() != selectedCategory) return false;
        if (selectedStatus   != null && r.getStatus()   != selectedStatus)   return false;
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateResourceDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"resources-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.addEnumFilter("resource.filter.category",
                IEnumResourceCategory.Types.values(),
                cat -> I18n.t("resource.category." + cat.name()),
                v -> { selectedCategory = v; applyLocalFilter(); });

        bar.addEnumFilter("resource.filter.status",
                IEnumResourceStatus.Types.values(),
                status -> I18n.t("resource.status." + status.name()),
                v -> { selectedStatus = v; applyLocalFilter(); });

        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override protected String getTitleKey()             { return "resource.view.title"; }
    @Override protected String getSubtitleKey()          { return "resource.view.subtitle"; }
    @Override protected String getCreateButtonKey()      { return "resource.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "resource.search.placeholder"; }
    @Override protected String getEmptyTitleKey()        { return "resource.empty.title"; }
    @Override protected String getEmptyDescriptionKey()  { return "resource.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon()        { return VaadinIcon.CUBE; }

    @Override protected String getLoadErrorKey()         { return "resource.load.error"; }

    @Override
    public String getPageTitle() {
        return I18n.t("resource.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void openDetailsDialog(ResourceMinDto dto) {
        new ResourceDetailsViewDialog(fetchFull(dto)).open();
    }

    public void deleteResource(ResourceMinDto dto) {
        new DeleteResourceDialog(this, service, dto, this::refresh).open();
    }

    public void openUpdateDialog(ResourceMinDto dto) {
        new UpdateResourceDialog(this, service, fetchFull(dto), this::refresh).open();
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
}