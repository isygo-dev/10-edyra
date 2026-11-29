package eu.isygoit.ui.edyra.studio.views.academic.schoolclass.dialog;

import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.schoolclass.SchoolClassView;

public class DeleteSchoolClassDialog extends DeleteActionDialog {

    public DeleteSchoolClassDialog(SchoolClassView parentView, SchoolClassServiceApi service, SchoolClassMinDto schoolClass, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("school.class.dialog.delete.title"),
                        I18n.t("school.class.dialog.delete.confirmation", schoolClass.getName()),
                        I18n.t("school.class.dialog.delete.button"),
                        I18n.t("school.class.dialog.delete.invalid.code"),
                        I18n.t("school.class.dialog.delete.success"),
                        detail -> I18n.t("school.class.dialog.delete.error", detail)),
                () -> service.delete(schoolClass.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
