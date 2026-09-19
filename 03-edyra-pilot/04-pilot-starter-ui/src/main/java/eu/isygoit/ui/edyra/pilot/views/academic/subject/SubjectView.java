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
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumSubjectStatus;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/subjects", layout = EdyraPilotMainLayout.class)
@PageTitle("Gestion des matières")
@PermitAll
public class SubjectView extends ManagementVerticalView {

    /** Fixed list used by the filter and dialog combos. */
    public static final List<String> AVAILABLE_CATEGORIES = List.of(
            "Scientifique", "Littéraire", "Sportive", "Technologique", "Artistique");

    private final SubjectServiceApi service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("subject.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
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
    public SubjectView(SubjectServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("subject.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        add(buildToolbar());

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
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        // Combine "Toutes" + the fixed categories
        List<String> categoryChoices = new ArrayList<>();
        categoryChoices.add("Toutes");
        categoryChoices.addAll(AVAILABLE_CATEGORIES);
        categoryFilter.setItems(categoryChoices);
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

    /* ==================================================================
     * Load / Filter / Paginate
     * ================================================================== */

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            // IMappedCrudApi.findAllListFull() → ResponseEntity<List<SubjectDto>>
            List<SubjectDto> body = service.findAllListFull().getBody();
            allSubjects = body != null ? body : new ArrayList<>();

            List<SubjectDto> filtered = allSubjects.stream()
                    .filter(this::matchesFilters)
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);
            if (start >= totalElements && totalElements > 0) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }
            currentPageItems = filtered.subList(start, end);

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des matières", e);
            Notification.show(I18n.t("subject.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private boolean matchesFilters(SubjectDto s) {
        if (currentCategory != null && !currentCategory.equals(s.getCategory())) return false;
        if (currentStatus != null) {
            if (s.getStatus() == null || !currentStatus.equals(s.getStatus().name())) return false;
        }
        if (currentSearch != null && !currentSearch.isEmpty()) {
            String searchLower = currentSearch.toLowerCase();
            return containsIgnoreCase(s.getName(), searchLower)
                    || containsIgnoreCase(s.getCode(), searchLower)
                    || containsIgnoreCase(s.getDescription(), searchLower);
        }
        return true;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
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
            cardsContainer.add(new SubjectCard(this, dto, this::resetPaginationAndLoad));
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

    /* ==================================================================
     * Actions
     * ================================================================== */

    private void openCreateDialog() {
        new CreateSubjectDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteSubject(SubjectDto dto) {
        new DeleteSubjectDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    /**
     * Archive = update the subject with {@code status = ARCHIVED}.
     * No mock-only {@code service.archive(...)} needed — uses
     * {@link SubjectServiceApi#update(Long, SubjectDto)}.
     */
    public void archiveSubject(SubjectDto dto) {
        showLoading(true);
        try {
            dto.setStatus(IEnumSubjectStatus.Types.ARCHIVED);
            var response = service.update(dto.getId(), dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                Notification.show(I18n.t("subject.archive.error",
                                        "HTTP " + response.getStatusCode().value()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            resetPaginationAndLoad();
            Notification.show(I18n.t("subject.archive.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("subject.archive.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /**
     * Duplicate = create a new subject from the current one with a
     * suffixed code. Uses {@link SubjectServiceApi#create(SubjectDto)}.
     */
    public void duplicateSubject(SubjectDto dto) {
        showLoading(true);
        try {
            SubjectDto copy = SubjectDto.builder()
                    .code(buildDuplicatedCode(dto.getCode()))
                    .name(dto.getName() != null ? dto.getName() + " (copie)" : "Copie")
                    .description(dto.getDescription())
                    .coefficient(dto.getCoefficient())
                    .category(dto.getCategory())
                    .status(IEnumSubjectStatus.Types.ACTIVE)
                    .build();

            var response = service.create(copy);
            if (!response.getStatusCode().is2xxSuccessful()) {
                Notification.show(I18n.t("subject.duplicate.error",
                                        "HTTP " + response.getStatusCode().value()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            resetPaginationAndLoad();
            Notification.show(I18n.t("subject.duplicate.success", dto.getName()),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            Notification.show(I18n.t("subject.duplicate.error", e.getMessage()),
                            4000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /** Append a short suffix so the duplicated code stays unique. */
    private String buildDuplicatedCode(String original) {
        String base = (original != null && !original.isBlank()) ? original : "SUB";
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        int maxLength = 20; // matches SchemaConstantSize.CODE
        String candidate = base + "-" + suffix;
        if (candidate.length() > maxLength) {
            candidate = candidate.substring(candidate.length() - maxLength);
        }
        return candidate;
    }

    public void openDetailsDialog(SubjectDto dto) {
        new SubjectDetailsViewDialog(dto).open();
    }

    public void updateSubject(SubjectDto dto) {
        new UpdateSubjectDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    /** Back-compat alias used by {@link SubjectCard}. */
    public void openUpdateDialog(SubjectDto dto) {
        updateSubject(dto);
    }
}