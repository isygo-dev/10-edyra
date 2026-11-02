package eu.isygoit.ui.edyra.pilot.views.schoollife;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public final class SchoolLifeRecordCard extends BaseCard<Component, Void> {

    private final String title;
    private final List<Component> rows;
    private final List<Button> actions;
    private final VerticalLayout body = new VerticalLayout();

    public SchoolLifeRecordCard(Component parent, String title, List<Component> rows, List<Button> actions) {
        super(parent, null);
        this.title = title;
        this.rows = rows;
        this.actions = actions;
        body.setPadding(false);
        body.setSpacing(true);
        body.setWidthFull();
        body.addClassName("card__body");
        add(body);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card school-life-record-card";
    }

    @Override
    protected Component buildTitle() {
        return new Span(title == null ? "" : title);
    }

    @Override
    protected List<Button> buildActionButtons() {
        return actions;
    }

    @Override
    protected void buildBodyRows() {
        body.removeAll();
        body.add(rows.toArray(Component[]::new));
    }
}
