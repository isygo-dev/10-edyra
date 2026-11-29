package eu.isygoit.ui.edyra.studio.views.communication.surveys.dialog;

import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.communication.surveys.SurveyView;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Create dialog for {@link SurveyDto}. The form itself lives in
 * {@link AbstractSurveyFormDialog}; this class only creates the survey. The
 * DTO is built once so that questions added through the question manager are
 * kept until the survey is saved.
 */
public class CreateSurveyDialog extends AbstractSurveyFormDialog {

    private final SurveyDto surveyDto;

    public CreateSurveyDialog(SurveyView parentView, SurveyServiceApi service, Runnable onSuccess) {
        super(I18n.t("survey.dialog.create.title"), onSuccess, "survey.dialog.create", parentView, service);
        this.surveyDto = SurveyDto.builder()
                .title("")
                .description("")
                .targetProfiles(new ArrayList<>())
                .status(IEnumSurveyStatus.Types.DRAFT)
                .surveyQuestions(new ArrayList<>())
                .totalResponses(0)
                .build();
        setOkButtonText(I18n.t("survey.dialog.create.button"));

        buildForm();
        startDatePicker.setValue(LocalDateTime.now());
        endDatePicker.setValue(LocalDateTime.now().plusDays(14));
        statusCombo.setValue(IEnumSurveyStatus.Types.DRAFT);
    }

    @Override
    SurveyDto target() {
        return surveyDto;
    }

    @Override
    boolean persist(SurveyDto dto) {
        // IMappedCrudApi.create(SurveyDto) -> ResponseEntity<SurveyDto>
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("survey.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
