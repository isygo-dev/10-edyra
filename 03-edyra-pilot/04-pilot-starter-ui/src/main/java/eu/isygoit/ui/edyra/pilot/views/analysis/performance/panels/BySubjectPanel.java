package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.api.PerformanceServiceApi;

public class BySubjectPanel extends BasePerformanceListPanel {


    public BySubjectPanel(PerformanceServiceApi service, Runnable onUpdateStats) {
        super(service, onUpdateStats);
        postConstruct();
    }

    @Override
    protected void addSpecificFilters(FilterBar bar) {
        bar.<String>addObjectFilter("performance.filter.subject", "common.filter.all",
                s -> s,
                v -> {
                    selectedSubject = v;
                    resetPaginationAndLoad();
                }).setItems(service.getAvailableSubjects());
    }

    private String selectedSubject;

    @Override
    protected String getFilterValue() {
        return selectedSubject;
    }

    @Override
    protected FilterType getFilterType() {
        return FilterType.SUBJECT;
    }
}