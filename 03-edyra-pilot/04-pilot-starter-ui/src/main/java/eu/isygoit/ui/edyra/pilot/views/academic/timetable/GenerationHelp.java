package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import eu.isygoit.i18n.I18n;

/**
 * The "?" button of a generation parameter: the explanation shows as a tooltip (hover or keyboard focus) and, for
 * touch screens and longer reading, in a small dialog when the button is clicked.
 */
final class GenerationHelp {

    private GenerationHelp() {
    }

    /**
     * @param helpKey i18n key of the explanation; {@code helpKey + ".title"} (optional) is the dialog title
     */
    static Button button(String helpKey) {
        Button help = new Button(VaadinIcon.QUESTION_CIRCLE_O.create());
        help.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        help.getElement().setAttribute("aria-label", I18n.t("timetable.generation.help.open"));
        Tooltip.forComponent(help).setText(I18n.t(helpKey));
        help.addClickListener(event -> {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle(I18n.t("timetable.generation.help.title"));
            Paragraph text = new Paragraph(I18n.t(helpKey));
            text.getStyle().set("max-width", "34em").set("white-space", "pre-line");
            dialog.add(text);
            dialog.getFooter().add(new Button(I18n.t("timetable.planning.history.close"), e -> dialog.close()));
            dialog.open();
        });
        return help;
    }

    /**
     * A label followed by its "?" button.
     */
    static HorizontalLayout labelWithHelp(Component label, String helpKey) {
        HorizontalLayout row = new HorizontalLayout(label, button(helpKey));
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(false);
        row.setPadding(false);
        return row;
    }
}
