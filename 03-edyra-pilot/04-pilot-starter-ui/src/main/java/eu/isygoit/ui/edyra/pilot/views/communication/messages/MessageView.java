package eu.isygoit.ui.edyra.pilot.views.communication.messages;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.edyra.mock.MessageMockService;
import eu.isygoit.i18n.I18n;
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

@Slf4j
@UIScope
@Route(value = "edyra-pilot/messages", layout = EdyraPilotMainLayout.class)
@PageTitle("Messages")
@PermitAll
public class MessageView extends ManagementVerticalView {

    // Mock-only API: filter(...), getAvailable*(), getTotalMessages(), etc.
    private final MessageMockService service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("message.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> priorityFilter = new ComboBox<>();
    private final ComboBox<String> typeFilter = new ComboBox<>();
    private final DatePicker fromDateFilter = new DatePicker();
    private final DatePicker toDateFilter = new DatePicker();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();
    private List<MessageDto> allMessages = new ArrayList<>();
    private List<MessageDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;
    private String currentStatus = null;
    private String currentPriority = null;
    private String currentType = null;
    private LocalDateTime currentFrom = null;
    private LocalDateTime currentTo = null;

    @Autowired
    public MessageView(MessageMockService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        // Header
        H2 header = new H2(I18n.t("message.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        // Stats row
        buildStatsRow();
        add(statsContainer);

        // Toolbar
        add(buildToolbar());

        // Cards container
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        // Loading bar
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Actions
        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        // Filters
        statusFilter.setItems(service.getAvailableStatuses());
        statusFilter.setPlaceholder(I18n.t("message.filter.status.placeholder"));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> {
            currentStatus = e.getValue();
            resetPaginationAndLoad();
        });

        priorityFilter.setItems(service.getAvailablePriorities());
        priorityFilter.setPlaceholder(I18n.t("message.filter.priority.placeholder"));
        priorityFilter.setClearButtonVisible(true);
        priorityFilter.addValueChangeListener(e -> {
            currentPriority = e.getValue();
            resetPaginationAndLoad();
        });

        typeFilter.setItems(service.getAvailableTypes());
        typeFilter.setPlaceholder(I18n.t("message.filter.type.placeholder"));
        typeFilter.setClearButtonVisible(true);
        typeFilter.addValueChangeListener(e -> {
            currentType = e.getValue();
            resetPaginationAndLoad();
        });

        fromDateFilter.setPlaceholder(I18n.t("message.filter.from"));
        fromDateFilter.addValueChangeListener(e -> {
            currentFrom = e.getValue() != null ? LocalDateTime.of(e.getValue(), LocalTime.MIN) : null;
            resetPaginationAndLoad();
        });

        toDateFilter.setPlaceholder(I18n.t("message.filter.to"));
        toDateFilter.addValueChangeListener(e -> {
            currentTo = e.getValue() != null ? LocalDateTime.of(e.getValue(), LocalTime.MAX) : null;
            resetPaginationAndLoad();
        });

        // Pagination
        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (!previousTokens.isEmpty()) loadPage(previousTokens.pop());
        });
        nextButton.addClickListener(e -> {
            if (truncated && currentNextToken != null) {
                previousTokens.push(currentToken);
                loadPage(currentNextToken);
            }
        });

        resetPaginationAndLoad();
    }

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
    }

    private void updateStats() {
        statsRow.removeAll();
        long total = service.getTotalMessages();
        long sent = service.getSentMessages();
        long draft = service.getDraftMessages();
        long archived = service.getArchivedMessages();
        double avgRead = service.getAverageReadRate();

        statsRow.add(createStatCard(I18n.t("message.stats.total"), String.valueOf(total), VaadinIcon.ENVELOPE, "primary"));
        statsRow.add(createStatCard(I18n.t("message.stats.sent"), String.valueOf(sent), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("message.stats.draft"), String.valueOf(draft), VaadinIcon.PENCIL, "warning"));
        statsRow.add(createStatCard(I18n.t("message.stats.archived"), String.valueOf(archived), VaadinIcon.FOLDER, "contrast"));
        statsRow.add(createStatCard(I18n.t("message.stats.avgReadRate"), String.format("%.1f%%", avgRead), VaadinIcon.CHART_LINE, "contrast"));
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
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("student-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        statusFilter.setWidth("130px");
        priorityFilter.setWidth("130px");
        typeFilter.setWidth("130px");
        fromDateFilter.setWidth("140px");
        toDateFilter.setWidth("140px");

        leftGroup.add(statusFilter, priorityFilter, typeFilter, fromDateFilter, toDateFilter);

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshButton, createButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
    }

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
            allMessages = service.filter(currentStatus, currentPriority, currentType, currentFrom, currentTo);

            totalElements = allMessages.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            // Restore current page from token when present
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

        for (MessageDto dto : currentPageItems) {
            cardsContainer.add(new MessageCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("message.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("message.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateMessageDialog(this, service, this::resetPaginationAndLoad).open();
    }

    // Action methods called from cards
    public void deleteMessage(MessageDto dto) {
        new DeleteMessageDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(MessageDto dto) {
        new MessageDetailsDialog(dto).open();
    }

    public void openUpdateDialog(MessageDto dto) {
        new UpdateMessageDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }
}