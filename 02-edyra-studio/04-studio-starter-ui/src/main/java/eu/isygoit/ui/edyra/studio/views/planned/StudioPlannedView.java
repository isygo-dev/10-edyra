package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.view.ManagementVerticalView;

/**
 * Placeholder for a menu entry whose screen is not built yet. It keeps the menu complete and honest:
 * the page says what it will do, who owns the data, and in which release it lands, instead of a blank or 404 page.
 *
 * <p>Replace a subclass by the real view when its story is implemented (keep the same route).
 *
 * <p>i18n keys per page {@code <id>}: {@code edyra.studio.nav.<id>} (title, shared with the menu),
 * {@code edyra.studio.planned.<id>.subtitle} and {@code edyra.studio.planned.<id>.scope.1..3}.
 */
public abstract class StudioPlannedView extends ManagementVerticalView {

    /**
     * Who owns the records the page works on (STUDIO persists them, PILOT is read or written through its API).
     */
    public enum Owner {
        STUDIO("edyra.studio.planned.owner.studio", VaadinIcon.DATABASE),
        PILOT("edyra.studio.planned.owner.pilot", VaadinIcon.CONNECT);

        private final String labelKey;
        private final VaadinIcon icon;

        Owner(String labelKey, VaadinIcon icon) {
            this.labelKey = labelKey;
            this.icon = icon;
        }
    }

    private static final int SCOPE_LINES = 3;

    private final String id;

    /**
     * @param id      page id, last segment of the route and of the nav key (e.g. {@code lesson-plans})
     * @param icon    same icon as the menu entry
     * @param owner   data owner
     * @param release release wave of the backlog (1..5)
     * @param stories user story ids the page delivers (e.g. {@code US-040})
     */
    protected StudioPlannedView(String id, VaadinIcon icon, Owner owner, int release, String... stories) {
        this.id = id;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("studio-planned");

        add(new PageHeader("edyra.studio.nav." + id, "edyra.studio.planned." + id + ".subtitle"));
        add(buildCard(icon, owner, release, stories));
    }

    private Div buildCard(VaadinIcon icon, Owner owner, int release, String[] stories) {
        Div card = new Div();
        card.addClassName("studio-planned__card");

        Div tile = new Div(icon.create());
        tile.addClassName("studio-planned__tile");

        Span status = new Span(I18n.t("edyra.studio.planned.status"));
        status.addClassName("studio-planned__status");

        H3 heading = new H3(I18n.t("edyra.studio.planned.scope.title"));
        heading.addClassName("studio-planned__heading");

        Div list = new Div();
        list.addClassName("studio-planned__scope");
        for (int i = 1; i <= SCOPE_LINES; i++) {
            Icon check = VaadinIcon.CHECK_CIRCLE_O.create();
            check.addClassName("studio-planned__check");
            Span text = new Span(I18n.t("edyra.studio.planned." + id + ".scope." + i));
            Div line = new Div(check, text);
            line.addClassName("studio-planned__line");
            list.add(line);
        }

        Div facts = new Div();
        facts.addClassName("studio-planned__facts");
        facts.add(fact(owner.icon, I18n.t("edyra.studio.planned.owner"), I18n.t(owner.labelKey)));
        facts.add(fact(VaadinIcon.FLAG, I18n.t("edyra.studio.planned.release"), "R" + release));
        if (stories.length > 0) {
            facts.add(fact(VaadinIcon.LIST, I18n.t("edyra.studio.planned.stories"), String.join(", ", stories)));
        }

        Paragraph note = new Paragraph(I18n.t("edyra.studio.planned.note"));
        note.addClassName("studio-planned__note");

        Div body = new Div(status, heading, list, facts, note);
        body.addClassName("studio-planned__body");

        card.add(tile, body);
        return card;
    }

    private static Div fact(VaadinIcon icon, String label, String value) {
        Icon i = icon.create();
        i.addClassName("studio-planned__fact-icon");
        Span l = new Span(label);
        l.addClassName("studio-planned__fact-label");
        Span v = new Span(value);
        v.addClassName("studio-planned__fact-value");
        Div fact = new Div(i, new Div(l, v));
        fact.addClassName("studio-planned__fact");
        return fact;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.nav." + id);
    }
}
