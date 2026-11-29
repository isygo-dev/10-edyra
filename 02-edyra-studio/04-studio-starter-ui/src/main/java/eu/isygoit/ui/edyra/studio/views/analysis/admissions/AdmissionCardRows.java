package eu.isygoit.ui.edyra.studio.views.analysis.admissions;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * The body rows of the admission cards: an icon, a label and a value, with the very same class names as the rows of
 * the enrollment and school class cards ({@code meta-row}, {@code card__row-icon}, {@code card__row-label},
 * {@code card__row-value}). The look is entirely in the shared stylesheet; nothing is styled from here.
 */
final class AdmissionCardRows {

    private AdmissionCardRows() {
    }

    static HorizontalLayout row(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value != null ? value : "");
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        return row;
    }

    static String nz(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
