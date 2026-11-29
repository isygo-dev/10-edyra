package eu.isygoit.ui.edyra.studio.views.academic.student.record;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PhoneField;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * A card of the student record: read-only values at first, and, when an editor is supplied, an Edit button that swaps
 * the values for the editor with Save / Cancel buttons.
 */
class RecordSection extends Div {

    private static final String EMPTY = "—";

    private final Supplier<List<StudentRecordModel.Entry>> entries;
    private final Supplier<Component> lead;   // optional custom block shown before the fields
    private final Supplier<Editor> editorFactory;
    private final Predicate<Editor> saver;

    private final Div body = new Div();
    private final Button editButton;
    private Editor editor;

    /**
     * @param editorFactory builds a fresh editor filled from the current student; {@code null} = not editable
     * @param saver         applies the editor and persists it; returns true when saved
     */
    RecordSection(StudentRecordModel.Section section,
                  Supplier<List<StudentRecordModel.Entry>> entries,
                  Supplier<Component> lead,
                  Supplier<Editor> editorFactory,
                  Predicate<Editor> saver) {
        this.entries = entries;
        this.lead = lead;
        this.editorFactory = editorFactory;
        this.saver = saver;

        addClassNames("record-section", "record-section--" + section.id());
        body.addClassName("record-section__body");

        Span title = new Span(section.title());
        title.addClassName("record-section__title");
        Div icon = new Div(section.icon().create());
        icon.addClassName("record-section__icon");

        Div header = new Div(icon, title);
        header.addClassName("record-section__header");

        if (editorFactory != null) {
            editButton = new Button(I18n.t("record.edit"), VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            editButton.addClassName("record-section__edit");
            editButton.setTooltipText(I18n.t("record.edit.tooltip"));
            editButton.addClickListener(e -> startEditing());
            header.add(editButton);
        } else {
            editButton = null;
        }

        add(header, body);
        showView();
    }

    /* ══════════════════════════════════════════════════════════════
     * View / edit modes
     * ══════════════════════════════════════════════════════════════ */

    private static Component render(StudentRecordModel.Entry entry) {
        Div field = new Div();
        field.addClassName("record-field");
        if (entry.wide()) {
            field.addClassName("record-field--wide");
        }
        if (entry.heading()) {
            field.addClassName("record-field--heading");
            field.add(new Span(entry.label()));
            return field;
        }
        if (entry.label() != null) {
            Span label = new Span(entry.label());
            label.addClassName("record-field__label");
            field.add(label);
        }
        if (!entry.chips().isEmpty()) {
            Div chips = new Div();
            chips.addClassName("record-field__chips");
            entry.chips().forEach(chip -> {
                Span tag = new Span(chip);
                tag.addClassNames("status-chip", "status-chip--info");
                chips.add(tag);
            });
            field.add(chips);
            return field;
        }
        boolean blank = !StringUtils.hasText(entry.value());
        Span value = new Span(blank ? EMPTY
                : entry.forceLtr() ? PhoneField.forDisplay(entry.value()) : entry.value());
        value.addClassName("record-field__value");
        if (blank) {
            value.addClassName("record-field__value--empty");
        }
        field.add(value);
        return field;
    }

    void showView() {
        editor = null;
        removeClassName("record-section--editing");
        if (editButton != null) {
            editButton.setVisible(true);
        }
        body.removeAll();
        if (lead != null) {
            body.add(lead.get());
        }
        Div grid = new Div();
        grid.addClassName("record-fields");
        entries.get().forEach(entry -> grid.add(render(entry)));
        body.add(grid);
    }

    private void startEditing() {
        editor = editorFactory.get();
        addClassName("record-section--editing");
        editButton.setVisible(false);

        Button save = new Button(I18n.t("record.save"), VaadinIcon.CHECK.create());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        save.addClickListener(e -> {
            if (saver.test(editor)) {
                showView();
            }
        });
        Button cancel = new Button(I18n.t("record.cancel"));
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        cancel.addClickListener(e -> showView());

        Div actions = new Div(cancel, save);
        actions.addClassName("record-section__actions");

        body.removeAll();
        body.add(editor.component(), actions);
    }

    /**
     * The form of one section; {@link #apply} copies it into the student and reports whether it was valid.
     */
    interface Editor {

        static Editor of(Component component, Predicate<StudentDto> applier, Supplier<StudentDto> target) {
            return new Editor() {
                @Override
                public Component component() {
                    return component;
                }

                @Override
                public boolean apply() {
                    return applier.test(target.get());
                }
            };
        }

        Component component();

        boolean apply();
    }
}
