package eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog;

import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.HealthView;

public final class DeleteStudentHealthEventDialog extends DeleteActionDialog {

    public DeleteStudentHealthEventDialog(HealthView parent,
                                          StudentHealthEventServiceApi service,
                                          StudentHealthEventMinDto dto,
                                          Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("health.delete.title"),
                        I18n.t("health.delete.confirmation", dto.getStudentCode(), dto.getEventAt()),
                        I18n.t("health.delete.confirm"),
                        I18n.t("health.delete.invalid.code"),
                        I18n.t("health.delete.success"),
                        detail -> I18n.t("health.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                parent::showLoading,
                null);
    }
}
