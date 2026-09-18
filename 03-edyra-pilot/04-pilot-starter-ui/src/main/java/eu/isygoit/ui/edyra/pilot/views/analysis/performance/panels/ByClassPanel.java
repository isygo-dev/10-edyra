package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import eu.isygoit.edyra.mock.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;

public class ByClassPanel extends BasePerformanceListPanel {

    private final ComboBox<String> classFilter = new ComboBox<>();

    public ByClassPanel(PerformanceMockService service, Runnable onUpdateStats) {
        super(service, onUpdateStats);
        // After super, fields are initialized, so we can now call postConstruct()
        postConstruct();
    }

    @Override
    protected Component buildSpecificFilter() {
        classFilter.setLabel(I18n.t("performance.filter.class"));
        classFilter.setItems(service.getAvailableClasses());
        classFilter.setPlaceholder(I18n.t("performance.filter.class.placeholder"));
        classFilter.setClearButtonVisible(true);
        classFilter.addValueChangeListener(e -> resetPaginationAndLoad());
        return classFilter;
    }

    @Override
    protected String getFilterValue() {
        return classFilter.getValue();
    }

    @Override
    protected FilterType getFilterType() {
        return FilterType.CLASS;
    }
}