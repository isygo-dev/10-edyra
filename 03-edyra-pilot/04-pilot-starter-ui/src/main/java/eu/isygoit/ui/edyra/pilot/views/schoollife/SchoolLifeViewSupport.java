package eu.isygoit.ui.edyra.pilot.views.schoollife;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.i18n.I18n;

public final class SchoolLifeViewSupport {

    private SchoolLifeViewSupport() {
    }

    public static Component row(VaadinIcon icon, String labelKey, Object value) {
        HorizontalLayout row = new HorizontalLayout(icon.create(),
                new Span(I18n.t(labelKey) + ": " + (value == null ? "—" : value)));
        row.setPadding(false);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("school-life-record-card__row");
        return row;
    }

    public static Button action(VaadinIcon icon, String label, Runnable action) {
        Button button = new Button(icon.create());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
        button.setTooltipText(label);
        button.getElement().setAttribute("aria-label", label);
        button.addClickListener(event -> action.run());
        return button;
    }

    public static boolean contains(String search, String... values) {
        if (search == null || search.isBlank()) return true;
        String query = search.toLowerCase();
        for (String value : values) {
            if (value != null && value.toLowerCase().contains(query)) return true;
        }
        return false;
    }
}
