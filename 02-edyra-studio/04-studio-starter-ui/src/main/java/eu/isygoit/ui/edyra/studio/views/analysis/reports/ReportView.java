package eu.isygoit.ui.edyra.studio.views.analysis.reports;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog.CreateReportDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog.DeleteReportDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog.ReportDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog.UpdateReportDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

/**
 * EDYRA Studio — Rapports (pagination côté serveur).
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/reports", layout = EdyraStudioMainLayout.class)
@PermitAll
public class ReportView extends AbstractPaginatedView<ReportMinDto> {

    private final ReportServiceApi service;

    // ─── Filter state (page‑local) ─────────────────────────────────
    private IEnumReportType.Types currentType;

    @Autowired
    public ReportView(ReportServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<ReportMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(ReportMinDto item) {
        return new ReportCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<ReportMinDto> grid) {
        grid.addColumn(ReportMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(ReportMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.type"), ReportMinDto::getType, "report.type");
        grid.addColumn(ReportMinDto::getFormat).setHeader(I18n.t("grid.col.format")).setAutoWidth(true);
        grid.addColumn(ReportMinDto::getSchedule).setHeader(I18n.t("grid.col.schedule")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(ReportMinDto r, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return (r.getName() != null && r.getName().toLowerCase().contains(lower))
                || (r.getCode() != null && r.getCode().toLowerCase().contains(lower))
                || (r.getFormat() != null && r.getFormat().toLowerCase().contains(lower));
    }

    @Override
    protected boolean matchesAdditionalFilters(ReportMinDto r) {
        return currentType == null || r.getType() == currentType;
    }

    @Override
    protected void openCreateDialog() {
        new CreateReportDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"report-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        bar.<IEnumReportType.Types>addEnumFilter("report.filter.type",
                IEnumReportType.Types.values(),
                t -> I18n.t("report.type." + t.name()),
                v -> {
                    currentType = v;
                    applyLocalFilter();
                });

        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "report.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "report.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "report.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "report.view.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "report.view.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "report.view.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.FILE;
    }

    @Override
    protected String getLoadErrorKey() {
        return "report.view.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("report.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void openUpdateDialog(ReportMinDto report) {
        ReportDto full = fetchFull(report);
        new UpdateReportDialog(this, service, full, this::refresh).open();
    }

    public void openDeleteDialog(ReportMinDto report) {
        new DeleteReportDialog(this, service, report, this::refresh).open();
    }

    public void openDetailsDialog(ReportMinDto report) {
        new ReportDetailsDialog(fetchFull(report)).open();
    }

    /**
     * Report generation is not a CRUD operation. The current implementation
     * stamps `lastGeneratedAt` / `lastGeneratedBy` on the DTO and persists
     * via the standard {@code update} endpoint. Replace with a dedicated
     * {@code @PostMapping("/{id}/generate")} on {@link ReportServiceApi}
     * when that endpoint becomes available.
     */
    public void generateReport(ReportMinDto report) {
        try {
            ReportDto full = fetchFull(report);
            if (full == null) return;

            full.setLastGeneratedAt(LocalDateTime.now());
            full.setLastGeneratedBy("current-user");   // replace with real principal

            ResponseEntity<ReportDto> resp = service.update(full.getId(), full);
            ReportDto updated = resp != null ? resp.getBody() : null;
            if (updated != null) {
                Notification.show(I18n.t("report.action.generate.success", updated.getName()),
                                4000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                refresh();
            }
        } catch (Exception e) {
            Notification.show(I18n.t("report.action.generate.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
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
            if (full != null) return full;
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
}