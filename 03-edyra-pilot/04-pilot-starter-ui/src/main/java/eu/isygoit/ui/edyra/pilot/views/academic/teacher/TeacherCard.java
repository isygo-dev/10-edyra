package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.StaffImageServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.ProfileCard;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link TeacherMinDto}.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — avatar (downloaded from the linked staff's image) +
 *       (full name over email) on one line.</li>
 *   <li><b>Body</b>   — icon rows: phone, job title, service, site, hire date,
 *       qualifications (all from the linked {@link StaffDto} when available).</li>
 *   <li><b>Enum tags</b> — staff role + contract type + gender — bottom of the body.</li>
 *   <li><b>Footer</b> — teacher status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 *
 * <p>The teacher avatar is the linked staff member's image, so it is
 * downloaded from {@link StaffImageServiceApi} using {@code staffRef.getId()}.
 */
public class TeacherCard extends ProfileCard<TeacherView, Void, TeacherMinDto> {

    private final StaffImageServiceApi staffImageService;
    private final Runnable onRefresh;

    public TeacherCard(TeacherView parentView,
                       TeacherMinDto teacher,
                       StaffImageServiceApi staffImageService,
                       Runnable onRefresh) {
        super(parentView, null, teacher);
        this.staffImageService = staffImageService;
        this.onRefresh = onRefresh;
        initCard();
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /**
     * No static path — the avatar is downloaded from the linked staff member.
     */
    @Override
    protected String profileImagePath() {
        return null;
    }

    /**
     * Downloads the linked staff member's avatar. Returns {@code null} when
     * there is no staff reference (or the service is unavailable), in which
     * case the base keeps the placeholder.
     */
    @Override
    protected ProfileImageLoader profileImageLoader() {
        StaffDto ref = profile != null ? profile.getStaffRef() : null;
        if (staffImageService == null || ref == null || ref.getId() == null) {
            return null;
        }
        return () -> {
            ResponseEntity<Resource> response = staffImageService.downloadImage(ref.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
            return null;
        };
    }

    @Override
    protected String profileFullName() {
        String base = (nz(profile.getFirstName()) + " " + nz(profile.getLastName())).trim();
        if (StringUtils.hasText(base) && !"-".equals(base)) {
            return base;
        }
        // Fallback to the linked staff member's identity
        StaffDto ref = profile.getStaffRef();
        if (ref != null) {
            String fromStaff = (nz(ref.getFirstName()) + " " + nz(ref.getLastName())).trim();
            return StringUtils.hasText(ref.getTitle())
                    ? ref.getTitle().trim() + " " + fromStaff
                    : fromStaff;
        }
        return "-";
    }

    @Override
    protected String profileSubtitle() {
        if (StringUtils.hasText(profile.getEmail())) {
            return profile.getEmail();
        }
        StaffDto ref = profile.getStaffRef();
        return ref != null ? ref.getEmail() : null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — icon rows
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Span profileStatusTag() {
        IEnumTeacherStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(status, "teacher.status");
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags — from the linked StaffDto
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("teacher.card.phone"), profile.getPhone()));
        }

        StaffDto ref = profile.getStaffRef();
        if (ref == null) {
            return;
        }

        if (StringUtils.hasText(ref.getJobTitle())) {
            add(createIconRow(VaadinIcon.BRIEFCASE,
                    I18n.t("teacher.card.jobTitle"), ref.getJobTitle()));
        }
        if (StringUtils.hasText(ref.getService())) {
            add(createIconRow(VaadinIcon.BUILDING,
                    I18n.t("teacher.card.service"), ref.getService()));
        }
        if (StringUtils.hasText(ref.getSite())) {
            add(createIconRow(VaadinIcon.LOCATION_ARROW,
                    I18n.t("teacher.card.site"), ref.getSite()));
        }
        if (ref.getHireDate() != null) {
            add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("teacher.card.hire.date"), ref.getHireDate().toString()));
        }
        if (ref.getQualifications() != null && !ref.getQualifications().isBlank()) {
            add(createIconRow(VaadinIcon.TASKS,
                    I18n.t("teacher.card.qualifications"), ref.getQualifications()));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        StaffDto ref = profile.getStaffRef();
        if (ref == null) {
            return null;
        }

        Span role = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(ref.getRole(), "staff.role");

        Span contractType = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                ref.getContractType(), "staff.contractType");

        Span gender = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(ref.getGender(), "staff.gender");

        return buildEnumTagsRow(role, contractType, gender);
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(createDetailsButton(I18n.t("teacher.card.view.tooltip"),
                () -> parentView.openDetailsDialog(profile)));

        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("teacher.card.delete.tooltip"),
                () -> parentView.deleteTeacher(profile));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    // onCardAttach is intentionally NOT overridden: ProfileCard's default
    // implementation already triggers profileImageLoader() on attach.

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String cardCssClassName() {
        return "wams-teacher-card";
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, profile.getCode());
    }
}
