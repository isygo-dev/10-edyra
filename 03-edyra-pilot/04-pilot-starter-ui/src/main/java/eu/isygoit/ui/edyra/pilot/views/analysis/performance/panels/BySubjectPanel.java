package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.PerformanceService;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.PerformanceCard;

import java.time.Year;
import java.util.List;

public class BySubjectPanel extends VerticalLayout {

    private final PerformanceService service;
    private final Runnable onUpdateStats;

    private final ComboBox<String> subjectFilter = new ComboBox<>();
    private final ComboBox<String> yearFilter = new ComboBox<>();
    private final Div cardsContainer = new Div();

    public BySubjectPanel(PerformanceService service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;
        setPadding(true);
        setSpacing(true);
        setWidthFull();

        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-vertical");
        add(cardsContainer);

        refresh();
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("compliance-toolbar");

        String currentYear = String.valueOf(Year.now().getValue());
        List<String> years = service.getAvailableYears();
        if (!years.contains(currentYear) && !years.isEmpty()) {
            currentYear = years.get(years.size() - 1);
        }

        yearFilter.setLabel(I18n.t("performance.filter.year"));
        yearFilter.setItems(years);
        yearFilter.setPlaceholder(I18n.t("performance.filter.year.placeholder"));
        yearFilter.setClearButtonVisible(true);
        yearFilter.setValue(currentYear);
        yearFilter.addValueChangeListener(e -> refresh());

        subjectFilter.setLabel(I18n.t("performance.filter.subject"));
        subjectFilter.setItems(service.getAvailableSubjects());
        subjectFilter.setPlaceholder(I18n.t("performance.filter.subject.placeholder"));
        subjectFilter.setClearButtonVisible(true);
        subjectFilter.addValueChangeListener(e -> refresh());

        yearFilter.setWidth("160px");
        subjectFilter.setWidth("160px");

        toolbar.add(yearFilter, subjectFilter);
        return toolbar;
    }

    public void refresh() {
        String yearStr = yearFilter.getValue();
        Integer year = yearStr != null ? Integer.valueOf(yearStr) : null;
        String subject = subjectFilter.getValue();

        List<PerformanceDto> data = service.filter(year, null, subject);
        cardsContainer.removeAll();

        if (data.isEmpty()) {
            Div empty = new Div();
            empty.addClassName(LumoUtility.TextAlignment.CENTER);
            empty.addClassName(LumoUtility.Padding.XLARGE);
            empty.add(new H4(I18n.t("performance.empty.title")),
                    new Paragraph(I18n.t("performance.empty.description")));
            cardsContainer.add(empty);
            return;
        }

        for (PerformanceDto dto : data) {
            PerformanceCard card = new PerformanceCard(null, dto);
            card.setWidthFull();
            cardsContainer.add(card);
        }

        if (onUpdateStats != null) onUpdateStats.run();
    }
}