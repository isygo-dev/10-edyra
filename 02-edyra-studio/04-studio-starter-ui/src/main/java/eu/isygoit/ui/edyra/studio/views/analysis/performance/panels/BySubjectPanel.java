package eu.isygoit.ui.edyra.studio.views.analysis.performance.panels;

import eu.isygoit.api.PerformanceServiceApi;
import eu.isygoit.ui.common.filters.FilterBar;

public class BySubjectPanel extends BasePerformanceListPanel {


    private String selectedSubject;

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

    @Override
    protected String getFilterValue() {
        return selectedSubject;
    }

    @Override
    protected FilterType getFilterType() {
        return FilterType.SUBJECT;
    }
}