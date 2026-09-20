package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.edyra.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;

public class BySubjectPanel extends BasePerformanceListPanel {


    public BySubjectPanel(PerformanceMockService service, Runnable onUpdateStats) {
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