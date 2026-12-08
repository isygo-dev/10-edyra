package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.i18n.I18n;

/**
 * Period navigation bar shared by the timetable and the calendar: previous / period title / next on one side,
 * date picker, extra actions and "Today" on the other. It reuses the shared {@code calendar-nav} look (the one of
 * the PILOT calendar), so both modules read the same.
 */
public class StudioNavBar extends HorizontalLayout {

    private final Span title = new Span();
    private final Span subtitle = new Span();

    /**
     * @param prev   called by the previous arrow
     * @param next   called by the next arrow
     * @param today  called by the "Today" button
     * @param picker date picker to show (its label is hidden: the bar is self-explanatory)
     * @param extras optional extra controls placed between the picker and "Today"
     */
    public StudioNavBar(String prevLabel, String nextLabel, Runnable prev, Runnable next, Runnable today,
                        DatePicker picker, Component... extras) {
        setWidthFull();
        setPadding(false);
        setSpacing(true);
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        addClassName("calendar-nav");

        Button previous = arrow(VaadinIcon.CHEVRON_LEFT, prevLabel, prev);
        Button following = arrow(VaadinIcon.CHEVRON_RIGHT, nextLabel, next);

        title.addClassName("calendar-nav__title");
        subtitle.addClassName("calendar-nav__subtitle");
        subtitle.setVisible(false);
        Div text = new Div(title, subtitle);
        text.addClassName("calendar-nav__center-text");
        text.getStyle().set("display", "flex").set("flex-direction", "column");

        HorizontalLayout center = new HorizontalLayout(previous, text, following);
        center.setPadding(false);
        center.setSpacing(false);
        center.setAlignItems(FlexComponent.Alignment.CENTER);
        center.addClassName("calendar-nav__center");

        picker.setLabel(null);
        picker.setClearButtonVisible(false);
        picker.addClassName("calendar-nav__picker");
        picker.getElement().setAttribute("aria-label", I18n.t("edyra.studio.nav.date"));

        Button todayButton = new Button(I18n.t("edyra.studio.nav.today"), event -> today.run());
        todayButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        todayButton.addClassName("calendar-nav__today");

        HorizontalLayout actions = new HorizontalLayout(picker);
        actions.add(extras);
        actions.add(todayButton);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        actions.addClassName("calendar-nav__actions");

        add(center, actions);
    }

    private static Button arrow(VaadinIcon icon, String label, Runnable action) {
        Button button = new Button(icon.create(), event -> action.run());
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
        button.addClassName("calendar-nav__arrow");
        button.getElement().setAttribute("aria-label", label);
        return button;
    }

    /**
     * The period currently shown, e.g. "June 2026" or "8 - 14 June".
     */
    public void setTitle(String text) {
        title.setText(text);
    }

    /**
     * Optional second line (e.g. "Updated at 09:12"); blank hides it.
     */
    public void setSubtitle(String text) {
        subtitle.setText(text == null ? "" : text);
        subtitle.setVisible(text != null && !text.isBlank());
    }
}
