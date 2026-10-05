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

final class EdyraPilotDashboardStyles {

    private EdyraPilotDashboardStyles() {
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
        style.setColor(new SolidColor(colorToken));
        style.setFontFamily("var(--lumo-font-family)");
        return style;
    }
}
