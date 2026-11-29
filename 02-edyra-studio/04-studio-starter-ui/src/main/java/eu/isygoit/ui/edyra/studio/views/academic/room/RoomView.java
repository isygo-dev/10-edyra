package eu.isygoit.ui.edyra.studio.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.academic.room.dialog.CreateRoomDialog;
import eu.isygoit.ui.edyra.studio.views.academic.room.dialog.DeleteRoomDialog;
import eu.isygoit.ui.edyra.studio.views.academic.room.dialog.RoomDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.academic.room.dialog.UpdateRoomDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * EDYRA Studio — Gestion des salles (pagination côté serveur).
 * <p>
 * Metadata-driven filter bar. Two enum criteria ({@code type} and
 * {@code status}) share the nested simple name {@code "Types"}, so
 * per-field hints disambiguate them. {@code capacity} renders as an
 * IntegerField with step buttons.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/rooms", layout = EdyraStudioMainLayout.class)
@PermitAll
public class RoomView extends AbstractPaginatedView<RoomMinDto> {

    private final RoomServiceApi service;

    @Autowired
    public RoomView(RoomServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract — fetch / render / filter / create
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<RoomMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected PaginatedResponseDto<? extends RoomMinDto> fetchFilteredPage(
            String criteria, int page, int size) {
        var r = service.findAllFilteredByCriteria(criteria, page, size);
        return r != null ? r.getBody() : null;
    }

    /**
     * Loads the criteria metadata (field name → field type) used by the
     * metadata-driven {@link FilterBar}.
     *
     * <p><b>Ordering.</b> The backend returns the metadata as an ordered JSON
     * array (see {@code IMappedCrudFetchApi.getAnnotatedCriteria} and
     * {@code CriteriaHelper.getCriteriaData}). A JSON array's element order is
     * fixed by RFC 8259, so it survives any {@code ObjectMapper} configuration
     * (including {@code ORDER_MAP_ENTRIES_BY_KEYS}) and any Feign decoder.
     * The list is rebuilt here into a {@link LinkedHashMap} so {@link FilterBar}
     * — which expects a {@code Map} — iterates it in the exact order the backend
     * declared, with no risk of the order being silently lost on a re-wrap.
     *
     * @return ordered map of field name → field type simple name
     */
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
    protected Component renderItem(RoomMinDto item) {
        return new RoomCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<RoomMinDto> grid) {
        grid.addColumn(RoomMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true).setSortable(true);
        grid.addColumn(RoomMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.type"), RoomMinDto::getType, "room.type");
        grid.addColumn(RoomMinDto::getCapacity).setHeader(I18n.t("grid.col.capacity")).setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), RoomMinDto::getStatus, "room.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(RoomMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(r.getName(), lower)
                || contains(r.getCode(), lower)
                || contains(r.getType() != null ? r.getType().name() : null, lower);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateRoomDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"room-view"};
    }

    /**
     * Metadata-driven filter bar.
     * <p>
     * Two enum criteria share the nested simple name {@code "Types"}, so
     * per-field hints disambiguate them. {@code code} and {@code name} are
     * plain strings (TextField); {@code capacity} is numeric
     * (IntegerField with step buttons).
     */
    @Override
    protected Component buildAdditionalToolbar() {
        Map<String, String> criteria = fetchCriteriaMetadata();

        FilterBar bar = new FilterBar(
                criteria,
                List.of(),
                Map.of(
                        "type", IEnumRoomType.Types.class,
                        "status", IEnumRoomStatus.Types.class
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
        return "room.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "room.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "room.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "room.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "room.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "room.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.BUILDING;
    }

    @Override
    protected String getLoadErrorKey() {
        return "room.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("room.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View-level actions (invoked from RoomCard)
    // ══════════════════════════════════════════════════════════════

    public void deleteRoom(RoomMinDto dto) {
        new DeleteRoomDialog(this, service, dto, this::refresh).open();
    }

    public void changeStatus(RoomMinDto dto, IEnumRoomStatus.Types newStatus) {
        showLoading(true);
        try {
            RoomDto full = fetchFull(dto);
            full.setStatus(newStatus);
            service.update(full.getId(), full);
            refresh();
            Notification.show(I18n.t("room.status.change.success", dto.getName(),
                                    I18n.t("room.status." + newStatus.name())),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("room.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    public void duplicateRoom(RoomMinDto dto) {
        showLoading(true);
        try {
            RoomDto copy = RoomDto.builder()
                    .name((dto.getName() != null ? dto.getName() : "") + " (copie)")
                    .code(buildDuplicatedCode(dto.getCode()))
                    .type(dto.getType())
                    .capacity(dto.getCapacity())
                    .status(IEnumRoomStatus.Types.AVAILABLE)
                    .build();

            service.create(copy);
            refresh();
            Notification.show(I18n.t("room.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("room.view.load.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "ROOM";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return base + "-" + suffix;
    }

    public void openDetailsDialog(RoomMinDto dto) {
        new RoomDetailsViewDialog(fetchFull(dto)).open();
    }

    public void updateRoom(RoomMinDto dto) {
        new UpdateRoomDialog(this, service, fetchFull(dto), this::refresh).open();
    }

    public void openUpdateDialog(RoomMinDto dto) {
        updateRoom(dto);
    }

    private RoomDto fetchFull(RoomMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load room {} details", dto.getId(), e);
        }
        return RoomDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .type(dto.getType())
                .capacity(dto.getCapacity())
                .status(dto.getStatus())
                .build();
    }
}