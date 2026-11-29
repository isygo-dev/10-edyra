package eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog;

import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.communication.surveys.SurveyView;

public class DeleteSurveyDialog extends DeleteActionDialog {

    public DeleteSurveyDialog(SurveyView parentView, SurveyServiceApi service, SurveyMinDto survey, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("survey.dialog.delete.title"),
                        I18n.t("survey.dialog.delete.confirmation", survey.getTitle()),
                        I18n.t("survey.dialog.delete.button"),
                        I18n.t("survey.dialog.delete.invalid.code"),
                        I18n.t("survey.dialog.delete.success"),
                        detail -> I18n.t("survey.dialog.delete.error", detail)),
                () -> service.delete(survey.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
