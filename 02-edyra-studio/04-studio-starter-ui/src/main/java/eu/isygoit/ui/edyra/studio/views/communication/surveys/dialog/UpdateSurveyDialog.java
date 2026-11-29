package eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog;

import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.communication.surveys.SurveyView;

/**
 * Update dialog for {@link SurveyDto}. The form itself lives in
 * {@link AbstractSurveyFormDialog}; this class only updates the survey.
 */
public class UpdateSurveyDialog extends AbstractSurveyFormDialog {

    private final SurveyDto original;

    public UpdateSurveyDialog(SurveyView parentView,
                              SurveyServiceApi service,
                              SurveyDto original,
                              Runnable onSuccess) {
        super(I18n.t("survey.dialog.update.title", original.getTitle()), onSuccess,
                "survey.dialog.update", parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("survey.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    SurveyDto target() {
        return original;
    }

    @Override
    boolean persist(SurveyDto dto) {
        // IMappedCrudApi.update(Long, SurveyDto) -> ResponseEntity<SurveyDto>
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("survey.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
