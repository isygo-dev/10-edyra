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
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.edyra.pilot.views.common.PilotGridColumns;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link TeacherMinDto}.
 *
 * <p>Department and service display their <b>resolved name</b> (via
 * {@link TeacherView#departmentName(String)} / {@link TeacherView#serviceName(String)});
 * the stored code is exposed through the native {@code title} attribute on the
 * row (browser tooltip).
 *
 * <p>{@link StaffDto#getQualifications()} is a list — it is joined with
 * {@code ", "} and the row is skipped entirely when the list is null or empty.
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

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static boolean hasEntries(List<String> values) {
        return values != null && !values.isEmpty();
    }

    private StaffDto staff() {
        return profile != null ? profile.getStaffRef() : null;
    }

    private Component iconRowWithTooltip(VaadinIcon icon, String label, String value, String tooltip) {
        Component row = createIconRow(icon, label, value);
        if (tooltip != null && !tooltip.isBlank()
                && value != null && !value.isBlank()
                && !tooltip.equals(value)) {
            row.getElement().setAttribute("title", tooltip);
            row.getElement().getStyle().set("cursor", "help");
        }
        return row;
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
     * Body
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
        if (ref == null) return;

        if (StringUtils.hasText(ref.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("teacher.card.phone"), PhoneField.forDisplay(ref.getPhone())));
        }
        if (StringUtils.hasText(ref.getJobTitle())) {
            add(createIconRow(VaadinIcon.BRIEFCASE,
                    I18n.t("teacher.card.jobTitle"), ref.getJobTitle()));
        }
        if (StringUtils.hasText(ref.getDepartment())) {
            add(iconRowWithTooltip(VaadinIcon.BUILDING,
                    I18n.t("staff.field.department"),
                    parentView.departmentName(ref.getDepartment()),
                    ref.getDepartment()));
        }
        if (StringUtils.hasText(ref.getService())) {
            add(iconRowWithTooltip(VaadinIcon.CUBES,
                    I18n.t("staff.field.service"),
                    parentView.serviceName(ref.getService()),
                    ref.getService()));
        }
        if (StringUtils.hasText(ref.getSite())) {
            add(createIconRow(VaadinIcon.MAP_MARKER,
                    I18n.t("teacher.card.site"), ref.getSite()));
        }
        if (ref.getHireDate() != null) {
            add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("teacher.card.hire.date"), PilotGridColumns.date(ref.getHireDate())));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        StaffDto ref = staff();
        if (ref == null) return null;
        Span role = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(ref.getRole(), "staff.role");
        Span contractType = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                ref.getContractType(), "staff.contract");
        Span gender = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(ref.getGender(), "staff.gender");
        return buildEnumTagsRow(role, contractType, gender);
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons.eye(
                createDetailsButton(I18n.t("teacher.card.view.tooltip"),
                        () -> parentView.openDetailsDialog(profile)));
        Button editBtn = createEditButton(I18n.t("teacher.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));
        Button incidentBtn = createIconButton(
                VaadinIcon.WARNING, I18n.t("teacher.card.incident.tooltip"));
        incidentBtn.addClickListener(e -> parentView.openCreateIncident(profile));
        Button deleteBtn = createDeleteButton(I18n.t("teacher.card.delete.tooltip"),
                () -> parentView.deleteTeacher(profile));
        return List.of(detailsBtn, editBtn, incidentBtn, deleteBtn);
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, profile.getCode());
    }
}