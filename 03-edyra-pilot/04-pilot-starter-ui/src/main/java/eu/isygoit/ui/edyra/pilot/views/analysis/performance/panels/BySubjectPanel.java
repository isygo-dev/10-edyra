package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.edyra.mock.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;

public class BySubjectPanel extends BasePerformanceListPanel {

    private final ComboBox<String> subjectFilter = new ComboBox<>();

    public BySubjectPanel(PerformanceMockService service, Runnable onUpdateStats) {
        super(service, onUpdateStats);
        postConstruct();
    }

    @Override
    protected Component buildSpecificFilter() {
        subjectFilter.setLabel(I18n.t("performance.filter.subject"));
        subjectFilter.setItems(service.getAvailableSubjects());
        subjectFilter.setPlaceholder(I18n.t("performance.filter.subject.placeholder"));
        subjectFilter.setClearButtonVisible(true);
        subjectFilter.addValueChangeListener(e -> resetPaginationAndLoad());
        return subjectFilter;
    }

    @Override
    protected String getFilterValue() {
        return subjectFilter.getValue();
    }

    @Override
    protected FilterType getFilterType() {
        return FilterType.SUBJECT;
    }
}