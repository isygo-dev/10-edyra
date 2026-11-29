package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolsection.dialog;

import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolSectionsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Update dialog for {@link SchoolSectionDto}. The form itself lives in
 * {@link AbstractSchoolSectionFormDialog}; this class updates the section.
 */
public class UpdateSchoolSectionDialog extends AbstractSchoolSectionFormDialog {

    private final SchoolSectionDto original;

    public UpdateSchoolSectionDialog(SchoolSectionsPanel parentView,
                                     SchoolSectionServiceApi service,
                                     SchoolSectionDto original,
                                     Runnable onSuccess) {
        super(I18n.t("school.section.dialog.update.title", original.getName()), onSuccess,
                "school.section.dialog.update", false, parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("school.section.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    SchoolSectionDto target() {
        return original;
    }

    @Override
    Long persist(SchoolSectionDto dto) {
        ResponseEntity<SchoolSectionDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("school.section.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}