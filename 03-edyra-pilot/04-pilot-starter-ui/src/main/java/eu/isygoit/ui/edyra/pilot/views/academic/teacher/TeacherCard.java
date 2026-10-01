package eu.isygoit.ui.edyra.pilot.views.academic.teacher;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard.ChipColor;
import eu.isygoit.ui.common.card.ProfileCard;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link TeacherMinDto}.
 *
 * <p>Layout (inherited from {@link ProfileCard}):
 * <ul>
 *   <li><b>Header</b> — avatar (from the linked staff's {@code imagePath} when
 *       present) + (full name over email) on one line.</li>
 *   <li><b>Body</b>   — icon rows: phone, job title, service, site, hire date,
 *       qualifications (all from the linked {@link StaffDto} when available).</li>
 *   <li><b>Enum tags</b> — staff role + contract type + gender — bottom of the body.</li>
 *   <li><b>Footer</b> — teacher status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 *
 * <p>Fields of {@link TeacherMinDto} represented:
 * <pre>
 *   firstName      -> part of full name
 *   lastName       -> part of full name
 *   email          -> header subtitle
 *   phone          -> icon row (PHONE)
 *   status         -> footer tag (ACTIVE / ON_LEAVE / RESIGNED)
 *   staffRef       -> avatar + extra body rows + enum tags
 *   code / id      -> intentionally not shown
 * </pre>
 */
public class TeacherCard extends ProfileCard<TeacherView, Void, TeacherMinDto> {

    private final Runnable onRefresh;

    public TeacherCard(TeacherView parentView, TeacherMinDto teacher, Runnable onRefresh) {
        super(parentView, null, teacher);
        this.onRefresh = onRefresh;
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile accessors
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected String profileImagePath() {
        StaffDto ref = profile.getStaffRef();
        if (ref != null && StringUtils.hasText(ref.getImagePath())) {
            return ref.getImagePath();
        }
        return null;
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

    @Override
    protected Span profileStatusTag() {
        IEnumTeacherStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        String label = translate("teacher.status." + status.name().toLowerCase(), status);
        Span chip = buildStatusChip(label, ChipColor.fromTeacherStatus(status.name()));
        chip.getElement().setAttribute("title", label);
        return chip;
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — icon rows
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
     * Enum tags — from the linked StaffDto
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        StaffDto ref = profile.getStaffRef();
        if (ref == null) {
            return null;
        }

        Span role = buildEnumChip(
                ref.getRole(),
                "staff.role",
                ChipColor.SUCCESS,
                "staff.field.role");

        Span contractType = buildEnumChip(
                ref.getContractType(),
                "staff.contractType",
                ChipColor.WARNING,
                "staff.field.contractType");

        Span gender = buildEnumChip(
                ref.getGender(),
                "staff.gender",
                ChipColor.INFO,
                "staff.field.gender");

        return buildEnumTagsRow(role, contractType, gender);
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createDetailsButton(I18n.t("teacher.card.view.tooltip"),
                () -> parentView.openDetailsDialog(profile));

        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("teacher.card.delete.tooltip"),
                () -> parentView.deleteTeacher(profile));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}