package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.storedobject.chart.Axis;
import com.storedobject.chart.BarChart;
import com.storedobject.chart.Color;
import com.storedobject.chart.Font;
import com.storedobject.chart.TextStyle;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUiPalette;

import java.util.Map;

public final class EdyraPilotDashboardStyles {

    /**
     * Fallback chart height for the initial paint, before the shared theme's
     * {@code --dashboard-chart-height} responsive custom property (which wins
     * via {@code !important} on {@code .dashboard-chart}) takes over.
     */
    public static final String DEFAULT_CHART_HEIGHT = "300px";

    // SO Charts renders colors in the chart canvas, so resolve the Lumo
    // tokens used by the dashboard to the corresponding theme colors.
    private static final Map<String, String> CHART_COLOR_FALLBACK = Map.ofEntries(
            Map.entry("var(--lumo-primary-text-color)", PilotUiPalette.PRIMARY),
            Map.entry("var(--lumo-success-text-color)", PilotUiPalette.SUCCESS),
            Map.entry("var(--lumo-error-text-color)", PilotUiPalette.DANGER),
            Map.entry("var(--lumo-warning-text-color)", PilotUiPalette.WARNING),
            Map.entry("var(--lumo-info-text-color)", PilotUiPalette.INFO),
            Map.entry("var(--lumo-info-color)", PilotUiPalette.INFO),
            Map.entry("var(--lumo-header-text-color)", PilotUiPalette.TEXT),
            Map.entry("var(--lumo-body-text-color)", PilotUiPalette.TEXT),
            Map.entry("var(--lumo-secondary-text-color)", PilotUiPalette.TEXT_MUTED),
            Map.entry("var(--lumo-contrast-10pct)", PilotUiPalette.BORDER_LIGHT),
            Map.entry("var(--lumo-contrast-20pct)", PilotUiPalette.BORDER_MEDIUM),
            Map.entry("var(--lumo-contrast-40pct)", PilotUiPalette.CONTRAST),
            Map.entry("var(--lumo-base-color)", PilotUiPalette.SURFACE));

    private EdyraPilotDashboardStyles() {
    }

    /**
     * Resolves a {@code var(--lumo-*)} token to its literal hex color for use
     * in chart series and text. Unknown tokens pass through unchanged.
     */
    static Color resolveChartColor(String cssToken) {
        return new Color(CHART_COLOR_FALLBACK.getOrDefault(cssToken, cssToken));
    }

    static void applySurface(Component component) {
        component.addClassName("edyra-dashboard-surface");
        component.addClassName("dashboard-card");
    }

    static void applySectionHeader(AbstractStatSection section, VaadinIcon icon) {
        Component first = section.getComponentAt(0);
        if (!(first instanceof H4 title)) {
            throw new IllegalStateException("Dashboard statistics section is missing its title");
        }
        section.remove(title);
        section.addComponentAtIndex(0, sectionHeader(icon, title));
    }

    static HorizontalLayout sectionHeader(VaadinIcon icon, String titleText) {
        H4 title = new H4(titleText);
        title.addClassName("dashboard-card__title");
        return sectionHeader(icon, title);
    }

    private static HorizontalLayout sectionHeader(VaadinIcon icon, H4 title) {
        Icon iconComponent = icon.create();
        iconComponent.getElement().setAttribute("aria-hidden", "true");
        iconComponent.addClassName("dashboard-card__header-icon");

        HorizontalLayout header = new HorizontalLayout(iconComponent, title);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("dashboard-card__header");
        return header;
    }

    public static Div emptyState(VaadinIcon icon, String message) {
        Icon emptyIcon = icon.create();
        emptyIcon.getElement().setAttribute("aria-hidden", "true");
        emptyIcon.addClassName("dashboard-empty__icon");
        Span text = new Span(message);
        text.addClassName("dashboard-empty__message");

        Div emptyState = new Div(emptyIcon, text);
        emptyState.addClassName("dashboard-empty");
        return emptyState;
    }

    /**
     * Rounds the top corners of a bar/column series for a softer, more
     * modern look (same technique already used by the profile login-activity
     * chart).
     */
    public static void roundBars(BarChart series, int radius) {
        series.getItemStyle(true).getBorder(true).setRadius(radius);
    }

    /**
     * Adds a cross-hair pointer to an axis so hovering the chart highlights
     * the nearest category/value — easier to read than a bare tooltip.
     */
    public static void crosshair(Axis axis) {
        axis.getPointer(true).setType(Axis.PointerType.CROSS_HAIR);
    }

    /**
     * Builds one row of a custom chart legend: a colored swatch (indexed to
     * match the {@code .dashboard-chart-legend__swatch[data-color]} palette
     * in the shared theme), a label, and a value. Used in place of SO
     * Charts' own canvas-rendered legend so every dashboard chart gets the
     * same legible, consistently styled legend.
     */
    public static HorizontalLayout chartLegendRow(String label, String value, int colorIndex) {
        Div swatch = new Div();
        swatch.addClassName("dashboard-chart-legend__swatch");
        swatch.getElement().setAttribute("data-color", Integer.toString(colorIndex));
        swatch.getElement().setAttribute("aria-hidden", "true");

        Span name = new Span(label);
        name.addClassName("dashboard-chart-legend__label");
        name.getElement().setAttribute("title", label);
        Span valueSpan = new Span(value);
        valueSpan.addClassName("dashboard-chart-legend__value");

        HorizontalLayout row = new HorizontalLayout(swatch, name, valueSpan);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("dashboard-chart-legend__row");
        row.expand(name);
        return row;
    }

    static TextStyle chartTextStyle(String colorToken) {
        TextStyle style = new TextStyle();
        style.setColor(resolveChartColor(colorToken));
        style.setFontStyle(new Font(Font.Family.sans_serif(), Font.Size.medium()));
        return style;
    }

    public static void styleAxis(Axis axis, String title, boolean showGrid) {
        axis.setName(title);
        axis.setNameTextStyle(chartTextStyle("var(--lumo-secondary-text-color)"));
        axis.getLabel(true).setColor(resolveChartColor("var(--lumo-secondary-text-color)"));
        axis.getTicks(true).getStyle(true)
                .setColor(resolveChartColor("var(--lumo-contrast-10pct)"));
        if (showGrid) {
            axis.getGridLines(true).getStyle(true)
                    .setColor(resolveChartColor("var(--lumo-contrast-10pct)"));
        }
    }

    public static void styleLegend(com.storedobject.chart.SOChart chart) {
        chart.getDefaultLegend().getTextStyle(true)
                .setColor(resolveChartColor("var(--lumo-secondary-text-color)"));
    }
}
