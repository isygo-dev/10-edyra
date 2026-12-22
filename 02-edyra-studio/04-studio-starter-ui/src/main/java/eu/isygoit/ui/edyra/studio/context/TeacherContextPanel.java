package eu.isygoit.ui.edyra.studio.context;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.shared.communication.PushMode;
import eu.isygoit.api.StaffImageServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.response.UserDataResponseDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.remote.ims.AccountImageService;
import eu.isygoit.remote.ims.AccountService;
import eu.isygoit.ui.common.component.StateView;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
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

    private static final Logger log = LoggerFactory.getLogger(TeacherContextPanel.class);

    private final TeacherContextHolder holder;
    private final StaffImageServiceApi staffImageService;
    private final AccountService accountService;
    private final AccountImageService accountImageService;
    private Long cachedPhotoStaffId;
    private byte[] cachedPhotoBytes;
    private boolean photoLoaded;

    public TeacherContextPanel(TeacherContextHolder holder,
                               StaffImageServiceApi staffImageService,
                               AccountService accountService,
                               AccountImageService accountImageService) {
        this.holder = holder;
        this.staffImageService = staffImageService;
        this.accountService = accountService;
        this.accountImageService = accountImageService;
        setWidthFull();
        addClassName("studio-teacher-context");
        showLoading();
    }

    private static byte[] imageBytes(ResponseEntity<Resource> response) throws IOException {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return null;
        }
        byte[] bytes = response.getBody().getContentAsByteArray();
        return bytes.length == 0 ? null : bytes;
    }

    private static void showPhoto(Long staffId, byte[] bytes, Avatar avatar, Image photo) {
        photo.setSrc(new StreamResource("teacher-photo-" + staffId,
                () -> new ByteArrayInputStream(bytes)));
        photo.setVisible(true);
        avatar.setVisible(false);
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
            case LINKED -> profileCard(ui, result.context(), false);
            case INACTIVE -> inactive(ui, result.context());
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

    private Component inactive(UI ui, TeacherContextDto dto) {
        VerticalLayout layout = new VerticalLayout(
                new StateView(StateView.Kind.WARNING,
                        "edyra.studio.context.inactive.title", "edyra.studio.context.inactive.message"),
                profileCard(ui, dto, true));
        layout.setPadding(false);
        return layout;
    }

    private Component profileCard(UI ui, TeacherContextDto dto, boolean muted) {
        String fullName = Stream.of(dto.getTitle(), dto.getFirstName(), dto.getLastName())
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" "));

        Avatar avatar = new Avatar(fullName);
        avatar.addClassName("studio-teacher-context__avatar");
        Image photo = new Image();
        photo.setAlt(fullName);
        photo.setVisible(false);
        photo.addClassName("studio-teacher-context__photo");
        Div portrait = new Div(avatar, photo);
        portrait.addClassName("studio-teacher-context__portrait");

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
        profileLine("edyra.studio.context.main.subject", dto.getMainSubjectName()).ifPresent(text::add);
        if (dto.getSecondarySubjectNames() != null && !dto.getSecondarySubjectNames().isEmpty()) {
            profileLine("edyra.studio.context.secondary.subjects",
                    String.join(", ", dto.getSecondarySubjectNames())).ifPresent(text::add);
        }
        if (dto.getTeachingLevels() != null && !dto.getTeachingLevels().isEmpty()) {
            profileLine("edyra.studio.context.levels", String.join(", ", dto.getTeachingLevels())).ifPresent(text::add);
        }

        HorizontalLayout card = new HorizontalLayout(portrait, text);
        card.setWidthFull();
        card.setAlignItems(FlexComponent.Alignment.CENTER);
        card.addClassName("studio-teacher-context__card");
        card.expand(text);
        if (muted) {
            card.getStyle().set("opacity", "0.6");
        }
        loadPhoto(ui, dto.getStaffId(), dto.getStaffCode(), avatar, photo);
        return card;
    }

    private void loadPhoto(UI ui, Long staffId, String staffCode, Avatar avatar, Image photo) {
        if (photoLoaded && Objects.equals(staffId, cachedPhotoStaffId) && cachedPhotoBytes != null) {
            showPhoto(staffId, cachedPhotoBytes, avatar, photo);
            return;
        }
        ContextAwareAsync.supplyAsync(() -> {
            try {
                byte[] teacherPhoto = staffId == null ? null : loadStaffPhoto(staffId);
                return teacherPhoto != null ? teacherPhoto : loadConnectedUserPhoto();
            } catch (IOException failure) {
                throw new UncheckedIOException(failure);
            }
        }).whenComplete((bytes, failure) -> ui.access(() -> {
            if (failure != null) {
                log.warn("Could not load staff photo or connected-user fallback for {}", staffCode, failure);
                return;
            }
            if (bytes == null) {
                return;
            }
            cachedPhotoStaffId = staffId;
            cachedPhotoBytes = bytes;
            photoLoaded = true;
            showPhoto(staffId, bytes, avatar, photo);
        }));
    }

    private byte[] loadStaffPhoto(Long staffId) throws IOException {
        try {
            return imageBytes(staffImageService.downloadImage(staffId));
        } catch (FeignException failure) {
            if (failure.status() == 404) {
                return null;
            }
            throw failure;
        }
    }

    private byte[] loadConnectedUserPhoto() throws IOException {
        ResponseEntity<UserDataResponseDto> userResponse = accountService.connectedUser();
        if (userResponse == null || !userResponse.getStatusCode().is2xxSuccessful()
                || userResponse.getBody() == null || userResponse.getBody().getId() == null) {
            log.warn("Could not resolve the connected user to load a fallback teacher photo");
            return null;
        }
        try {
            return imageBytes(accountImageService.downloadImage(userResponse.getBody().getId()));
        } catch (FeignException failure) {
            if (failure.status() == 404) {
                return null;
            }
            throw failure;
        }
    }
}
