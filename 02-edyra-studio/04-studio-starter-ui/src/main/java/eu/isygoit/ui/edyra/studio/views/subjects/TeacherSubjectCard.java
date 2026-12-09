package eu.isygoit.ui.edyra.studio.views.subjects;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.TeacherTeachingCatalog.SubjectRef;

import java.util.List;

public class TeacherSubjectCard extends BaseCodeAssignableCard<TeacherSubjectsView, Void, SubjectRef> {

    public TeacherSubjectCard(TeacherSubjectsView parentView, SubjectRef subject) {
        super(parentView, null, subject);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        Icon icon = VaadinIcon.ABACUS.create();
        icon.addClassName("card__row-icon");
        String title = item.toString();
        Span titleSpan = new Span(title == null || title.isBlank() ? "-" : title);
        titleSpan.addClassName("card__title");
        titleSpan.getElement().setAttribute("title", titleSpan.getText());

        HorizontalLayout row = new HorizontalLayout(icon, titleSpan);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("card__title-row");
        return row;
    }

    @Override
    protected void buildBodyRows() {
        String classes = TeacherSubjectsView.classes(item);
        if (!classes.isBlank()) {
            add(iconRow(VaadinIcon.USERS, I18n.t("edyra.studio.subjects.classes") + ": " + classes));
        }
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button plans = createIconButton(VaadinIcon.EDIT, I18n.t("edyra.studio.nav.lesson-plans"));
        plans.addClickListener(event -> UI.getCurrent().navigate("edyra-studio/lesson-plans"));

        Button assignments = createIconButton(VaadinIcon.TASKS, I18n.t("edyra.studio.nav.assignments"));
        assignments.addClickListener(event -> UI.getCurrent().navigate("edyra-studio/assignments"));
        return List.of(plans, assignments);
    }

    @Override
    protected String codeOf(SubjectRef subject) {
        return subject.code();
    }

    private static HorizontalLayout iconRow(VaadinIcon rowIcon, String text) {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setSpacing(true);
        layout.addClassName("meta-row");
        Icon icon = rowIcon.create();
        Span value = new Span(text);
        value.addClassName("card__row-value");
        layout.add(icon, value);
        layout.expand(value);
        return layout;
    }
}
