package eu.isygoit.ui.edyra.studio.views.students;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.edyra.feign.pilot.StudentFacadeFeignService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TeacherStudentCard extends ProfileCard<TeacherStudentsView, Void, StudentLookupDto> {

    private final String className;
    private final StudentFacadeFeignService studentService;
    private final Runnable onOpen;

    public TeacherStudentCard(TeacherStudentsView parentView,
                              StudentLookupDto student,
                              String className,
                              StudentFacadeFeignService studentService,
                              Runnable onOpen) {
        super(parentView, null, student);
        this.className = className;
        this.studentService = studentService;
        this.onOpen = onOpen;
        initCard();
        addClassName("wams-card--clickable");
        getElement().setAttribute("tabindex", "0");
        addClickListener(event -> onOpen.run());
        getElement().addEventListener("keydown", event -> onOpen.run())
                .setFilter("event.key === 'Enter'");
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
    protected ProfileImageLoader profileImageLoader() {
        if (studentService == null || profile == null || !StringUtils.hasText(profile.getCode())) {
            return null;
        }
        return () -> StudentImageSupport.download(studentService, profile.getCode());
    }

    @Override
    protected String profileFullName() {
        String fullName = Stream.of(profile.getFirstName(), profile.getLastName())
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" "));
        return StringUtils.hasText(fullName) ? fullName : Objects.toString(profile.getCode(), "-");
    }

    @Override
    protected String profileSubtitle() {
        return null;
    }

    @Override
    protected Span profileStatusTag() {
        return null;
    }

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(className)) {
            add(createIconRow(VaadinIcon.USERS, I18n.t("edyra.studio.students.class"), className));
        }
    }

    @Override
    protected List<Button> buildActionButtons() {
        String tooltip = I18n.t("edyra.studio.student-file.open");
        Button openButton = createDetailsButton(tooltip, onOpen);
        openButton.getElement().setAttribute("aria-label", tooltip);
        openButton.getElement().executeJs("this.addEventListener('click', e => e.stopPropagation())");
        return List.of(openButton);
    }

    @Override
    protected String codeOf(StudentLookupDto student) {
        return student == null ? null : student.getCode();
    }
}
