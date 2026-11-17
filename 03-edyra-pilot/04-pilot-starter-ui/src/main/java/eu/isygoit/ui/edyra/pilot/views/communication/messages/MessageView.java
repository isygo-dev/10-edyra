package eu.isygoit.ui.edyra.pilot.views.communication.messages;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.DateRangeFilter;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.CreateMessageDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.DeleteMessageDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.MessageDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.UpdateMessageDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * EDYRA Pilot — Messages (pagination côté serveur).
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/messages", layout = EdyraPilotMainLayout.class)
@PermitAll
public class MessageView extends AbstractPaginatedView<MessageMinDto> {

    private final MessageFacadeServiceApi service;
    private final RecipientGroupServiceApi recipientGroupService;
    private final StaffFacadeServiceApi staffService;
    // ─── Stats ─────────────────────────────────────────────────────
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();
    // ─── Staff code → record cache (for sender name resolution) ────
    private Map<String, StaffMinDto> staffByCode = Map.of();
    private boolean staffLookupsLoaded = false;
    // ─── Filter state ──────────────────────────────────────────────
    private IEnumMessageStatus.Types currentStatus;
    private IEnumMessagePriority.Types currentPriority;
    private IEnumMessageType.Types currentType;
    private LocalDateTime currentFrom;
    private LocalDateTime currentTo;
    // ─── Handles owned by the FilterBar ────────────────────────────
    private DateRangeFilter sendDateFilter;

    @Autowired
    public MessageView(MessageFacadeServiceApi service,
                       RecipientGroupServiceApi recipientGroupService,
                       StaffFacadeServiceApi staffService) {
        this.service = service;
        this.recipientGroupService = recipientGroupService;
        this.staffService = staffService;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<MessageMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(MessageMinDto item) {
        return new MessageCard(this, item, this::refresh);
    }

    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<MessageMinDto> grid) {
        grid.addColumn(MessageMinDto::getTitle).setHeader(I18n.t("grid.col.title")).setAutoWidth(true)
                .setFlexGrow(1).setSortable(true);
        grid.addColumn(m -> senderName(m.getSender()))
                .setHeader(I18n.t("grid.col.sender")).setAutoWidth(true);
        grid.addColumn(m -> PilotGridColumns.dateTime(m.getSendDate())).setHeader(I18n.t("grid.col.sent"))
                .setAutoWidth(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.priority"), MessageMinDto::getPriority, "message.priority");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.type"), MessageMinDto::getType, "message.type");
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.status"), MessageMinDto::getStatus, "message.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(MessageMinDto m, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(m.getTitle(), lower)
                || contains(m.getSender(), lower)
                || contains(senderName(m.getSender()), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(MessageMinDto m) {
        if (currentStatus != null && !currentStatus.equals(m.getStatus())) return false;
        if (currentPriority != null && !currentPriority.equals(m.getPriority())) return false;
        if (currentType != null && !currentType.equals(m.getType())) return false;
        if (currentFrom != null && (m.getSendDate() == null || m.getSendDate().isBefore(currentFrom))) return false;
        if (currentTo != null && (m.getSendDate() == null || m.getSendDate().isAfter(currentTo))) return false;
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateMessageDialog(this, service, recipientGroupService, staffService, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Sender name resolution (used by the grid, search, card)
    // ══════════════════════════════════════════════════════════════

    /**
     * Resolves a stored {@code sender} value to {@code firstName lastName (CODE)}.
     * Uses a localized unavailable-name label when the code has no matching staff row.
     */
    public String senderName(String code) {
        if (code == null || code.isBlank()) return null;
        ensureStaffLookups();
        StaffMinDto s = staffByCode.get(code);
        String first = s == null || s.getFirstName() == null ? "" : s.getFirstName();
        String last = s == null || s.getLastName() == null ? "" : s.getLastName();
        String name = (first + " " + last).trim();
        return (name.isEmpty() ? I18n.t("message.sender.unknown") : name) + " (" + code + ")";
    }

    private void ensureStaffLookups() {
        if (staffLookupsLoaded) return;
        staffLookupsLoaded = true;
        if (staffService == null) return;
        try {
            var r = staffService.findAllList();
            if (r != null && r.getBody() != null) {
                staffByCode = r.getBody().stream()
                        .filter(s -> s.getCode() != null)
                        .collect(Collectors.toMap(StaffMinDto::getCode, s -> s, (a, b) -> a));
            }
        } catch (Exception e) {
            log.warn("Cannot load staff for sender name resolution", e);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks — stats + filter bar
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"message-view"};
    }

    @Override
    protected Component buildPreToolbarContent() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
        return statsContainer;
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.addEnumFilter("message.filter.status", IEnumMessageStatus.Types.values(),
                s -> I18n.t("message.status." + s),
                v -> {
                    currentStatus = v;
                    applyLocalFilter();
                });

        bar.addEnumFilter("message.filter.priority", IEnumMessagePriority.Types.values(),
                p -> I18n.t("message.priority." + p),
                v -> {
                    currentPriority = v;
                    applyLocalFilter();
                });

        bar.addEnumFilter("message.filter.type", IEnumMessageType.Types.values(),
                t -> I18n.t("message.type." + t),
                v -> {
                    currentType = v;
                    applyLocalFilter();
                });

        sendDateFilter = bar.addDateRangeFilter(
                "message.filter.period",
                "message.filter.period.from",
                "message.filter.period.to",
                (from, to) -> {
                    currentFrom = from != null ? LocalDateTime.of(from, LocalTime.MIN) : null;
                    currentTo = to != null ? LocalDateTime.of(to, LocalTime.MAX) : null;
                    applyLocalFilter();
                });

        return bar;
    }

    @Override
    protected void onPageLoaded() {
        updateStats();
    }

    // ══════════════════════════════════════════════════════════════
    //  Stats row
    // ══════════════════════════════════════════════════════════════

    private void updateStats() {
        statsRow.removeAll();
        long total = currentItems.size();
        long ready = currentItems.stream().filter(m -> m.getStatus() == IEnumMessageStatus.Types.READY).count();
        long sent = currentItems.stream().filter(m -> m.getStatus() == IEnumMessageStatus.Types.SENT).count();
        long draft = currentItems.stream().filter(m -> m.getStatus() == IEnumMessageStatus.Types.DRAFT).count();
        long archived = currentItems.stream().filter(m -> m.getStatus() == IEnumMessageStatus.Types.ARCHIVED).count();

        statsRow.add(createStatCard(I18n.t("message.stats.total"),
                String.valueOf(total), VaadinIcon.ENVELOPE, "primary"));
        statsRow.add(createStatCard(I18n.t("message.stats.ready"),
                String.valueOf(ready), VaadinIcon.PAPERPLANE, "primary"));
        statsRow.add(createStatCard(I18n.t("message.stats.sent"),
                String.valueOf(sent), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("message.stats.draft"),
                String.valueOf(draft), VaadinIcon.PENCIL, "warning"));
        statsRow.add(createStatCard(I18n.t("message.stats.archived"),
                String.valueOf(archived), VaadinIcon.FOLDER, "contrast"));
    }

    private Div createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        if (theme != null) card.addClassName("stat-card-" + theme);
        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");
        Div valueDiv = new Div(value);
        valueDiv.addClassName("stat-card__value");
        Div labelDiv = new Div(label);
        labelDiv.addClassName("stat-card__label");
        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(FlexComponent.Alignment.START);
        card.add(layout);
        return card;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "message.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "message.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "message.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "message.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "message.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "message.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.ENVELOPE;
    }

    @Override
    protected String getLoadErrorKey() {
        return "message.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("message.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteMessage(MessageMinDto dto) {
        new DeleteMessageDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(MessageMinDto dto) {
        MessageDto full = fetchFull(dto);
        if (full != null) {
            new MessageDetailsDialog(full, service, staffService, recipientGroupService).open();
        }
    }

    public void openUpdateDialog(MessageMinDto dto) {
        MessageDto full = fetchFull(dto);
        if (full != null) {
            new UpdateMessageDialog(this, service, recipientGroupService, staffService, full, this::refresh).open();
        }
    }

    public void sendMessageEmail(MessageMinDto dto, Runnable onSuccess) {
        showLoading(true);
        try {
            var response = service.sendEmail(dto.getId());
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                String result = response == null ? "no response" : "HTTP " + response.getStatusCode().value();
                Notification.show(I18n.t("message.email.send.error", result),
                                5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            Notification.show(I18n.t("message.email.send.success"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            onSuccess.run();
        } catch (Exception exception) {
            log.error("Cannot send message {} by email", dto.getId(), exception);
            Notification.show(I18n.t("message.email.send.error", exception.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private MessageDto fetchFull(MessageMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load message {} details", dto.getId(), e);
        }
        return null;
    }
}