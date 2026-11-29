package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DialogLayout;

import java.util.List;
import java.util.function.Function;

/**
 * The lists of the details dialogs (stage history, activities, consents, members), built only from the shared dialog
 * building blocks of {@link DialogLayout}: a stack of cards, each card a wrapping row of small items, and the shared
 * empty-state box. No style of its own.
 */
final class AdmissionTrail {

    private AdmissionTrail() {
    }

    /**
     * One card per entry, or the shared empty-state box when there is none.
     */
    static <T> Component list(List<T> entries, Function<T, Component> rowOf) {
        VerticalLayout list = DialogLayout.stack();
        list.addClassName(DialogLayout.CLASS_LIST);
        if (entries == null || entries.isEmpty()) {
            Span empty = new Span(I18n.t("admission.prospect.details.trail.empty"));
            empty.addClassNames(DialogLayout.CLASS_EMPTY, DialogLayout.CLASS_EMPTY_BOXED);
            list.add(empty);
            return list;
        }
        entries.forEach(entry -> list.add(rowOf.apply(entry)));
        return list;
    }

    /**
     * A card holding its items in a row that wraps.
     */
    static HorizontalLayout row(Component... items) {
        HorizontalLayout row = new HorizontalLayout(items);
        row.addClassNames(DialogLayout.CLASS_CARD, DialogLayout.CLASS_ROW);
        return row;
    }

    /**
     * The title of a card (a name, a subject).
     */
    static Span title(String text) {
        Span title = new Span(text);
        title.addClassName("wams-dlg-card__title");
        return title;
    }

    /**
     * A secondary item of a card (a date, a channel, a note).
     */
    static Span note(String text) {
        Span note = new Span(text);
        note.addClassName(DialogLayout.CLASS_NOTE);
        return note;
    }
}
