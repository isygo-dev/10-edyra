package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteSubjectDialog extends PilotPinActionDialog {

    private final SubjectView parentView;
    private final SubjectServiceApi service;
    private final SubjectMinDto subject;

    public DeleteSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               SubjectMinDto subject,
                               Runnable onSuccess) {
        super(
                I18n.t("subject.dialog.delete.title"),
                I18n.t("subject.dialog.delete.confirmation", subject.getName()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.subject = subject;

        setOkButtonText(I18n.t("subject.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("subject.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            // IMappedCrudApi.delete(Long) → ResponseEntity<?>
            var response = service.delete(subject.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("subject.dialog.delete.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("subject.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de la matière {}", subject.getName(), e);
            append(I18n.t("subject.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}