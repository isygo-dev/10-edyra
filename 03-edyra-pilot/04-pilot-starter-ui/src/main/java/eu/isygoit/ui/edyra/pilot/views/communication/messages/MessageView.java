package eu.isygoit.ui.edyra.pilot.views.communication.messages;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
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
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.edyra.mock.MessageMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.CreateMessageDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.DeleteMessageDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.MessageDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog.UpdateMessageDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

/**
 * EDYRA PILOT — Messages.
 *
 * <p>Structure alignée sur {@code ResourcesView} :
 * <ul>
 *     <li>{@code administration-header} → titre + sous-titre</li>
 *     <li>{@code admin-panel} → stats + toolbar + FilterBar + pagination + contenu</li>
 *     <li>{@code administration-toolbar} → searchField à gauche, createButton à droite</li>
 *     <li>{@code FilterBar} → composant partagé ; période d'envoi dans la FilterBar</li>
 *     <li>Pagination seule dans une fine ligne secondaire</li>
 * </ul>
 */
@Slf4j
@UIScope
@Route(value = "edyra-pilot/messages", layout = EdyraPilotMainLayout.class)
@PermitAll
public class MessageView extends ManagementVerticalView implements HasDynamicTitle {

    private final MessageMockService service;

    // ─── Layout ────────────────────────────────────────────────────
    private final Div cardsContainer = new Div();
    private final TextField searchField = new TextField();
    private final Button createButton = new Button(
            I18n.t("message.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final ProgressBar loadingBar = new ProgressBar();

    // ─── Send-date filter handle (owned by FilterBar) ──────────────
    private FilterBar.DateRangeFilter sendDateFilter;

    // ─── Pagination ────────────────────────────────────────────────
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();

    // ─── Stats ─────────────────────────────────────────────────────
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // ─── State ─────────────────────────────────────────────────────
    private List<MessageMinDto> allMessages = new ArrayList<>();
    private List<MessageMinDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    private String currentSearch = null;
    private String currentStatus = null;
    private String currentPriority = null;
    private String currentType = null;
    private LocalDateTime currentFrom = null;
    private LocalDateTime currentTo = null;

    @Autowired
    public MessageView(MessageMockService service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("message-view");

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("message.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("message.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        buildStatsRow();
        panel.add(statsContainer);

        panel.add(buildToolbar());
        panel.add(buildFilterBar());
        panel.add(buildPaginationBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        resetPaginationAndLoad();
    }

    // ════════════════════════════════════════════════════════════════
    // Toolbar
    // ════════════════════════════════════════════════════════════════

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("message.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue();
            resetPaginationAndLoad();
        });

        createButton.addClassName("toolbar-add-btn");
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, createButton);
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    // ════════════════════════════════════════════════════════════════
    // FilterBar — status + priority + type + période d'envoi
    // ════════════════════════════════════════════════════════════════

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::resetPaginationAndLoad);

        bar.<String>addObjectFilter("message.filter.status", "common.filter.all",
                        s -> I18n.t("message.status." + s),
                        v -> {
                            currentStatus = v;
                            resetPaginationAndLoad();
                        })
                .setItems(service.getAvailableStatuses());

        bar.<String>addObjectFilter("message.filter.priority", "common.filter.all",
                        p -> I18n.t("message.priority." + p),
                        v -> {
                            currentPriority = v;
                            resetPaginationAndLoad();
                        })
                .setItems(service.getAvailablePriorities());

        bar.<String>addObjectFilter("message.filter.type", "common.filter.all",
                        t -> I18n.t("message.type." + t),
                        v -> {
                            currentType = v;
                            resetPaginationAndLoad();
                        })
                .setItems(service.getAvailableTypes());

        // Send-date range — now inside the bar
        sendDateFilter = bar.addDateRangeFilter(
                "message.filter.period",
                "message.filter.period.from",
                "message.filter.period.to",
                (from, to) -> {
                    currentFrom = from != null
                            ? LocalDateTime.of(from, LocalTime.MIN) : null;
                    currentTo = to != null
                            ? LocalDateTime.of(to, LocalTime.MAX) : null;
                    resetPaginationAndLoad();
                });

        return bar;
    }

    // ════════════════════════════════════════════════════════════════
    // Pagination bar
    // ════════════════════════════════════════════════════════════════

    private Component buildPaginationBar() {
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.setWidth("120px");
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");

        prevButton.addClickListener(e -> {
            if (!previousTokens.isEmpty()) loadPage(previousTokens.pop());
        });
        nextButton.addClickListener(e -> {
            if (truncated && currentNextToken != null) {
                previousTokens.push(currentToken);
                loadPage(currentNextToken);
            }
        });

        HorizontalLayout row = new HorizontalLayout(
                prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);
        row.setWidthFull();
        row.setSpacing(true);
        row.setPadding(false);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        row.addClassName("pagination-bar");
        return row;
    }

    // ════════════════════════════════════════════════════════════════
    // Stats
    // ════════════════════════════════════════════════════════════════

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
    }

    private void updateStats() {
        statsRow.removeAll();
        long total     = service.getTotalMessages();
        long sent      = service.getSentMessages();
        long draft     = service.getDraftMessages();
        long archived  = service.getArchivedMessages();
        double avgRead = service.getAverageReadRate();

        statsRow.add(createStatCard(I18n.t("message.stats.total"),
                String.valueOf(total), VaadinIcon.ENVELOPE, "primary"));
        statsRow.add(createStatCard(I18n.t("message.stats.sent"),
                String.valueOf(sent), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("message.stats.draft"),
                String.valueOf(draft), VaadinIcon.PENCIL, "warning"));
        statsRow.add(createStatCard(I18n.t("message.stats.archived"),
                String.valueOf(archived), VaadinIcon.FOLDER, "contrast"));
        statsRow.add(createStatCard(I18n.t("message.stats.avgReadRate"),
                String.format("%.1f%%", avgRead), VaadinIcon.CHART_LINE, "contrast"));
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

    // ════════════════════════════════════════════════════════════════
    // Loading / Pagination
    // ════════════════════════════════════════════════════════════════

    private void resetPaginationAndLoad() {
        previousTokens.clear();
        currentNextToken = null;
        currentToken = null;
        currentPage = 1;
        loadPage(null);
    }

    private void loadPage(String nextToken) {
        showLoading(true);
        try {
            List<MessageMinDto> all = service.findAllList().getBody();
            List<MessageMinDto> filtered = all != null ? all : new ArrayList<>();
            filtered = filtered.stream()
                    .filter(this::matchesFilters)
                    .collect(Collectors.toList());

            if (currentSearch != null && !currentSearch.isBlank()) {
                String lower = currentSearch.toLowerCase();
                filtered = filtered.stream()
                        .filter(m -> matchesSearch(m, lower))
                        .collect(Collectors.toList());
            }
            allMessages = filtered;

            totalElements = allMessages.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            if (nextToken != null && nextToken.startsWith("next-")) {
                try {
                    currentPage = Integer.parseInt(nextToken.substring(5));
                } catch (NumberFormatException ignored) {
                    currentPage = 1;
                }
            } else {
                currentPage = 1;
            }
            if (currentPage < 1) currentPage = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);
            if (start >= totalElements && totalElements > 0) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }

            currentPageItems = allMessages.subList(start, end);
            truncated = end < totalElements;
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();
            updateStats();
        } catch (Exception e) {
            log.error("Error loading messages", e);
            Notification.show(I18n.t("message.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private boolean matchesSearch(MessageMinDto m, String lower) {
        return contains(m.getTitle(), lower)
                || contains(m.getSender(), lower);
    }

    private boolean matchesFilters(MessageMinDto m) {
        if (currentStatus != null && !currentStatus.equalsIgnoreCase(m.getStatus())) return false;
        if (currentPriority != null && !currentPriority.equalsIgnoreCase(m.getPriority())) return false;
        if (currentType != null && !currentType.equalsIgnoreCase(m.getType())) return false;
        if (currentFrom != null && (m.getSendDate() == null || m.getSendDate().isBefore(currentFrom))) return false;
        if (currentTo != null && (m.getSendDate() == null || m.getSendDate().isAfter(currentTo))) return false;
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);

            Icon emptyIcon = VaadinIcon.ENVELOPE.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");

            H4 emptyTitle = new H4(I18n.t("message.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("message.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);

            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (MessageMinDto dto : currentPageItems) {
            cardsContainer.add(new MessageCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("message.page.info",
                currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("message.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setClassName("is-loading", show);
        createButton.setEnabled(!show);
        searchField.setEnabled(!show);
        if (sendDateFilter != null) sendDateFilter.setEnabled(!show);
    }

    // ════════════════════════════════════════════════════════════════
    // Dialog helpers
    // ════════════════════════════════════════════════════════════════

    private void openCreateDialog() {
        new CreateMessageDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteMessage(MessageMinDto dto) {
        new DeleteMessageDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(MessageMinDto dto) {
        new MessageDetailsDialog(fetchFull(dto)).open();
    }

    public void openUpdateDialog(MessageMinDto dto) {
        new UpdateMessageDialog(this, service, fetchFull(dto), this::resetPaginationAndLoad).open();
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

    @Override
    public String getPageTitle() {
        return I18n.t("message.view.title");
    }
}