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
 * <p>Following the DTO refactoring, {@link TeacherMinDto} carries only
 * {@code code}, {@code status} and the linked {@link StaffDto} reference. All
 * staff-related data (name, email, phone, job title, service, site, hire date,
 * qualifications) is read from {@link TeacherMinDto#getStaffRef()}; the
 * teacher-specific fields {@code specialization} and teacher-level
 * {@code qualifications} are exposed by {@code TeacherDto} and shown in the
 * details dialog.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — code badge + staff title + full name over staff email.</li>
 *   <li><b>Body</b>   — icon rows: phone, job title, service, site, hire date,
 *       qualifications (all from the staff reference).</li>
 *   <li><b>Enum tags</b> — staff role + contract type + gender.</li>
 *   <li><b>Footer</b> — teacher status (left) + Details / Edit / Delete (right).</li>
 * </ul>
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
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private StaffDto staff() {
        return profile != null ? profile.getStaffRef() : null;
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String cardCssClassName() {
        return "wams-teacher-card";
    }

    @Override
    protected String profileImagePath() {
        return null;
    }

    @Override
    protected ProfileImageLoader profileImageLoader() {
        StaffDto ref = staff();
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

    /**
     * Uses the linked staff member's name — {@link TeacherMinDto} no longer
     * carries {@code firstName}/{@code lastName}.
     */
    @Override
    protected String profileFullName() {
        StaffDto ref = staff();
        if (ref == null) return "-";
        String base = (nz(ref.getFirstName()) + " " + nz(ref.getLastName())).trim();
        return StringUtils.hasText(ref.getTitle()) ? ref.getTitle().trim() + " " + base : base;
    }

    @Override
    protected String profileSubtitle() {
        StaffDto ref = staff();
        return ref != null ? ref.getEmail() : null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — teacher status + staff data
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Span profileStatusTag() {
        IEnumTeacherStatus.Types status = profile.getStatus();
        if (status == null) return null;
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(status, "teacher.status");
    }

    @Override
    protected void buildBodyRows() {
        StaffDto ref = staff();
        if (ref == null) {
            return;
        }

        if (StringUtils.hasText(ref.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("teacher.card.phone"), ref.getPhone()));
        }
        if (StringUtils.hasText(ref.getJobTitle())) {
            add(createIconRow(VaadinIcon.BRIEFCASE,
                    I18n.t("teacher.card.jobTitle"), ref.getJobTitle()));
        }
        if (StringUtils.hasText(ref.getService())) {
            add(createIconRow(VaadinIcon.CUBES,
                    I18n.t("teacher.card.service"), ref.getService()));
        }
        if (StringUtils.hasText(ref.getSite())) {
            add(createIconRow(VaadinIcon.MAP_MARKER,
                    I18n.t("teacher.card.site"), ref.getSite()));
        }
        if (ref.getHireDate() != null) {
            add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("teacher.card.hire.date"), ref.getHireDate().toString()));
        }
        if (StringUtils.hasText(ref.getQualifications())) {
            add(createIconRow(VaadinIcon.DIPLOMA,
                    I18n.t("teacher.card.qualifications"), ref.getQualifications()));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags — staff role, contract, gender
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        StaffDto ref = staff();
        if (ref == null) {
            return null;
        }
        Span role = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(ref.getRole(), "staff.role");
        Span contractType = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                ref.getContractType(), "staff.contract");
        Span gender = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(ref.getGender(), "staff.gender");
        return buildEnumTagsRow(role, contractType, gender);
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(
                createDetailsButton(I18n.t("teacher.card.view.tooltip"),
                        () -> parentView.openDetailsDialog(profile)));
        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));
        Button deleteBtn = createDeleteButton(I18n.t("teacher.card.delete.tooltip"),
                () -> parentView.deleteTeacher(profile));
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    /**
     * Business code (teacher code) as the primary line of the card.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, profile.getCode());
    }
}