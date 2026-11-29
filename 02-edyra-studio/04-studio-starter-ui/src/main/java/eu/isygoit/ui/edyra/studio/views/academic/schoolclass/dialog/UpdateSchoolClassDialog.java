package eu.isygoit.ui.edyra.studio.views.academic.schoolclass.dialog;

import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.schoolclass.SchoolClassView;

/**
 * Update dialog for {@link SchoolClassDto}. The form itself lives in
 * {@link AbstractSchoolClassFormDialog}; this class only updates the class.
 */
public class UpdateSchoolClassDialog extends AbstractSchoolClassFormDialog {

    private final SchoolClassDto original;

    public UpdateSchoolClassDialog(SchoolClassView parentView,
                                   SchoolClassServiceApi service,
                                   SchoolLevelServiceApi levelService,
                                   SchoolYearServiceApi yearService,
                                   SchoolSectionServiceApi sectionService,
                                   SchoolClassDto original,
                                   Runnable onSuccess) {
        super(I18n.t("school.class.dialog.update.title", original.getName()), onSuccess,
                "school.class.dialog.update", parentView, service, levelService, yearService, sectionService);
        this.original = original;
        setOkButtonText(I18n.t("school.class.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    SchoolClassDto target() {
        return original;
    }

    @Override
    boolean persist(SchoolClassDto dto) {
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("school.class.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}