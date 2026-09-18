package eu.isygoit.ui.edyra.pilot.views.academic.subject;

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
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.edyra.mock.mock.SubjectMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.CreateSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.DeleteSubjectDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.SubjectDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog.UpdateSubjectDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/subjects", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des matières")
@PermitAll
public class SubjectView extends ManagementVerticalView {

    private final SubjectMockService service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("subject.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination (réutilisation du même pattern que SchoolClassView)
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    private List<SubjectDto> allSubjects = new ArrayList<>();
    private List<SubjectDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;

    private String currentSearch = "";
    private String currentCategory = null;
    private String currentStatus = null;

    @Autowired
    public SubjectView(SubjectMockService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("subject.view.title"));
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

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        searchField.setPlaceholder(I18n.t("subject.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue();
            resetPaginationAndLoad();
        });

        categoryFilter.setItems("Toutes", "Scientifique", "Littéraire", "Sportive", "Technologique", "Artistique");
        categoryFilter.setValue("Toutes");
        categoryFilter.addValueChangeListener(e -> {
            currentCategory = "Toutes".equals(e.getValue()) ? null : e.getValue();
            resetPaginationAndLoad();
        });

        statusFilter.setItems("Tous", "ACTIVE", "ARCHIVED");
        statusFilter.setValue("Tous");
        statusFilter.addValueChangeListener(e -> {
            currentStatus = "Tous".equals(e.getValue()) ? null : e.getValue();
            resetPaginationAndLoad();
        });

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadPage();
            }
        });
        nextButton.addClickListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadPage();
            }
        });

        resetPaginationAndLoad();
    }

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            allSubjects = service.findAll();

            List<SubjectDto> filtered = allSubjects.stream()
                    .filter(s -> {
                        if (currentCategory != null && !currentCategory.equals(s.getCategory())) return false;
                        if (currentStatus != null && !currentStatus.equals(s.getStatus().name())) return false;
                        if (currentSearch != null && !currentSearch.isEmpty()) {
                            String searchLower = currentSearch.toLowerCase();
                            return s.getName().toLowerCase().contains(searchLower) ||
                                    s.getCode().toLowerCase().contains(searchLower) ||
                                    s.getDescription().toLowerCase().contains(searchLower);
                        }
                        return true;
                    })
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);
            if (start >= totalElements) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }
            currentPageItems = filtered.subList(start, end);

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des matières", e);
            Notification.show(I18n.t("subject.view.load.error", e.getMessage()), 6000, Notification.Position.BOTTOM_END)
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
            Icon emptyIcon = VaadinIcon.BOOK.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("subject.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("subject.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }
        for (SubjectDto dto : currentPageItems) {
            SubjectCard card = new SubjectCard(this, dto, this::resetPaginationAndLoad);
            cardsContainer.add(card);
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("subject.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("subject.view.total.count", totalElements));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("subject-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        searchField.setWidth("200px");
        categoryFilter.setPlaceholder(I18n.t("subject.view.filter.category"));
        categoryFilter.setWidth("160px");
        statusFilter.setPlaceholder(I18n.t("subject.view.filter.status"));
        statusFilter.setWidth("140px");

        leftGroup.add(searchField, categoryFilter, statusFilter);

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
        new CreateSubjectDialog(this, service, this::resetPaginationAndLoad).open();
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    public void deleteSubject(SubjectDto dto) {
        new DeleteSubjectDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void archiveSubject(SubjectDto dto) {
        service.archive(dto.getId());
        resetPaginationAndLoad();
        Notification.show(I18n.t("subject.archive.success", dto.getName()), 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public void duplicateSubject(SubjectDto dto) {
        service.duplicate(dto.getId());
        resetPaginationAndLoad();
        Notification.show(I18n.t("subject.duplicate.success", dto.getName()), 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public void openDetailsDialog(SubjectDto dto) {
        new SubjectDetailsViewDialog(dto).open();
    }

    public void openUpdateDialog(SubjectDto dto) {
        new UpdateSubjectDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }
}