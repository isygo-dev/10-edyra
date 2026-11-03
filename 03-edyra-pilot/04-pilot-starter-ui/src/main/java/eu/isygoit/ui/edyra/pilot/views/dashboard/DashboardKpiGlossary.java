package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.DashboardKpiDefinitionDto;
import eu.isygoit.dto.data.DashboardResponseEnvelopeDto;
import eu.isygoit.i18n.I18n;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardKpiGlossary extends Details {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private final Map<String, SectionState> sections = new LinkedHashMap<>();
    private final Div sectionList = new Div();

    public DashboardKpiGlossary() {
        setSummaryText(I18n.t("edyra.pilot.dashboard.kpi.glossary.title"));
        addClassName("edyra-dashboard-kpi-glossary");
        sectionList.addClassName("edyra-dashboard-kpi-glossary__sections");
        add(sectionList);
    }

    public void recordSuccess(String sectionId,
                              String sectionLabelKey,
                              DashboardResponseEnvelopeDto<?> envelope,
                              LocalDateTime retrievedAt) {
        sections.put(sectionId, new SectionState(
                sectionLabelKey,
                reportingPeriod(envelope),
                envelope.getGeneratedAt(),
                retrievedAt,
                envelope.getKpiDefinitions() == null ? List.of() : envelope.getKpiDefinitions(),
                false));
        renderSections();
    }

    public void recordFailure(String sectionId, String sectionLabelKey) {
        SectionState previous = sections.get(sectionId);
        if (previous == null) {
            sections.put(sectionId, new SectionState(
                    sectionLabelKey, null, null, null, List.of(), true));
        } else {
            sections.put(sectionId, new SectionState(
                    sectionLabelKey,
                    previous.period,
                    previous.generatedAt,
                    previous.lastSuccessfulRetrieval,
                    previous.definitions,
                    true));
        }
        renderSections();
    }

    private void renderSections() {
        sectionList.removeAll();
        for (SectionState state : sections.values()) {
            Details section = new Details();
            section.setSummaryText(I18n.t(state.sectionLabelKey));
            section.addClassName("edyra-dashboard-kpi-glossary__section");

            VerticalLayout content = new VerticalLayout();
            content.setPadding(false);
            content.setSpacing(false);
            content.addClassName("edyra-dashboard-kpi-glossary__content");
            content.add(row("edyra.pilot.dashboard.kpi.field.reportingPeriod", state.period));
            content.add(row("edyra.pilot.dashboard.kpi.field.generatedAt", format(state.generatedAt)));
            content.add(row("edyra.pilot.dashboard.kpi.field.lastSuccessfulRetrieval",
                    format(state.lastSuccessfulRetrieval)));
            content.add(row("edyra.pilot.dashboard.kpi.field.refreshStatus",
                    I18n.t(refreshStatusKey(state))));

            for (DashboardKpiDefinitionDto definition : state.definitions) {
                Details metric = new Details();
                metric.setSummaryText(I18n.t(definition.getMetricLabelKey()));
                metric.addClassName("edyra-dashboard-kpi-glossary__metric");
                VerticalLayout metricContent = new VerticalLayout();
                metricContent.setPadding(false);
                metricContent.setSpacing(false);
                metricContent.addClassName("edyra-dashboard-kpi-glossary__content");
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.formula", definition.getFormula()));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.population", definition.getPopulation()));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.exclusions", definition.getExclusions()));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.unit", translated(definition.getUnitKey())));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.owner", translated(definition.getOwnerKey())));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.source", definition.getSource()));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.measurementType",
                        I18n.t("edyra.pilot.dashboard.kpi.type."
                                + (definition.getMeasurementType() == null
                                ? "unknown" : definition.getMeasurementType().toLowerCase(Locale.ROOT)))));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.periodRule",
                        translated(definition.getPeriodRuleKey())));
                metricContent.add(row("edyra.pilot.dashboard.kpi.field.validation",
                        translated(definition.getValidationStatusKey())));
                metric.add(metricContent);
                content.add(metric);
            }
            section.add(content);
            sectionList.add(section);
        }
    }

    private Div row(String labelKey, String value) {
        Div row = new Div();
        row.addClassName("edyra-dashboard-kpi-glossary__row");
        Span label = new Span(I18n.t(labelKey));
        label.addClassName("edyra-dashboard-kpi-glossary__label");
        Span text = new Span(value == null || value.isBlank()
                ? I18n.t("edyra.pilot.dashboard.kpi.valueUnavailable") : value);
        text.addClassName("edyra-dashboard-kpi-glossary__value");
        row.add(label, text);
        return row;
    }

    private String translated(String key) {
        return key == null ? null : I18n.t(key);
    }

    private String format(LocalDateTime value) {
        return value == null ? null : DATE_TIME_FORMAT.withLocale(Locale.getDefault()).format(value);
    }

    private String reportingPeriod(DashboardResponseEnvelopeDto<?> envelope) {
        String labelKey = envelope.getPeriodLabelKey();
        if (labelKey == null || labelKey.isBlank()) {
            return envelope.getPeriod();
        }
        if (envelope.getPeriodStart() != null && envelope.getPeriodEnd() != null) {
            return I18n.t(labelKey, formatDate(envelope.getPeriodStart()), formatDate(envelope.getPeriodEnd()));
        }
        return I18n.t(labelKey);
    }

    private String formatDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private String refreshStatusKey(SectionState state) {
        if (!state.failed) {
            return "edyra.pilot.dashboard.kpi.refreshStatus.current";
        }
        return state.lastSuccessfulRetrieval == null
                ? "edyra.pilot.dashboard.kpi.refreshStatus.unavailable"
                : "edyra.pilot.dashboard.kpi.refreshStatus.stale";
    }

    private static final class SectionState {
        private final String sectionLabelKey;
        private final String period;
        private final LocalDateTime generatedAt;
        private final LocalDateTime lastSuccessfulRetrieval;
        private final List<DashboardKpiDefinitionDto> definitions;
        private final boolean failed;

        private SectionState(String sectionLabelKey,
                             String period,
                             LocalDateTime generatedAt,
                             LocalDateTime lastSuccessfulRetrieval,
                             List<DashboardKpiDefinitionDto> definitions,
                             boolean failed) {
            this.sectionLabelKey = sectionLabelKey;
            this.period = period;
            this.generatedAt = generatedAt;
            this.lastSuccessfulRetrieval = lastSuccessfulRetrieval;
            this.definitions = new ArrayList<>(definitions);
            this.failed = failed;
        }
    }
}
