package eu.isygoit.ui.edyra.studio.views.analysis.performance.panels;

import eu.isygoit.api.PerformanceServiceApi;
import eu.isygoit.ui.common.filters.FilterBar;

public class ByClassPanel extends BasePerformanceListPanel {


    private String selectedClass;

    public ByClassPanel(PerformanceServiceApi service, Runnable onUpdateStats) {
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

    @Override
    protected String getFilterValue() {
        return selectedClass;
    }

    @Override
    protected FilterType getFilterType() {
        return FilterType.CLASS;
    }
}