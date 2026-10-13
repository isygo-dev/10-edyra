package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Changes the {@code status} of an enrollment to one of the transitions allowed from the current
 * status (single plain form).
 */
public class ChangeEnrollmentStatusDialog extends PilotActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final EnrollmentDto enrollment;

    private ComboBox<IEnumEnrollmentStatus.Types> statusCombo;

    public ChangeEnrollmentStatusDialog(EnrollmentView parentView,
                                        EnrollmentServiceApi enrollmentService,
                                        EnrollmentDto enrollment,
                                        Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.change.status.title",
                enrollment.getStudentName() != null ? enrollment.getStudentName() : ""), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.change.status.button"));
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_S);

        buildForm();
    }

    private void buildForm() {
        FormLayout form = PilotDialogLayout.responsiveForm();

        List<IEnumEnrollmentStatus.Types> possible = getPossibleStatuses(enrollment.getStatus());

        // Enum-typed combo
        statusCombo = new ComboBox<>(I18n.t("enrollment.field.status"));
        statusCombo.setItems(possible);
        statusCombo.setItemLabelGenerator(s -> I18n.t("enrollment.status." + s.name()));
        statusCombo.setRequired(true);

        form.add(statusCombo);
        add(form);
    }

    /**
     * Allowed transitions from the current status — mirrors the previous client-side rules.
     */
    private List<IEnumEnrollmentStatus.Types> getPossibleStatuses(IEnumEnrollmentStatus.Types current) {
        if (current == null) return Arrays.asList(IEnumEnrollmentStatus.Types.values());

        return Arrays.stream(IEnumEnrollmentStatus.Types.values())
                .filter(s -> {
                    if (current == IEnumEnrollmentStatus.Types.PROMISE) {
                        return s == IEnumEnrollmentStatus.Types.PRE_ENROLLED
                                || s == IEnumEnrollmentStatus.Types.CANCELLED;
                    } else if (current == IEnumEnrollmentStatus.Types.PRE_ENROLLED) {
                        return s == IEnumEnrollmentStatus.Types.CONFIRMED
                                || s == IEnumEnrollmentStatus.Types.CANCELLED;
                    } else if (current == IEnumEnrollmentStatus.Types.CONFIRMED) {
                        return s == IEnumEnrollmentStatus.Types.PARTIALLY_PAID
                                || s == IEnumEnrollmentStatus.Types.PAID
                                || s == IEnumEnrollmentStatus.Types.CANCELLED
                                || s == IEnumEnrollmentStatus.Types.WAITING_LIST;
                    } else if (current == IEnumEnrollmentStatus.Types.PARTIALLY_PAID) {
                        return s == IEnumEnrollmentStatus.Types.PAID
                                || s == IEnumEnrollmentStatus.Types.CANCELLED;
                    } else if (current == IEnumEnrollmentStatus.Types.PAID) {
                        return s == IEnumEnrollmentStatus.Types.WAITING_LIST;
                    } else if (current == IEnumEnrollmentStatus.Types.WAITING_LIST) {
                        return s == IEnumEnrollmentStatus.Types.CONFIRMED
                                || s == IEnumEnrollmentStatus.Types.REJECTED;
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    @Override
    protected boolean onOk() {
        if (statusCombo.getValue() == null) {
            append(I18n.t("enrollment.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            // Inline update — the DTO carries the status, so we just set it and update
            enrollment.setStatus(statusCombo.getValue());
            var response = enrollmentService.update(enrollment.getId(), enrollment);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("enrollment.dialog.change.status.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("enrollment.dialog.change.status.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("enrollment.dialog.change.status.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}