package eu.isygoit.ui.edyra.pilot.views.analysis.kpi;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumKpiCategory;
import eu.isygoit.enums.IEnumKpiType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.CreateKpiDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.DeleteKpiDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.KpiDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.UpdateKpiDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * EDYRA Pilot — KPI (pagination côté serveur).
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/kpi", layout = EdyraPilotMainLayout.class)
@PermitAll
public class KpiView extends AbstractPaginatedView<KpiMinDto> {

    /**
     * Fixed list — mirrors what the mock used to expose.
     */
    public static final List<IEnumKpiCategory.Types> AVAILABLE_CATEGORIES = List.of(
            IEnumKpiCategory.Types.ACADEMIC,
            IEnumKpiCategory.Types.ATTENDANCE,
            IEnumKpiCategory.Types.SATISFACTION,
            IEnumKpiCategory.Types.FINANCIAL);

    public static final List<IEnumKpiType.Types> AVAILABLE_TYPES = List.of(
            IEnumKpiType.Types.OK,
            IEnumKpiType.Types.WARNING,
            IEnumKpiType.Types.CRITICAL);

    private final KpiServiceApi service;

    // ─── Stats ─────────────────────────────────────────────────────
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // ─── Filter state (page‑local) ─────────────────────────────────
    private IEnumKpiCategory.Types currentCategory;
    private IEnumKpiType.Types currentType;
    private IEnumEnabledBinaryStatus.Types currentActive = IEnumEnabledBinaryStatus.Types.ENABLED;

    @Autowired
    public KpiView(KpiServiceApi service) {
        this.service = service;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<KpiMinDto> fetchPage(int page, int size) {
        var r = service.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(KpiMinDto item) {
        return new KpiCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<KpiMinDto> grid) {
        grid.addColumn(KpiMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        PilotGridColumns.tagColumn(grid, I18n.t("grid.col.category"), KpiMinDto::getCategory, "kpi.category");
        grid.addColumn(k -> PilotGridColumns.number(k.getCurrentValue(), k.getUnit()))
                .setHeader(I18n.t("grid.col.current")).setAutoWidth(true);
        grid.addColumn(k -> PilotGridColumns.number(k.getTargetValue(), k.getUnit()))
                .setHeader(I18n.t("grid.col.target")).setAutoWidth(true);
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(KpiMinDto k, String search) {
        if (search == null || search.isBlank()) return true;
        String s = search.toLowerCase();
        return containsIgnoreCase(k.getName(), s)
                || (k.getCategory() != null && containsIgnoreCase(k.getCategory().name(), s));
    }

    @Override
    protected boolean matchesAdditionalFilters(KpiMinDto k) {
        if (currentCategory != null && !currentCategory.equals(k.getCategory())) return false;
        if (currentType != null && !currentType.equals(k.getType())) return false;
        if (currentActive != null && k.getStatus() != currentActive) return false;
        return true;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateKpiDialog(this, service, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"kpi-view"};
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

        bar.<IEnumKpiCategory.Types>addEnumFilter("kpi.filter.category",
                        IEnumKpiCategory.Types.values(),
                        s -> I18n.t("kpi.category." + s.name()),
                        v -> {
                            currentCategory = v;
                            applyLocalFilter();
                        })
                .setItems(AVAILABLE_CATEGORIES);

        bar.<IEnumKpiType.Types>addEnumFilter("kpi.filter.status",
                        IEnumKpiType.Types.values(),
                        s -> I18n.t("kpi.type." + s.name()),
                        v -> {
                            currentType = v;
                            applyLocalFilter();
                        })
                .setItems(AVAILABLE_TYPES);

        Checkbox activeCheck = new Checkbox(I18n.t("kpi.filter.active"));
        activeCheck.setValue(Boolean.TRUE);
        activeCheck.addValueChangeListener(e -> {
            currentActive = e.getValue()
                    ? IEnumEnabledBinaryStatus.Types.ENABLED
                    : IEnumEnabledBinaryStatus.Types.DISABLED;
            applyLocalFilter();
        });
        bar.addControl(activeCheck);

        return bar;
    }

    @Override
    protected void onPageLoaded() {
        updateStats();
    }

    // ══════════════════════════════════════════════════════════════
    //  Stats — page‑level. Replace with a real /stats endpoint if needed.
    // ══════════════════════════════════════════════════════════════

    private void updateStats() {
        statsRow.removeAll();

        long total = currentItems.size();
        long ok = currentItems.stream().filter(k -> IEnumKpiType.Types.OK.equals(k.getType())).count();
        long warning = currentItems.stream().filter(k -> IEnumKpiType.Types.WARNING.equals(k.getType())).count();
        long critical = currentItems.stream().filter(k -> IEnumKpiType.Types.CRITICAL.equals(k.getType())).count();
        var average = currentItems.stream()
                .map(KpiMinDto::getCurrentValue)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average();

        statsRow.add(createStatCard(I18n.t("kpi.stats.total"), String.valueOf(total), VaadinIcon.CHART, "primary"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.ok"), String.valueOf(ok), VaadinIcon.CHECK, "success"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.warning"), String.valueOf(warning), VaadinIcon.WARNING, "warning"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.critical"), String.valueOf(critical), VaadinIcon.EXCLAMATION_CIRCLE, "error"));
        String averageValue = average.isPresent()
                ? String.format("%.1f", average.getAsDouble())
                : I18n.t("edyra.pilot.dashboard.kpi.valueUnavailable");
        statsRow.add(createStatCard(I18n.t("kpi.stats.average"), averageValue, VaadinIcon.CHART_LINE, "contrast"));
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
        return "kpi.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "kpi.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "kpi.view.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "kpi.filter.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "kpi.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "kpi.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.CHART;
    }

    @Override
    protected String getLoadErrorKey() {
        return "kpi.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("kpi.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void deleteKpi(KpiMinDto dto) {
        new DeleteKpiDialog(this, service, dto, this::refresh).open();
    }

    public void openDetailsDialog(KpiMinDto dto) {
        new KpiDetailsDialog(fetchFull(dto)).open();
    }

    public void updateKpi(KpiMinDto dto) {
        new UpdateKpiDialog(this, service, fetchFull(dto), this::refresh).open();
    }

    /**
     * Back‑compat alias used by {@link KpiCard}.
     */
    public void openUpdateDialog(KpiMinDto dto) {
        updateKpi(dto);
    }

    private KpiDto fetchFull(KpiMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load kpi {} details", dto.getId(), e);
        }
        return null;
    }
}