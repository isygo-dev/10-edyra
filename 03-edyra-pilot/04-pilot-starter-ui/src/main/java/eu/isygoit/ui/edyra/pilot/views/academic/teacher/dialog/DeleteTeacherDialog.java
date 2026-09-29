package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteTeacherDialog extends PinBaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final TeacherMinDto teacher;

    public DeleteTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               TeacherMinDto teacher,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.delete.title"),
                buildMessage(teacher),
                onSuccess,
                true);
        this.parentView = parentView;
        this.service = service;
        this.teacher = teacher;

        setOkButtonText(I18n.t("teacher.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    private static String buildMessage(TeacherMinDto dto) {
        return I18n.t("teacher.dialog.delete.confirmation", dto.getFullName());
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("teacher.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(teacher.getId());                     // ✅ was service.deleteById(...)
            append(I18n.t("teacher.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'enseignant {}", teacher.getId(), e);
            append(I18n.t("teacher.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}