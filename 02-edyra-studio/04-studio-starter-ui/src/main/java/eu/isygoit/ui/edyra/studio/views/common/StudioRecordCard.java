package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.ArrayList;
import java.util.List;

/**
 * The card of one teacher record, built on the shared {@link BaseCard} so it looks exactly like the PILOT cards
 * (header with icon and title, icon rows, status chip and action buttons in the footer, extra actions in the "..."
 * menu). Assemble it with {@link #of(VaadinIcon, String)} and finish with {@link Builder#build()}; fields with a
 * blank value are skipped.
 */
public final class StudioRecordCard extends BaseCard<Component, Void> {

    private record Row(VaadinIcon icon, String text) {
    }

    private record Action(VaadinIcon icon, String tooltip, Runnable run, boolean danger) {
    }

    private final VaadinIcon icon;
    private final String title;
    private final String subtitle;
    private final Span status;
    private final List<Span> tags;
    private final List<Row> rows;
    private final List<Action> actions;

    private StudioRecordCard(Builder builder) {
        super(null, null);
        this.icon = builder.icon;
        this.title = builder.title;
        this.subtitle = builder.subtitle;
        this.status = builder.status;
        this.tags = List.copyOf(builder.tags);
        this.rows = List.copyOf(builder.rows);
        this.actions = List.copyOf(builder.actions);
        initCard();
        if (builder.onClick != null) {
            addClassName("wams-card--clickable");
            getElement().setAttribute("tabindex", "0");
            addClickListener(event -> builder.onClick.run());
            getElement().addEventListener("keydown", event -> builder.onClick.run())
                    .setFilter("event.key === 'Enter'");
        }
    }

    public static Builder of(VaadinIcon icon, String title) {
        return new Builder(icon, title);
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        Icon titleIcon = icon.create();
        titleIcon.addClassName("card__row-icon");
        Span titleSpan = new Span(title == null || title.isBlank() ? "-" : title);
        titleSpan.addClassName("card__title");
        titleSpan.getElement().setAttribute("title", titleSpan.getText());
        HorizontalLayout row = new HorizontalLayout(titleIcon, titleSpan);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("card__title-row");
        // The status chip sits at the left of the footer, like in the PILOT cards.
        footerStatusTag = status;
        return row;
    }

    @Override
    protected List<Button> buildActionButtons() {
        List<Button> buttons = new ArrayList<>();
        for (Action action : actions) {
            Button button = action.danger()
                    ? createDangerIconButton(action.icon(), action.tooltip())
                    : createIconButton(action.icon(), action.tooltip());
            button.getElement().setAttribute("aria-label", action.tooltip());
            button.addClickListener(event -> action.run().run());
            // A click on an action must not also activate the whole card.
            button.getElement().executeJs("this.addEventListener('click', e => e.stopPropagation())");
            buttons.add(button);
        }
        return buttons;
    }

    @Override
    protected void buildBodyRows() {
        if (subtitle != null && !subtitle.isBlank()) {
            Span sub = new Span(subtitle);
            sub.addClassName("card__row-value");
            add(sub);
        }
        rows.forEach(row -> add(iconRow(row)));
    }

    @Override
    protected Component buildEnumTags() {
        if (tags.isEmpty()) {
            return null;
        }
        HorizontalLayout layout = new HorizontalLayout();
        layout.setSpacing(true);
        layout.setPadding(false);
        layout.getStyle().set("flex-wrap", "wrap");
        tags.forEach(layout::add);
        return layout;
    }

    private static HorizontalLayout iconRow(Row row) {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setSpacing(true);
        layout.addClassName("meta-row");
        Icon rowIcon = row.icon().create();
        Span text = new Span(row.text());
        text.addClassName("card__row-value");
        layout.add(rowIcon, text);
        layout.expand(text);
        return layout;
    }

    /**
     * Fluent assembly of a {@link StudioRecordCard}.
     */
    public static final class Builder {

        private final VaadinIcon icon;
        private final String title;
        private String subtitle;
        private Span status;
        private final List<Span> tags = new ArrayList<>();
        private final List<Row> rows = new ArrayList<>();
        private final List<Action> actions = new ArrayList<>();
        private Runnable onClick;

        private Builder(VaadinIcon icon, String title) {
            this.icon = icon;
            this.title = title;
        }

        public Builder subtitle(String text) {
            this.subtitle = text;
            return this;
        }

        /**
         * The status chip, shown at the left of the footer.
         */
        public Builder status(Span chip) {
            this.status = chip;
            return this;
        }

        /**
         * An extra chip (type, category...), shown above the footer.
         */
        public Builder tag(Span chip) {
            if (chip != null) {
                tags.add(chip);
            }
            return this;
        }

        /**
         * An icon row of the body; skipped when {@code text} is blank.
         */
        public Builder row(VaadinIcon rowIcon, String text) {
            if (text != null && !text.isBlank()) {
                rows.add(new Row(rowIcon, text));
            }
            return this;
        }

        /**
         * An icon row "label: value"; skipped when {@code value} is blank.
         */
        public Builder row(VaadinIcon rowIcon, String label, String value) {
            return value == null || value.isBlank() ? this : row(rowIcon, label + ": " + value);
        }

        public Builder action(VaadinIcon actionIcon, String tooltip, Runnable run) {
            actions.add(new Action(actionIcon, tooltip, run, false));
            return this;
        }

        /**
         * A destructive action (red); list it last.
         */
        public Builder dangerAction(VaadinIcon actionIcon, String tooltip, Runnable run) {
            actions.add(new Action(actionIcon, tooltip, run, true));
            return this;
        }

        /**
         * Makes the whole card activatable (click or Enter).
         */
        public Builder onClick(Runnable run) {
            this.onClick = run;
            return this;
        }

        public StudioRecordCard build() {
            return new StudioRecordCard(this);
        }
    }
}
