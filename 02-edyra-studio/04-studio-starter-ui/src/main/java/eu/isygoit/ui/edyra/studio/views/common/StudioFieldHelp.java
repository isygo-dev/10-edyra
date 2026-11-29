package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.popover.PopoverPosition;
import eu.isygoit.i18n.I18n;

/**
 * A field followed by a small "?" button that opens a short explanation of what the field is for. The same
 * building block, with the same class names ({@code institution-help}, {@code institution-help__button},
 * {@code institution-help__text}), as the helped fields of the institution settings: the look is entirely in the
 * shared stylesheet, nothing is styled from here. The explanation opens on click (not on hover), so it also works
 * on touch screens and from the keyboard.
 */
public final class StudioFieldHelp {

    private StudioFieldHelp() {
    }

    /**
     * @param field the field to explain; stays the object the dialog reads and fills
     * @param text  what the field is for (already translated)
     * @return the component to put in the form in place of the field
     */
    public static Div of(Component field, String text) {
        Button help = new Button(VaadinIcon.QUESTION_CIRCLE_O.create());
        help.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_CONTRAST);
        help.addClassName("institution-help__button");
        help.setAriaLabel(I18n.t("studio.field.help.button"));

        Div content = new Div(new Span(text));
        content.addClassName("institution-help__text");
        Popover popover = new Popover();
        popover.setTarget(help);
        popover.setOpenOnClick(true);
        popover.setOpenOnHover(false);
        popover.setOpenOnFocus(false);
        popover.setPosition(PopoverPosition.BOTTOM_END);
        popover.add(content);

        Div row = new Div(field, help);
        row.addClassName("institution-help");
        return row;
    }
}
