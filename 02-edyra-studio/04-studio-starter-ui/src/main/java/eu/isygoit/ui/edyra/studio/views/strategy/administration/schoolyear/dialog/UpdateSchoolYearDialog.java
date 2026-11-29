package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolyear.dialog;

import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolYearsPanel;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link SchoolYearDto}. The form itself lives in
 * {@link AbstractSchoolYearFormDialog}; this class loads the existing files and
 * updates the school year.
 */
public class UpdateSchoolYearDialog extends AbstractSchoolYearFormDialog {

    private final SchoolYearDto original;

    public UpdateSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearFacadeServiceApi service,
                                  TimeTableConfigurationServiceApi configurationService,
                                  InstitutionProfileServiceApi institutionProfileService,
                                  SchoolYearDto original,
                                  Runnable onSuccess) {
        super(I18n.t("school.year.dialog.update.title", original.getName()), onSuccess,
                "school.year.dialog.update", false, parentView, service,
                configurationService, institutionProfileService, original);
        this.original = original;
        setOkButtonText(I18n.t("school.year.dialog.update.button"));

        buildForm();
        fillFrom(original);
        additionalFilesManager.setFiles(original.getAdditionalFiles() != null
                ? new ArrayList<>(original.getAdditionalFiles())
                : new ArrayList<>());
    }

    @Override
    AdditionalFilesManager<SchoolYearLinkedFileDto> customizeFiles(
            AdditionalFilesManager<SchoolYearLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response =
                            service.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    SchoolYearDto target() {
        return original;
    }

    @Override
    Long persist(SchoolYearDto dto) {
        // Keep the DTO in sync with the committed list even if onFilesChanged did not fire.
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }

        ResponseEntity<SchoolYearDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("school.year.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}
