package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.charts.model.style.SolidColor;
import com.vaadin.flow.component.charts.model.style.Style;
import eu.isygoit.ui.common.component.AbstractStatSection;

import java.util.Map;

final class EdyraPilotDashboardStyles {

    // Vaadin Charts (Highcharts) renders series/axis colors into SVG via its
    // own JS layer, not through the page's CSS cascade — a `var(--lumo-*)`
    // string handed to it is not reliably resolved the way it would be in a
    // plain CSS property, which left chart series uncolored. This maps the
    // small set of Lumo tokens the dashboard charts use to the shared theme's
    // actual light-mode hex values (themes/isygo/styles.css :root) so chart
    // colors render regardless of the charting library's CSS-variable
    // support. Unknown tokens pass through unchanged.
    private static final Map<String, String> CHART_COLOR_FALLBACK = Map.ofEntries(
            Map.entry("var(--lumo-primary-text-color)", "#4f46e5"),
            Map.entry("var(--lumo-success-text-color)", "#047857"),
            Map.entry("var(--lumo-error-text-color)", "#b91c1c"),
            Map.entry("var(--lumo-warning-text-color)", "#92400e"),
            Map.entry("var(--lumo-info-text-color)", "#0369a1"),
            Map.entry("var(--lumo-info-color)", "#0ea5e9"),
            Map.entry("var(--lumo-header-text-color)", "#0f172a"),
            Map.entry("var(--lumo-body-text-color)", "#0f172a"),
            Map.entry("var(--lumo-secondary-text-color)", "#64748b"),
            Map.entry("var(--lumo-contrast-10pct)", "#e2e8f0"),
            Map.entry("var(--lumo-contrast-20pct)", "#cbd5e1"),
            Map.entry("var(--lumo-contrast-40pct)", "#64748b"),
            Map.entry("var(--lumo-base-color)", "#ffffff"));

    private EdyraPilotDashboardStyles() {
    }

    /**
     * Resolves a {@code var(--lumo-*)} token to its literal hex color for use
     * in Vaadin Charts (Highcharts) series/axis/tooltip colors, which are
     * rendered via JS/SVG rather than the CSS cascade. Falls back to the
     * input string unchanged for tokens not in {@link #CHART_COLOR_FALLBACK}.
     */
    static SolidColor resolveChartColor(String cssToken) {
        return new SolidColor(CHART_COLOR_FALLBACK.getOrDefault(cssToken, cssToken));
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

    static Div emptyState(VaadinIcon icon, String message) {
        Icon emptyIcon = icon.create();
        emptyIcon.getElement().setAttribute("aria-hidden", "true");
        emptyIcon.addClassName("dashboard-empty__icon");
        Span text = new Span(message);
        text.addClassName("dashboard-empty__message");

        Div emptyState = new Div(emptyIcon, text);
        emptyState.addClassName("dashboard-empty");
        return emptyState;
    }

    static Style chartTextStyle(String colorToken) {
        Style style = new Style();
        style.setColor(resolveChartColor(colorToken));
        style.setFontFamily("var(--lumo-font-family)");
        return style;
    }
}
