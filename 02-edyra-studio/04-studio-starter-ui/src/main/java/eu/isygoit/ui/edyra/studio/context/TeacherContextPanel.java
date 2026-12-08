package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.shared.communication.PushMode;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.StateView;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * "Who am I" block of the teacher dashboard: the teacher's identity and teaching profile when the account is linked,
 * otherwise a {@link StateView} that says exactly why it is not (not linked, not a teacher, inactive, ambiguous) or
 * that PILOT could not be reached (with a retry). Data comes from {@link TeacherContextHolder}, never from a local
 * copy.
 */
public class TeacherContextPanel extends Div {

    private final TeacherContextHolder holder;

    public TeacherContextPanel(TeacherContextHolder holder) {
        this.holder = holder;
        setWidthFull();
        addClassName("studio-teacher-context");
        showLoading();
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        event.getUI().getPushConfiguration().setPushMode(PushMode.AUTOMATIC);
        load(event.getUI(), false);
    }

    private void load(UI ui, boolean forceRefresh) {
        showLoading();
        (forceRefresh ? holder.refresh() : holder.load())
                .thenAccept(result -> ui.access(() -> render(ui, result)));
    }

    private void render(UI ui, TeacherContextResult result) {
        removeAll();
        getElement().setAttribute("aria-busy", "false");
        add(switch (result.status()) {
            case LINKED -> profileCard(result.context(), false);
            case INACTIVE -> inactive(result.context());
            case NOT_LINKED -> new StateView(StateView.Kind.INFO,
                    "edyra.studio.context.not.linked.title", "edyra.studio.context.not.linked.message");
            case NOT_A_TEACHER -> new StateView(StateView.Kind.INFO,
                    "edyra.studio.context.not.teacher.title", "edyra.studio.context.not.teacher.message");
            case AMBIGUOUS -> new StateView(StateView.Kind.WARNING,
                    "edyra.studio.context.ambiguous.title", "edyra.studio.context.ambiguous.message");
            case UNAVAILABLE -> new StateView(StateView.Kind.ERROR,
                    "edyra.studio.context.unavailable.title", "edyra.studio.context.unavailable.message")
                    .withDetail(I18n.t("edyra.studio.context.reference", result.reference()))
                    .withRetry(() -> load(ui, true));
        });
    }

    private void showLoading() {
        removeAll();
        getElement().setAttribute("aria-busy", "true");
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.getElement().setAttribute("aria-label", I18n.t("edyra.studio.context.loading"));
        add(bar);
    }

    private Component inactive(TeacherContextDto dto) {
        VerticalLayout layout = new VerticalLayout(
                new StateView(StateView.Kind.WARNING,
                        "edyra.studio.context.inactive.title", "edyra.studio.context.inactive.message"),
                profileCard(dto, true));
        layout.setPadding(false);
        return layout;
    }

    private Component profileCard(TeacherContextDto dto, boolean muted) {
        String fullName = Stream.of(dto.getTitle(), dto.getFirstName(), dto.getLastName())
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" "));

        Avatar avatar = new Avatar(fullName);

        H3 name = new H3(fullName);
        name.addClassName("studio-teacher-context__name");

        Span code = new Span(dto.getTeacherCode());
        code.getElement().getThemeList().add("badge contrast");

        HorizontalLayout title = new HorizontalLayout(name, code);
        title.setAlignItems(FlexComponent.Alignment.CENTER);
        title.setSpacing(true);

        VerticalLayout text = new VerticalLayout(title);
        text.setPadding(false);
        text.setSpacing(false);
        profileLine("edyra.studio.context.main.subject", dto.getMainSubject()).ifPresent(text::add);
        if (dto.getTeachingLevels() != null && !dto.getTeachingLevels().isEmpty()) {
            profileLine("edyra.studio.context.levels", String.join(", ", dto.getTeachingLevels())).ifPresent(text::add);
        }

        HorizontalLayout card = new HorizontalLayout(avatar, text);
        card.setWidthFull();
        card.setAlignItems(FlexComponent.Alignment.CENTER);
        card.addClassName("studio-teacher-context__card");
        if (muted) {
            card.getStyle().set("opacity", "0.6");
        }
        return card;
    }

    private static java.util.Optional<Component> profileLine(String labelKey, String value) {
        if (!StringUtils.hasText(value) || Objects.isNull(labelKey)) {
            return java.util.Optional.empty();
        }
        Span line = new Span(I18n.t(labelKey) + ": " + value);
        line.addClassName("studio-teacher-context__line");
        line.getStyle().set("color", "var(--lumo-secondary-text-color)");
        return java.util.Optional.of(line);
    }
}
