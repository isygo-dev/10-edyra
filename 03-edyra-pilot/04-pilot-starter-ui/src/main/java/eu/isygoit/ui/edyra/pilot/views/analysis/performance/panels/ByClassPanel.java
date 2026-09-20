package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.edyra.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;

public class ByClassPanel extends BasePerformanceListPanel {


    public ByClassPanel(PerformanceMockService service, Runnable onUpdateStats) {
        super(service, onUpdateStats);
        // After super, fields are initialized, so we can now call postConstruct()
        postConstruct();
    }

    @Override
    protected void addSpecificFilters(FilterBar bar) {
        bar.<String>addObjectFilter("performance.filter.class", "common.filter.all",
                s -> s,
                v -> {
                    selectedClass = v;
                    resetPaginationAndLoad();
                }).setItems(service.getAvailableClasses());
    }

    private String selectedClass;

    @Override
    protected String getFilterValue() {
        return selectedClass;
    }

    @Override
    protected FilterType getFilterType() {
        return FilterType.CLASS;
    }
}