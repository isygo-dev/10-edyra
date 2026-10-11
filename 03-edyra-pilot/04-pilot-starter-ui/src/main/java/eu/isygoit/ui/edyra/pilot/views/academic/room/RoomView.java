package eu.isygoit.ui.edyra.pilot.views.academic.room;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.CreateRoomDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.DeleteRoomDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.RoomDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.dialog.UpdateRoomDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/**
 * EDYRA Pilot — Gestion des salles (pagination côté serveur).
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/rooms", layout = EdyraPilotMainLayout.class)
@PermitAll
public class RoomView extends AbstractPaginatedView<RoomMinDto> {

    private final RoomServiceApi service;

    // ─── Additional filter state (page‑local) ──────────────────────
    private IEnumRoomType.Types currentType;
    private IEnumRoomStatus.Types currentStatus;

    @Autowired
    public RoomView(RoomServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<RoomMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(RoomMinDto item) {
        return new RoomCard(this, item, this::refresh);
    }

    @Override
    protected boolean matchesSearch(RoomMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(r.getName(), lower)
                || contains(r.getCode(), lower)
                || contains(r.getType() != null ? r.getType().name() : null, lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(RoomMinDto r) {
        if (currentType != null && r.getType() != currentType) return false;
        if (currentStatus != null && r.getStatus() != currentStatus) return false;
        return true;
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

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.addEnumFilter("room.view.filter.type",
                IEnumRoomType.Types.values(),
                t -> I18n.t("room.type." + t.name()),
                v -> { currentType = v; applyLocalFilter(); });

        bar.addEnumFilter("room.view.filter.status",
                IEnumRoomStatus.Types.values(),
                s -> I18n.t("room.status." + s.name()),
                v -> { currentStatus = v; applyLocalFilter(); });

        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override protected String getTitleKey()             { return "room.view.title"; }
    @Override protected String getSubtitleKey()          { return "room.view.subtitle"; }
    @Override protected String getCreateButtonKey()      { return "room.view.create.button"; }
    @Override protected String getSearchPlaceholderKey() { return "room.view.search.placeholder"; }
    @Override protected String getEmptyTitleKey()        { return "room.view.empty.title"; }
    @Override protected String getEmptyDescriptionKey()  { return "room.view.empty.description"; }
    @Override protected VaadinIcon getEmptyIcon()        { return VaadinIcon.BUILDING; }

    @Override protected String getLoadErrorKey()         { return "room.view.load.error"; }

    @Override
    public String getPageTitle() {
        return I18n.t("room.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  View‑level actions (invoked from RoomCard)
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