package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass;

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
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.edyra.mock.mock.SchoolClassMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.CreateSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.DeleteSchoolClassDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.SchoolClassDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog.UpdateSchoolClassDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/school-classes", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des classes")
@PermitAll
public class SchoolClassView extends ManagementVerticalView {

    private final SchoolClassMockService service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("school.class.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<String> levelFilter = new ComboBox<>();
    private final ComboBox<String> schoolYearFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();
    private List<SchoolClassDto> allClasses = new ArrayList<>();
    private List<SchoolClassDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    private String currentSearch = "";
    private String currentLevel = null;
    private String currentSchoolYear = null;
    private String currentStatus = null;

    @Autowired
    public SchoolClassView(SchoolClassMockService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("school.class.view.title"));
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

        // Actions
        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        searchField.setPlaceholder(I18n.t("school.class.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue();
            resetPaginationAndLoad();
        });

        levelFilter.setItems("Tous", "6ème", "5ème", "4ème", "3ème", "Seconde", "Première", "Terminale");
        levelFilter.setValue("Tous");
        levelFilter.addValueChangeListener(e -> {
            currentLevel = "Tous".equals(e.getValue()) ? null : e.getValue();
            resetPaginationAndLoad();
        });

        schoolYearFilter.setItems("Toutes", "2024-2025", "2025-2026", "2026-2027");
        schoolYearFilter.setValue("Toutes");
        schoolYearFilter.addValueChangeListener(e -> {
            currentSchoolYear = "Toutes".equals(e.getValue()) ? null : e.getValue();
            resetPaginationAndLoad();
        });

        statusFilter.setItems("Tous", "ACTIVE", "ARCHIVED", "GRADUATED");
        statusFilter.setValue("Tous");
        statusFilter.addValueChangeListener(e -> {
            currentStatus = "Tous".equals(e.getValue()) ? null : e.getValue();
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

    void resetPaginationAndLoad() {
        previousTokens.clear();
        currentNextToken = null;
        currentToken = null;
        currentPage = 1;
        loadPage(null);
    }

    private void loadPage(String nextToken) {
        showLoading(true);
        try {
            allClasses = service.findAll();

            List<SchoolClassDto> filtered = allClasses.stream()
                    .filter(c -> {
                        if (currentLevel != null && !currentLevel.equals(c.getSchoolLevel())) return false;
                        if (currentSchoolYear != null && !currentSchoolYear.equals(c.getSchoolYear())) return false;
                        if (currentStatus != null && !currentStatus.equals(c.getStatus().name())) return false;
                        if (currentSearch != null && !currentSearch.isEmpty()) {
                            String searchLower = currentSearch.toLowerCase();
                            return c.getName().toLowerCase().contains(searchLower) ||
                                    c.getSchoolLevelRef().getName().contains(searchLower) ||
                                    c.getSection().toLowerCase().contains(searchLower);
                        }
                        return true;
                    })
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);

            if (start >= totalElements) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }

            currentPageItems = filtered.subList(start, end);
            truncated = end < totalElements;
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des classes", e);
            Notification.show(I18n.t("school.class.view.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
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
            Icon emptyIcon = VaadinIcon.INSTITUTION.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("school.class.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("school.class.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (SchoolClassDto dto : currentPageItems) {
            SchoolClassCard card = new SchoolClassCard(this, dto, this::resetPaginationAndLoad);
            cardsContainer.add(card);
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("school.class.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("school.class.view.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("school-class-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        searchField.setWidth("200px");
        levelFilter.setPlaceholder(I18n.t("school.class.view.filter.level"));
        levelFilter.setWidth("140px");
        schoolYearFilter.setPlaceholder(I18n.t("school.class.view.filter.school.year"));
        schoolYearFilter.setWidth("160px");
        statusFilter.setPlaceholder(I18n.t("school.class.view.filter.status"));
        statusFilter.setWidth("140px");

        leftGroup.add(searchField, levelFilter, schoolYearFilter, statusFilter);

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

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    private void openCreateDialog() {
        new CreateSchoolClassDialog(this, service, this::resetPaginationAndLoad).open();
    }

    // ─── Actions appelées depuis les cartes ─────────────────────────────────

    /**
     * Supprime une classe après confirmation via DeleteSchoolClassDialog.
     */
    public void deleteClass(SchoolClassDto dto) {
        new DeleteSchoolClassDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void archiveClass(SchoolClassDto dto) {
        service.archive(dto.getId());
        resetPaginationAndLoad();
        Notification.show(I18n.t("school.class.archive.success", dto.getName()), 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public void duplicateClass(SchoolClassDto dto) {
        service.duplicate(dto.getId());
        resetPaginationAndLoad();
        Notification.show(I18n.t("school.class.duplicate.success", dto.getName()), 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public void openDetailsDialog(SchoolClassDto dto) {
        new SchoolClassDetailsViewDialog(dto).open();
    }

    public void openUpdateDialog(SchoolClassDto dto) {
        new UpdateSchoolClassDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }
}