package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.filters;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * A removable chip representing one active filter.
 * Renders as {@code Label: Value ✕}. Entire visual treatment lives in
 * {@code .filter-chip} in the stylesheet.
 */
public class FilterChip extends Div {

    public FilterChip(String label, String value, Runnable onRemove) {
        addClassName("filter-chip");
        getElement().setAttribute("title", label + ": " + value);

        Span labelEl = new Span(label);
        labelEl.addClassName("filter-chip__label");

        Span valueEl = new Span(value);
        valueEl.addClassName("filter-chip__value");

        Icon remove = VaadinIcon.CLOSE_SMALL.create();
        remove.addClassName("filter-chip__remove");
        remove.getElement().addEventListener("click", e -> onRemove.run());

        add(labelEl, valueEl, remove);
    }
}