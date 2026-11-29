package eu.isygoit.ui.edyra.studio.views.academic.parent;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.academic.parent.dialog.*;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EDYRA Studio — Gestion des parents (pagination côté serveur).
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/parents", layout = EdyraStudioMainLayout.class)
@PermitAll
public class ParentView extends AbstractPaginatedView<ParentMinDto> {

    private final ParentFacadeServiceApi service;
    private final StudentFacadeServiceApi studentService;
    private final java.util.Map<Long, byte[]> photoCache = StudioGridColumns.newPhotoCache();

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Autowired
    public ParentView(ParentFacadeServiceApi service, StudentFacadeServiceApi studentService) {
        this.service = service;
        this.studentService = studentService;
        initPaginatedView();
    }

    private static String join(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    @Override
    protected PaginatedResponseDto<ParentMinDto> fetchPage(int page, int size) {
        var response = service.findAll(page, size);
        return response != null ? response.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends ParentMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var response = service.findAllFilteredByCriteria(criteria, page, size);
        return response != null ? response.getBody() : null;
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
    protected Component renderItem(ParentMinDto item) {
        return new ParentCard(this, item, service, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<ParentMinDto> grid) {
        StudioGridColumns.photoColumn(grid, p -> join(p.getFirstName(), p.getLastName()), ParentMinDto::getId,
                this::downloadPhoto, photoCache);
        grid.addColumn(ParentMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true).setSortable(true);
        grid.addColumn(p -> join(p.getFirstName(), p.getLastName())).setHeader(I18n.t("grid.col.name"))
                .setAutoWidth(true).setFlexGrow(1).setSortable(true);
        grid.addColumn(ParentMinDto::getEmail).setHeader(I18n.t("grid.col.email")).setAutoWidth(true);
        grid.addColumn(p -> PhoneField.forDisplay(p.getPhone())).setHeader(I18n.t("grid.col.phone")).setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), ParentMinDto::getStatus, "parent.status");
        addCardActionsColumn(grid);
        return true;
    }

    private byte[] downloadPhoto(Long id) {
        try {
            var response = service.downloadImage(id);
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
        } catch (Exception e) {
            log.debug("No photo for parent {}", id, e);
        }
        return null;
    }

    @Override
    protected boolean matchesSearch(ParentMinDto s, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(s.getFirstName(), lower)
                || contains(s.getLastName(), lower)
                || contains(s.getEmail(), lower)
                || contains(s.getPhone(), lower)
                || contains(s.getCode(), lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateParentDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"parent-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "status", IEnumEnabledBinaryStatus.Types.class,
                        "preferredLanguage", IEnumLanguage.Types.class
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
        return "parent.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "parent.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "parent.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "parent.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "parent.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "parent.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.USER;
    }

    @Override
    protected String getLoadErrorKey() {
        return "parent.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("parent.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteParent(ParentMinDto dto) {
        new DeleteParentDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(ParentMinDto dto) {
        new ParentDetailsViewDialog(fetchFull(dto), service).open();
    }

    public void openChildrenDialog(ParentMinDto dto) {
        List<StudentMinDto> children = List.of();
        boolean failed = false;
        try {
            var response = service.getChildren(dto.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                children = response.getBody();
            } else {
                failed = true;
            }
        } catch (Exception e) {
            log.warn("Cannot load the children of parent {}", dto.getId(), e);
            failed = true;
        }
        new ParentChildrenDialog(dto, children, failed, studentService).open();
    }

    public void openUpdateDialog(ParentMinDto dto) {
        new UpdateParentDialog(this, service, fetchFull(dto), this::refresh).open();
    }

    private ParentDto fetchFull(ParentMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load parent {} details", dto.getId(), e);
        }
        return ParentDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .status(dto.getStatus())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .imagePath(dto.getImagePath())
                .originalFileName(dto.getOriginalFileName())
                .build();
    }
}