package eu.isygoit.ui.edyra.studio.views.classes;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardIcons;

import java.util.List;
import java.util.Objects;

public class TeacherClassCard extends ProfileCard<TeacherClassesView, Void, TeacherClassDto> {

    public TeacherClassCard(TeacherClassesView parentView, TeacherClassDto schoolClass) {
        super(parentView, null, schoolClass);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected String profileImagePath() {
        return null;
    }

    @Override
    protected String profileFullName() {
        return profile.getName() == null || profile.getName().isBlank()
                ? Objects.toString(profile.getCode(), "-")
                : profile.getName();
    }

    @Override
    protected String profileSubtitle() {
        return profile.getCode();
    }

    @Override
    protected Span profileStatusTag() {
        return null;
    }

    @Override
    protected void buildBodyRows() {
        addIfPresent(VaadinIcon.BUILDING, "edyra.studio.classes.level", profile.getLevelCode());
        addIfPresent(VaadinIcon.BUILDING, "edyra.studio.classes.section", profile.getSectionCode());
        addIfPresent(VaadinIcon.CALENDAR, "edyra.studio.classes.school-year", profile.getSchoolYear());
        add(createIconRow(VaadinIcon.USERS,
                I18n.t("edyra.studio.classes.student-count"), Integer.toString(profile.getStudentCount())));
        addIfPresent(VaadinIcon.BOOK, "edyra.studio.classes.subjects",
                TeacherClassesView.subjectsOf(profile));
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button openButton = createDetailsButton(I18n.t("edyra.studio.classes.open"),
                () -> parentView.openClassSheet(profile));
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
}
