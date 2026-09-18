package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.edyra.mock.mock.SubjectMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteSubjectDialog extends PinBaseActionDialog {

    private final SubjectView parentView;
    private final SubjectMockService service;
    private final SubjectDto subject;

    public DeleteSubjectDialog(SubjectView parentView, SubjectMockService service, SubjectDto subject, Runnable onSuccess) {
        super(
                I18n.t("subject.dialog.delete.title"),
                buildMessage(subject),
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

    private static String buildMessage(SubjectDto dto) {
        return I18n.t("subject.dialog.delete.confirmation", dto.getName());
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
            service.deleteById(subject.getId());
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