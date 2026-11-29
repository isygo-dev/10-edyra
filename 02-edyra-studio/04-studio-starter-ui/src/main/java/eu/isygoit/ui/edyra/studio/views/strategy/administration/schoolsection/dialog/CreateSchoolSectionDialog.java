package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog;

import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolSectionsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for {@link SchoolSectionDto}. The form itself lives in
 * {@link AbstractSchoolSectionFormDialog}; this class only creates the section.
 */
public class CreateSchoolSectionDialog extends AbstractSchoolSectionFormDialog {

    public CreateSchoolSectionDialog(SchoolSectionsPanel parentView,
                                     SchoolSectionServiceApi service,
                                     Runnable onSuccess) {
        super(I18n.t("school.section.dialog.create.title"), onSuccess,
                "school.section.dialog.create", true, parentView, service);
        setOkButtonText(I18n.t("school.section.dialog.create.button"));

        buildForm();
        activeCheckbox.setValue(true);
    }

    @Override
    SchoolSectionDto target() {
        return new SchoolSectionDto();
    }

    @Override
    Long persist(SchoolSectionDto dto) {
        ResponseEntity<SchoolSectionDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("school.section.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}