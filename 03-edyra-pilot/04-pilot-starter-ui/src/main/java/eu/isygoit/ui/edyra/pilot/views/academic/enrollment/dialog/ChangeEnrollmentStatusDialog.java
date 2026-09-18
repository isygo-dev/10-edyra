package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.edyra.mock.mock.EnrollmentMockService;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ChangeEnrollmentStatusDialog extends BaseActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentMockService enrollmentService;
    private final EnrollmentDto enrollment;

    private ComboBox<String> statusCombo;

    public ChangeEnrollmentStatusDialog(EnrollmentView parentView,
                                        EnrollmentMockService enrollmentService,
                                        EnrollmentDto enrollment,
                                        Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.change.status.title", enrollment.getStudentName()), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.change.status.button"));
        setWidth("450px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        // Récupérer les statuts possibles en fonction du statut actuel
        List<String> possibleStatuses = getPossibleStatuses(enrollment.getStatus());
        statusCombo = new ComboBox<>(I18n.t("enrollment.field.status"));
        statusCombo.setItems(possibleStatuses);
        statusCombo.setRequired(true);

        form.add(statusCombo);
        add(form);
    }

    private List<String> getPossibleStatuses(IEnumEnrollmentStatus.Types current) {
        // Retourner les statuts autorisés (simplifié)
        return Arrays.stream(IEnumEnrollmentStatus.Types.values())
                .filter(s -> {
                    // On exclut les statuts non transitionnables (règles métier)
                    if (current == IEnumEnrollmentStatus.Types.PROMISE) {
                        return s == IEnumEnrollmentStatus.Types.PRE_ENROLLED || s == IEnumEnrollmentStatus.Types.CANCELLED;
                    } else if (current == IEnumEnrollmentStatus.Types.PRE_ENROLLED) {
                        return s == IEnumEnrollmentStatus.Types.CONFIRMED || s == IEnumEnrollmentStatus.Types.CANCELLED;
                    } else if (current == IEnumEnrollmentStatus.Types.CONFIRMED) {
                        return s == IEnumEnrollmentStatus.Types.PARTIALLY_PAID || s == IEnumEnrollmentStatus.Types.PAID
                                || s == IEnumEnrollmentStatus.Types.CANCELLED || s == IEnumEnrollmentStatus.Types.WAITING_LIST;
                    } else if (current == IEnumEnrollmentStatus.Types.PARTIALLY_PAID) {
                        return s == IEnumEnrollmentStatus.Types.PAID || s == IEnumEnrollmentStatus.Types.CANCELLED;
                    } else if (current == IEnumEnrollmentStatus.Types.PAID) {
                        return s == IEnumEnrollmentStatus.Types.WAITING_LIST;
                    } else if (current == IEnumEnrollmentStatus.Types.WAITING_LIST) {
                        return s == IEnumEnrollmentStatus.Types.CONFIRMED || s == IEnumEnrollmentStatus.Types.REJECTED;
                    } else {
                        return false;
                    }
                })
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    private void prefillData() {
        // Aucune valeur par défaut, l'utilisateur doit choisir
    }

    @Override
    protected boolean onOk() {
        if (statusCombo.getValue() == null) {
            append(I18n.t("enrollment.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            IEnumEnrollmentStatus.Types newStatus = IEnumEnrollmentStatus.Types.valueOf(statusCombo.getValue());
            enrollmentService.updateStatus(enrollment.getId(), newStatus);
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