package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * A card that holds a form and folds away when it is not in use: the list of existing items stays in view, the form
 * opens to add or edit one (and the caller closes it again after saving). The header shows what the form is doing
 * ("Add a group" or "Editing: Group A") so the state is visible even when the card is folded.
 */
final class CollapsibleFormCard extends Div {

    private final Details details;
    private final Span title = new Span();
    private final Span state = new Span();
    private final String addTitle;

    /**
     * @param addTitle title while no item is being edited, for example "Add or edit a group"
     * @param content  the form
     */
    CollapsibleFormCard(String addTitle, Component content) {
        this.addTitle = addTitle;
        addClassName("timetable-form-card");
        Icon icon = VaadinIcon.PLUS_CIRCLE_O.create();
        icon.addClassName("timetable-form-card__icon");
        title.addClassName("timetable-form-card__title");
        title.setText(addTitle);
        state.addClassName("timetable-form-card__state");
        state.setVisible(false);
        Div summary = new Div(icon, title, state);
        summary.addClassName("timetable-form-card__summary");
        details = new Details(summary, content);
        details.setOpened(false);
        details.setWidthFull();
        details.addClassName("timetable-form-card__details");
        add(details);
    }

    /**
     * Opens the card; {@code editingLabel} (null: adding) is shown in the header.
     */
    void open(String editingLabel) {
        if (editingLabel == null || editingLabel.isBlank()) {
            state.setVisible(false);
        } else {
            state.setText(editingLabel);
            state.setVisible(true);
        }
        details.setOpened(true);
        // bring the form to the user: on a phone the list above can be long
        getElement().executeJs("this.scrollIntoView({behavior: 'smooth', block: 'nearest'})");
    }

    /**
     * Folds the card back and forgets the "editing" label.
     */
    void close() {
        state.setVisible(false);
        title.setText(addTitle);
        details.setOpened(false);
    }
}
