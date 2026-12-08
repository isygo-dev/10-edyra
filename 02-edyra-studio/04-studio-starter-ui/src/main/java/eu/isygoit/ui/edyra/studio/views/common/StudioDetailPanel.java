package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.util.List;

/**
 * Read-only details dialog in the PILOT look: a headline strip (what and when, with status badges), a titled
 * grid of fields, and a row of quick actions. Used for a lesson and for a calendar event.
 *
 * <p>Build it with {@link #builder(String)}; fields with a blank value are skipped.
 */
public class StudioDetailPanel extends DetailsViewDialog {

    /**
     * A quick action shown as a button; the dialog closes before it runs.
     */
    public record Action(VaadinIcon icon, String label, Runnable run) {
    }

    private StudioDetailPanel(String title, String headline, String subline, List<Span> badges,
                              Div fields, List<Action> actions) {
        super(title);
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
        addClassName("studio-detail-panel");

        Div hero = new Div();
        hero.addClassName("studio-detail-panel__hero");
        Span headlineSpan = new Span(headline);
        headlineSpan.addClassName("studio-detail-panel__headline");
        hero.add(headlineSpan);
        if (subline != null && !subline.isBlank()) {
            Span sub = new Span(subline);
            sub.addClassName("studio-detail-panel__subline");
            hero.add(sub);
        }
        if (!badges.isEmpty()) {
            Div badgeRow = new Div();
            badgeRow.addClassName("studio-detail-panel__badges");
            badges.forEach(badgeRow::add);
            hero.add(badgeRow);
        }
        add(hero);
        add(createSection(I18n.t("edyra.studio.detail.section.details"), fields));

        if (!actions.isEmpty()) {
            Div row = new Div();
            row.addClassName("studio-detail-panel__actions");
            for (Action action : actions) {
                Button button = new Button(action.label(), action.icon().create(), event -> {
                    close();
                    action.run().run();
                });
                button.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                row.add(button);
            }
            add(createSection(I18n.t("edyra.studio.detail.section.actions"), row));
        }
    }

    public static Builder builder(String title) {
        return new Builder(title);
    }

    public static final class Builder {
        private final String title;
        private String headline = "";
        private String subline;
        private final List<Span> badges = new java.util.ArrayList<>();
        private final List<Field> fields = new java.util.ArrayList<>();
        private final List<Action> actions = new java.util.ArrayList<>();

        private record Field(VaadinIcon icon, String label, String value) {
        }

        private Builder(String title) {
            this.title = title;
        }

        public Builder headline(String headline, String subline) {
            this.headline = headline;
            this.subline = subline;
            return this;
        }

        /**
         * @param variant Lumo badge variant: success, error, contrast, primary, or empty for the neutral one
         */
        public Builder badge(String text, String variant) {
            Span badge = new Span(text);
            badge.getElement().getThemeList().add("badge " + variant);
            badges.add(badge);
            return this;
        }

        public Builder field(VaadinIcon icon, String label, String value) {
            fields.add(new Field(icon, label, value));
            return this;
        }

        public Builder action(VaadinIcon icon, String label, Runnable run) {
            actions.add(new Action(icon, label, run));
            return this;
        }

        public StudioDetailPanel build() {
            StudioDetailPanel[] holder = new StudioDetailPanel[1];
            Div grid = new Div();
            grid.addClassName("wams-card__detail-grid");
            holder[0] = new StudioDetailPanel(title, headline, subline, badges, grid, actions);
            // fields go through the dialog's own helper so they look exactly like every other details dialog
            fields.forEach(f -> holder[0].addFieldToGrid(grid, f.icon(), f.label(), f.value(), false));
            return holder[0];
        }
    }
}
