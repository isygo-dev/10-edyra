package eu.isygoit.ui.edyra.pilot.views.analysis.reports;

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
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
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
@PermitAll
public class ReportView extends ManagementVerticalView implements HasDynamicTitle {

    private final ReportServiceApi service;
    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("report.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

    // Pagination — page/size based (CRUD API), no tokens
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();

    private List<ReportMinDto> allReports = new ArrayList<>();
    private List<ReportMinDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private int currentPage = 1;       // 1-based in the UI
    private int totalPages = 0;
    private long totalElements = 0;

    private String currentSearch = "";
    private IEnumReportType.Types currentType = null;

    @Autowired
    public ReportView(ReportServiceApi service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("report-view");

        // ─── Header ───────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("report.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("report.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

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

    // ==================================================================
    // Toolbar
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("report.view.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        // Pagination controls in toolbar as per original design
        HorizontalLayout paginationGroup = new HorizontalLayout();
        paginationGroup.setSpacing(true);
        paginationGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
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

        pageSizeSelect.setWidth("100px");
        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        paginationGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        createBtn.addClassName("toolbar-add-btn");
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createBtn.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, paginationGroup, createBtn);
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::resetPaginationAndLoad);

        bar.<IEnumReportType.Types>addEnumFilter("report.filter.type",
                IEnumReportType.Types.values(),
                t -> I18n.t("report.type." + t.name()),
                v -> {
                    currentType = v;
                    resetPaginationAndLoad();
                });

        return bar;
    }

    // ─── Loading / Pagination ──────────────────────────────────────────

    private void resetPaginationAndLoad() {
        currentPage = 1;
        loadPage();
    }

    private void loadPage() {
        showLoading(true);
        try {
            ResponseEntity<List<ReportMinDto>> response = service.findAllList();
            allReports = response != null && response.getBody() != null ? response.getBody() : new ArrayList<>();
            List<ReportMinDto> filtered = allReports.stream().filter(this::matchesFilters).toList();
            totalElements = filtered.size();
            totalPages = Math.max((int) Math.ceil((double) totalElements / pageSize), 1);
            if (currentPage > totalPages) currentPage = totalPages;
            int start = Math.min((currentPage - 1) * pageSize, filtered.size());
            int end = Math.min(start + pageSize, filtered.size());
            currentPageItems = filtered.subList(start, end);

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
    private boolean matchesFilters(ReportMinDto report) {
        if (currentType != null && report.getType() != currentType) return false;
        if (currentSearch == null || currentSearch.isBlank()) return true;
        String lower = currentSearch.toLowerCase();
        return (report.getName() != null && report.getName().toLowerCase().contains(lower))
                || (report.getCode() != null && report.getCode().toLowerCase().contains(lower))
                || (report.getFormat() != null && report.getFormat().toLowerCase().contains(lower));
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

        for (ReportMinDto dto : currentPageItems) {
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
        cardsContainer.setClassName("is-loading", show);
        createBtn.setEnabled(!show);
    }

    // ─── Actions ──────────────────────────────────────────────────────────

    public void openCreateDialog() {
        new CreateReportDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void openUpdateDialog(ReportMinDto report) {
        // Load the full DTO before opening (list may be a lighter projection)
        ReportDto full = fetchFull(report);
        new UpdateReportDialog(this, service, full, this::resetPaginationAndLoad).open();
    }

    public void openDeleteDialog(ReportMinDto report) {
        new DeleteReportDialog(this, service, report, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(ReportMinDto report) {
        new ReportDetailsDialog(fetchFull(report)).open();
    }

    private ReportDto fetchFull(ReportMinDto dto) {
        if (dto == null) return null;
        if (dto.getId() == null) {
            return ReportDto.builder()
                    .id(dto.getId())
                    .code(dto.getCode())
                    .name(dto.getName())
                    .type(dto.getType())
                    .format(dto.getFormat())
                    .schedule(dto.getSchedule())
                    .status(dto.getStatus())
                    .build();
        }
        try {
            ResponseEntity<ReportDto> resp = service.findById(dto.getId());
            ReportDto full = resp != null ? resp.getBody() : null;
            if (full != null) {
                return full;
            }
        } catch (Exception e) {
            log.warn("Cannot load report {} details", dto.getId(), e);
        }
        return ReportDto.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .type(dto.getType())
                .format(dto.getFormat())
                .schedule(dto.getSchedule())
                .status(dto.getStatus())
                .build();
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
    public void generateReport(ReportMinDto report) {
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

    @Override
    public String getPageTitle() {
        return I18n.t("report.view.title");
    }
}