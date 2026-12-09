package eu.isygoit.ui.edyra.studio.views.classes;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardIcons;

import java.util.List;
import java.util.Objects;

public class TeacherClassCard extends BaseCodeAssignableCard<TeacherClassesView, Void, TeacherClassDto> {

    public TeacherClassCard(TeacherClassesView parentView, TeacherClassDto schoolClass) {
        super(parentView, null, schoolClass);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        String title = item.getName() == null || item.getName().isBlank()
                ? Objects.toString(item.getCode(), "-")
                : item.getName();
        return buildTitleSpan(title, title);
    }

    @Override
    protected void buildBodyRows() {
        addIfPresent(VaadinIcon.BUILDING, "edyra.studio.classes.level", item.getLevelCode());
        addIfPresent(VaadinIcon.BUILDING, "edyra.studio.classes.section", item.getSectionCode());
        addIfPresent(VaadinIcon.CALENDAR, "edyra.studio.classes.school-year", item.getSchoolYear());
        add(createIconRow(VaadinIcon.USERS,
                I18n.t("edyra.studio.classes.student-count"), Integer.toString(item.getStudentCount())));
        addIfPresent(VaadinIcon.BOOK, "edyra.studio.classes.subjects",
                TeacherClassesView.subjectsOf(item));
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button openButton = createDetailsButton(I18n.t("edyra.studio.classes.open"),
                () -> parentView.openClassSheet(item));
        return List.of(StudioCardIcons.eye(openButton));
    }

    @Override
    protected String codeOf(TeacherClassDto schoolClass) {
        return schoolClass.getCode();
    }

    private void addIfPresent(VaadinIcon icon, String labelKey, String value) {
        if (value != null && !value.isBlank()) {
            add(createIconRow(icon, I18n.t(labelKey), value));
        }
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("wams-profile-card__row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("wams-profile-card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("wams-profile-card__row-label");

        Span valueSpan = new Span(value == null || value.isBlank() ? "-" : value);
        valueSpan.addClassName("wams-profile-card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }
}
