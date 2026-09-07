package eu.isygoit.ui.edyra.pilot.views.communication.surveys;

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
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SurveyService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/surveys", layout = EdyraPilotMainLayout.class)
@PageTitle("Enquêtes")
@PermitAll
public class SurveyView extends ManagementVerticalView {

    private final SurveyService service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("survey.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> profileFilter = new ComboBox<>();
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
    private List<SurveyDto> allSurveys = new ArrayList<>();
    private List<SurveyDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    private String currentStatus = null;
    private String currentProfile = null;
    private LocalDateTime currentFrom = null;
    private LocalDateTime currentTo = null;

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    @Autowired
    public SurveyView(SurveyService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        // Header
        H2 header = new H2(I18n.t("survey.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        // Stats row
        buildStatsRow();
        add(statsContainer);

        // Toolbar
        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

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
        statusFilter.setPlaceholder(I18n.t("survey.filter.status.placeholder"));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> {
            currentStatus = e.getValue();
            resetPaginationAndLoad();
        });

        profileFilter.setItems(service.getAvailableProfiles());
        profileFilter.setPlaceholder(I18n.t("survey.filter.profile.placeholder"));
        profileFilter.setClearButtonVisible(true);
        profileFilter.addValueChangeListener(e -> {
            currentProfile = e.getValue();
            resetPaginationAndLoad();
        });

        fromDateFilter.setPlaceholder(I18n.t("survey.filter.from"));
        fromDateFilter.addValueChangeListener(e -> {
            currentFrom = e.getValue() != null ? LocalDateTime.of(e.getValue(), LocalTime.MIN) : null;
            resetPaginationAndLoad();
        });

        toDateFilter.setPlaceholder(I18n.t("survey.filter.to"));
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
            if (!previousTokens.isEmpty()) {
                String prevToken = previousTokens.pop();
                loadPage(prevToken);
            }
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
        long total = service.getTotalSurveys();
        long active = service.getActiveSurveys();
        long closed = service.getClosedSurveys();
        double avgResponses = service.getAverageResponseRate();

        statsRow.add(createStatCard(I18n.t("survey.stats.total"), String.valueOf(total), VaadinIcon.CLIPBOARD, "primary"));
        statsRow.add(createStatCard(I18n.t("survey.stats.active"), String.valueOf(active), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("survey.stats.closed"), String.valueOf(closed), VaadinIcon.FOLDER, "contrast"));
        statsRow.add(createStatCard(I18n.t("survey.stats.avgResponses"), String.format("%.0f", avgResponses), VaadinIcon.USERS, "warning"));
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

        statusFilter.setWidth("140px");
        profileFilter.setWidth("150px");
        fromDateFilter.setWidth("140px");
        toDateFilter.setWidth("140px");

        leftGroup.add(statusFilter, profileFilter, fromDateFilter, toDateFilter);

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
            allSurveys = service.filter(currentStatus, currentProfile, currentFrom, currentTo);

            totalElements = allSurveys.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);

            if (start >= totalElements) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }

            currentPageItems = allSurveys.subList(start, end);
            truncated = end < totalElements;
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();
            updateStats();

        } catch (Exception e) {
            log.error("Error loading surveys", e);
            Notification.show(I18n.t("survey.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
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
            Icon emptyIcon = VaadinIcon.CLIPBOARD.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("survey.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("survey.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (SurveyDto dto : currentPageItems) {
            SurveyCard card = new SurveyCard(this, dto, this::resetPaginationAndLoad);
            cardsContainer.add(card);
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("survey.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("survey.total.count", totalElements));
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
        new CreateSurveyDialog(this, service, this::resetPaginationAndLoad).open();
    }

    // Action methods called from cards
    public void deleteSurvey(SurveyDto dto) {
        new DeleteSurveyDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(SurveyDto dto) {
        new SurveyDetailsDialog(dto).open();
    }

    public void openUpdateDialog(SurveyDto dto) {
        new UpdateSurveyDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openManageQuestionsDialog(SurveyDto survey) {
        new ManageQuestionsDialog(survey, service, this::resetPaginationAndLoad).open();
    }
}