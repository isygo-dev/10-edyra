package eu.isygoit.ui.edyra.studio.views.strategy.resources;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog.CreateResourceDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog.DeleteResourceDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog.ResourceDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.resources.dialog.UpdateResourceDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EDYRA Studio — Ressources (pagination côté serveur).
 *
 * <p>Structure alignée sur les autres vues : header, toolbar, FilterBar
 * metadata-driven, pagination Material-UI rounded, grille de cartes.
 *
 * <p>Metadata-driven filter bar. Two enum criteria ({@code category} and
 * {@code status}) share the nested simple name {@code "Types"}, so
 * per-field hints disambiguate them.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/resources", layout = EdyraStudioMainLayout.class)
@PermitAll
public class ResourcesView extends AbstractPaginatedView<ResourceMinDto> {

    private final ResourceServiceApi service;

    @Autowired
    public ResourcesView(ResourceServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract — fetch / render / filter / create
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<ResourceMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends ResourceMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = service.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Map<String, String> fetchCriteriaMetadata() {
        try {
            var response = service.getAnnotatedCriteria();
            if (response != null && response.getBody() != null) {
                LinkedHashMap<String, String> ordered = new LinkedHashMap<>(response.getBody().size());
                for (CriteriaFieldDto field : response.getBody()) {
                    ordered.put(field.name(), field.type());
                }
                return ordered;
            }
        } catch (Exception e) {
            log.warn("Cannot load criteria metadata", e);
        }
        return new LinkedHashMap<>();
    }

    @Override
    protected Component renderItem(ResourceMinDto item) {
        return new ResourceCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<ResourceMinDto> grid) {
        grid.addColumn(ResourceMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(ResourceMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.category"), ResourceMinDto::getCategory,
                "resource.category");
        grid.addColumn(r -> (r.getQuantity() == null ? "-" : r.getQuantity())
                        + (r.getUnit() == null ? "" : " " + r.getUnit()))
                .setHeader(I18n.t("grid.col.quantity")).setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), ResourceMinDto::getStatus, "resource.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(ResourceMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(r.getName(), lower)
                || contains(r.getCode(), lower)
                || contains(r.getSubCategory(), lower);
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

    /**
     * Metadata-driven filter bar.
     * <p>
     * Two enum criteria share the nested simple name {@code "Types"}, so
     * per-field hints disambiguate them. {@code code}, {@code name} and
     * {@code subCategory} are plain strings (TextField).
     */
    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "category", IEnumResourceCategory.Types.class,
                        "status", IEnumResourceStatus.Types.class
                ));
        bar.setOnApply(this::applyCriteria);
        bar.setOnClear(this::clearCriteria);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "resource.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "resource.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "resource.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "resource.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "resource.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "resource.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CUBE;
    }

    @Override
    protected String getLoadErrorKey() {
        return "resource.load.error";
    }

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