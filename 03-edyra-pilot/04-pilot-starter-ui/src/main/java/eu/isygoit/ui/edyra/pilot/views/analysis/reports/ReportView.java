package eu.isygoit.ui.edyra.pilot.views.analysis.reports;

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
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog.CreateReportDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog.DeleteReportDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog.ReportDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog.UpdateReportDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/reports", layout = EdyraPilotMainLayout.class)
@PageTitle("Rapports")
@PermitAll
public class ReportView extends ManagementVerticalView {

    private static final List<String> TYPE_OPTIONS =
            List.of("ACADEMIC", "FINANCE", "COMPLIANCE", "ATTENDANCE", "PERFORMANCE", "CUSTOM");

    private final ReportServiceApi service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("report.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final TextField searchField = new TextField();
    private final ComboBox<String> typeFilter = new ComboBox<>();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination — page/size based (CRUD API), no tokens
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    private List<ReportDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;       // 1-based in the UI
    private int totalPages = 0;
    private long totalElements = 0;

    private String currentSearch = "";
    private String currentType = null;

    @Autowired
    public ReportView(ReportServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("report.view.title"));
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

        searchField.setPlaceholder(I18n.t("report.view.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        typeFilter.setItems(TYPE_OPTIONS);
        typeFilter.setPlaceholder(I18n.t("report.view.filter.type"));
        typeFilter.setClearButtonVisible(true);
        typeFilter.addValueChangeListener(e -> {
            currentType = e.getValue();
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

    // ─── Toolbar ───────────────────────────────────────────────────────

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("report-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);
        searchField.setWidth("220px");
        typeFilter.setWidth("150px");
        leftGroup.add(searchField, typeFilter);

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

    // ─── Loading / Pagination ──────────────────────────────────────────

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            String criteria = buildCriteria();
            ResponseEntity<PaginatedResponseDto<ReportDto>> response =
                    service.findAllFilteredByCriteria(criteria, currentPage - 1, pageSize);

            PaginatedResponseDto<ReportDto> body = response != null ? response.getBody() : null;
            if (body == null) {
                currentPageItems = new ArrayList<>();
                totalElements = 0;
                totalPages = 1;
            } else {
                currentPageItems = body.getContent() != null ? body.getContent() : new ArrayList<>();
                totalElements = body.getTotalElements();
                totalPages    = Math.max(body.getTotalPages(), 1);
            }

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            log.error("Erreur de chargement des rapports", e);
            Notification.show(I18n.t("report.view.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    /**
     * Builds the server-side criteria string. Adapt the operator / separator
     * syntax to whatever the backend parser expects. An empty string means
     * "no filter".
     */
    private String buildCriteria() {
        List<String> parts = new ArrayList<>();
        if (currentType != null && !currentType.isBlank()) {
            parts.add("type = " + currentType);
        }
        if (currentSearch != null && !currentSearch.isBlank()) {
            // Match name OR description
            parts.add("(name ~ " + currentSearch + ", OR description ~ " + currentSearch + ")");
        }
        return String.join(", AND ", parts);
    }

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName("empty-state");
            Icon emptyIcon = VaadinIcon.FILE.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("report.view.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("report.view.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (ReportDto dto : currentPageItems) {
            cardsContainer.add(new ReportCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("report.view.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("report.view.total.count", totalElements));
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    // ─── Actions ──────────────────────────────────────────────────────────

    public void openCreateDialog() {
        new CreateReportDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void openUpdateDialog(ReportDto report) {
        // Load the full DTO before opening (list may be a lighter projection)
        ReportDto full = fetchFull(report);
        new UpdateReportDialog(this, service, full, this::resetPaginationAndLoad).open();
    }

    public void openDeleteDialog(ReportDto report) {
        new DeleteReportDialog(this, service, report, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(ReportDto report) {
        new ReportDetailsDialog(fetchFull(report)).open();
    }

    private ReportDto fetchFull(ReportDto dto) {
        if (dto == null || dto.getId() == null) return dto;
        try {
            ResponseEntity<ReportDto> resp = service.findById(dto.getId());
            ReportDto full = resp != null ? resp.getBody() : null;
            return full != null ? full : dto;
        } catch (Exception e) {
            log.warn("Cannot load report {} details", dto.getId(), e);
            return dto;
        }
    }

    // ─── NOTE: report generation is not a CRUD operation ─────────────
    //
    // The previous `generateReport(...)` method called
    // `service.generateReport(id)` which does not exist on the base
    // IMappedCrudApi. Options:
    //
    //   1. Remove the "Generate" button from ReportCard (no server support).
    //   2. Add a dedicated endpoint on ReportServiceApi, e.g.
    //        @PostMapping("/{id}/generate")
    //        ResponseEntity<ReportDto> generateReport(@PathVariable I id);
    //      …then keep this method as a thin caller.
    //   3. If generation only updates `lastGeneratedAt` / `lastGeneratedBy`,
    //      fetch the DTO, set those fields, and call `service.update(id, dto)`.
    //
    // Below is option 3 for the specific case where generation just stamps
    // the report as "generated now".
    public void generateReport(ReportDto report) {
        try {
            ReportDto full = fetchFull(report);
            if (full == null) return;

            full.setLastGeneratedAt(java.time.LocalDateTime.now());
            full.setLastGeneratedBy("current-user");   // replace with real principal

            ResponseEntity<ReportDto> resp = service.update(full.getId(), full);
            ReportDto updated = resp != null ? resp.getBody() : null;
            if (updated != null) {
                Notification.show(I18n.t("report.action.generate.success", updated.getName()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                resetPaginationAndLoad();
            }
        } catch (Exception e) {
            Notification.show(I18n.t("report.action.generate.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}