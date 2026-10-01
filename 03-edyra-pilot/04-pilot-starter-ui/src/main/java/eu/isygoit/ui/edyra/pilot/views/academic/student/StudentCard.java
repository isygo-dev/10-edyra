package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard.ChipColor;
import eu.isygoit.ui.common.card.ProfileCard;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Card view for a single {@link StudentMinDto}.
 *
 * <p>Layout:
 * <ul>
 *   <li><b>Header</b> — avatar + (full name over email) on one line
 *       (inherited from {@link ProfileCard}).</li>
 *   <li><b>Body</b>   — icon rows: phone, admission n°, registration n°.</li>
 *   <li><b>Enum tags</b> — gender chip, at the bottom of the body
 *       (immediately above the footer separator).</li>
 *   <li><b>Footer</b> — status tag (left) + Details / Edit / Delete (right).</li>
 * </ul>
 */
public class StudentCard extends ProfileCard<StudentView, Void, StudentMinDto> {

    private final Runnable onRefresh;

    public StudentCard(StudentView parentView, StudentMinDto student, Runnable onRefresh) {
        super(parentView, null, student);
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
        return profile.getImagePath();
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

    @Override
    protected Span profileStatusTag() {
        IEnumStudentStatus.Types status = profile.getStatus();
        if (status == null) {
            return null;
        }
        String name  = status.name();
        String label = I18n.t("student.status." + name.toLowerCase());
        Span chip = buildStatusChip(label, ChipColor.fromStatus(name));
        chip.getElement().setAttribute("title", label);
        return chip;
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — icon rows only (enum tags go through buildEnumTags)
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        if (StringUtils.hasText(profile.getPhone())) {
            add(createIconRow(VaadinIcon.PHONE,
                    I18n.t("student.card.phone"), profile.getPhone()));
        }
        if (StringUtils.hasText(profile.getAdmissionNumber())) {
            add(createIconRow(VaadinIcon.CLIPBOARD_CHECK,
                    I18n.t("student.card.admissionNumber"), profile.getAdmissionNumber()));
        }
        if (StringUtils.hasText(profile.getRegistrationNumber())) {
            add(createIconRow(VaadinIcon.FILE_TEXT_O,
                    I18n.t("student.card.registrationNumber"), profile.getRegistrationNumber()));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Enum tags — bottom of the body, above the footer separator
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildEnumTags() {
        Span gender = buildEnumChip(
                profile.getGender(),
                "student.gender",
                ChipColor.INFO,
                "student.card.gender");
        return buildEnumTagsRow(gender);
    }

    /* ══════════════════════════════════════════════════════════════
     * Actions — Details → Edit → Delete
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createDetailsButton(I18n.t("student.card.view.tooltip"),
                () -> parentView.openDetailsDialog(profile));

        Button editBtn = createEditButton(I18n.t("student.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(profile));

        Button deleteBtn = createDeleteButton(I18n.t("student.card.delete.tooltip"),
                () -> parentView.deleteStudent(profile));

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