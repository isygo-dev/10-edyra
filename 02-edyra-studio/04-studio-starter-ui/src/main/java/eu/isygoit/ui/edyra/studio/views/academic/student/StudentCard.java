package eu.isygoit.ui.edyra.studio.views.academic.student;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.StudentImageServiceApi;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link StudentMinDto}.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — avatar + (full name over email) on one line.</li>
 *   <li><b>Body</b>   — icon rows: phone, admission n°, registration n°.</li>
 *   <li><b>Enum tags</b> — gender chip, bottom of the body.</li>
 *   <li><b>Footer</b> — status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 *
 * <p>The avatar is <b>downloaded</b> through {@link StudentImageServiceApi} via
 * {@link #profileImageLoader()} rather than being resolved from a static URL;
 * the placeholder is shown until the bytes arrive.
 *
 * <p>The download is dispatched asynchronously by
 * {@link ProfileCard#onCardAttach(com.vaadin.flow.component.AttachEvent)}
 * through {@link eu.isygoit.async.ContextAwareAsync}, so the Feign call runs
 * off the UI thread with the caller's Spring Security context propagated.
 */
public class StudentCard extends ProfileCard<StudentView, Void, StudentMinDto> {

    private final StudentImageServiceApi imageService;
    private final Runnable onRefresh;

    public StudentCard(StudentView parentView,
                       StudentMinDto student,
                       StudentImageServiceApi imageService,
                       Runnable onRefresh) {
        super(parentView, null, student);
        this.imageService = imageService;
        this.onRefresh = onRefresh;
        initCard();
        if (student.getStatus() != null) {
            addClassName("status-card--" + IEnumStudentStatus.tone(student.getStatus()).name().toLowerCase());
        }
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /**
     * No static path — the image is downloaded via {@link StudentImageServiceApi}
     * (see {@link #profileImageLoader()}). Returning {@code null} makes
     * {@link ProfileCard} render the placeholder until bytes arrive.
     */
    @Override
    protected String profileImagePath() {
        return null;
    }

    /**
     * Downloads the student's avatar. Invoked from {@link ProfileCard}'s
     * default {@code onCardAttach}, which dispatches it on the
     * {@link eu.isygoit.async.ContextAwareAsync} executor so that the
     * authenticated Feign call runs off the UI thread with the security
     * context propagated.
     */
    @Override
    protected ProfileImageLoader profileImageLoader() {
        if (imageService == null || profile == null || profile.getId() == null) {
            return null;
        }
        return () -> {
            ResponseEntity<Resource> response = imageService.downloadImage(profile.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
            return null;
        };
    }

    @Override
    protected String profileFullName() {
        String base = (nz(profile.getFirstName()) + " " + nz(profile.getLastName())).trim();
        return StringUtils.hasText(profile.getTitle())
                ? profile.getTitle().trim() + " " + base
                : base;
    }

    @Override
    protected String profileSubtitle() {
        return profile.getEmail();
    }

    /* ══════════════════════════════════════════════════════════════
     * Body
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Span profileStatusTag() {
        IEnumStudentStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        return eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.of(status, "student.status");
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("student.card.phone"), PhoneField.forDisplay(profile.getPhone())));
        }
        if (StringUtils.hasText(profile.getAdmissionNumber())) {
            add(createIconRow(VaadinIcon.CLIPBOARD_CHECK,
                    I18n.t("student.card.admissionNumber"), profile.getAdmissionNumber()));
        }
        if (StringUtils.hasText(profile.getRegistrationNumber())) {
            add(createIconRow(VaadinIcon.FILE_TEXT_O,
                    I18n.t("student.card.registrationNumber"), profile.getRegistrationNumber()));
        }
        if (profile.getEnrollmentDate() != null) {
            add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("student.card.enrollmentDate"),
                    StudioGridColumns.date(profile.getEnrollmentDate())));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        Span gender = eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.of(
                profile.getGender(), "student.gender");
        return buildEnumTagsRow(gender);
    }

    // NOTE: onCardAttach is intentionally NOT overridden here — ProfileCard's
    // default implementation already dispatches profileImageLoader()
    // asynchronously through ContextAwareAsync on attach and swaps the avatar
    // in once the bytes are downloaded.

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.studio.views.common.StudioCardIcons.eye(createDetailsButton(I18n.t("student.card.view.tooltip"),
                () -> parentView.openDetailsDialog(profile)));

        Button editBtn = createEditButton(I18n.t("student.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        // Entity-specific action: sits between Edit and Delete (Delete stays last).
        Button parentsBtn = createIconButton(VaadinIcon.USER_HEART, I18n.t("student.card.parents.tooltip"));
        parentsBtn.addClickListener(e -> parentView.openParentsDialog(profile));

        Button recordBtn = createIconButton(VaadinIcon.FILE_TEXT_O, I18n.t("student.card.record.tooltip"));
        recordBtn.addClickListener(e -> parentView.openRecord(profile));

        Button incidentBtn = createIconButton(
                VaadinIcon.WARNING, I18n.t("student.card.incident.tooltip"));
        incidentBtn.addClickListener(e -> parentView.openCreateIncident(profile));

        Button statusBtn = createIconButton(VaadinIcon.EXCHANGE, I18n.t("student.card.status.tooltip"));
        statusBtn.addClickListener(e -> parentView.openChangeStatusDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("student.card.delete.tooltip"),
                () -> parentView.deleteStudent(profile));

        // Contextual actions: a terminal status leaves nothing to change; incidents need a student at school.
        IEnumStudentStatus.Types status = profile.getStatus();
        List<Button> actions = new java.util.ArrayList<>(List.of(detailsBtn, editBtn, parentsBtn, recordBtn));
        if (status == null || IEnumStudentStatus.isActive(status)) {
            actions.add(incidentBtn);
        }
        if (status == null || !IEnumStudentStatus.nextStatuses(status).isEmpty()) {
            actions.add(statusBtn);
        }
        Button historyBtn = createIconButton(VaadinIcon.TIME_BACKWARD, I18n.t("status.history.tooltip"));
        historyBtn.addClickListener(e -> parentView.openHistoryDialog(profile));
        actions.add(historyBtn);
        actions.add(deleteBtn);
        return actions;
    }

    @Override
    protected String codeOf(StudentMinDto object) {
        return object.getCode();
    }
}
