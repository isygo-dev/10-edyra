package eu.isygoit.ui.edyra.pilot.views.communication.surveys.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.surveys.SurveyView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteSurveyDialog extends PilotPinActionDialog {

    private final SurveyView parentView;
    private final SurveyServiceApi service;
    private final SurveyMinDto survey;

    public DeleteSurveyDialog(SurveyView parentView, SurveyServiceApi service, SurveyMinDto survey, Runnable onSuccess) {
        super(I18n.t("survey.dialog.delete.title"),
                buildMessage(survey),
                onSuccess,
                true);
        this.parentView = parentView;
        this.service = service;
        this.survey = survey;
        setOkButtonText(I18n.t("survey.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    private static String buildMessage(SurveyMinDto dto) {
        return I18n.t("survey.dialog.delete.confirmation", dto.getTitle());
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("survey.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(survey.getId());
            append(I18n.t("survey.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting survey {}", survey.getId(), e);
            append(I18n.t("survey.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}