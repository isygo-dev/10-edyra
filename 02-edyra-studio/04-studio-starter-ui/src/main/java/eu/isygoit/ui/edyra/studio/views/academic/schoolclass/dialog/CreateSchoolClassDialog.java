package eu.isygoit.ui.edyra.studio.views.academic.schoolclass.dialog;

import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.schoolclass.SchoolClassView;

/**
 * Create dialog for {@link SchoolClassDto}. The form itself lives in
 * {@link AbstractSchoolClassFormDialog}; this class only creates the class.
 */
public class CreateSchoolClassDialog extends AbstractSchoolClassFormDialog {

    public CreateSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassServiceApi service,
                                   SchoolLevelServiceApi levelService,
                                   SchoolYearServiceApi yearService,
                                   SchoolSectionServiceApi sectionService,
                                   Runnable onSuccess) {
        super(I18n.t("school.class.dialog.create.title"), onSuccess, "school.class.dialog.create",
                parentView, service, levelService, yearService, sectionService);
        setOkButtonText(I18n.t("school.class.dialog.create.button"));

        buildForm();
        maxStudentsField.setValue(30);
        statusCombo.setValue(IEnumClassStatus.Types.ACTIVE);
        years.stream()
                .filter(y -> y.getStatus() == IEnumSchoolYearStatus.Type.OPEN)
                .findFirst()
                .ifPresent(schoolYearCombo::setValue);
    }

    @Override
    SchoolClassDto target() {
        SchoolClassDto dto = new SchoolClassDto();
        dto.setStudentCount(0);
        return dto;
    }

    @Override
    boolean persist(SchoolClassDto dto) {
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("school.class.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}