package eu.isygoit.ui.edyra.studio.views.calendar.dialog;

import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventLinkedFileDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

public class UpdateEventDialog extends AbstractEventFormDialog {

    private final CalendarEventDto original;

    public UpdateEventDialog(CalendarEventFacadeServiceApi service,
                             CalendarEventDto original,
                             Runnable onSuccess,
                             StaffServiceApi staffService,
                             ParentServiceApi parentService) {
        this(service, original, onSuccess, staffService, parentService, null);
    }

    public UpdateEventDialog(CalendarEventFacadeServiceApi service,
                             CalendarEventDto original,
                             Runnable onSuccess,
                             StaffServiceApi staffService,
                             ParentServiceApi parentService,
                             IEnumEventCategory.Types fixedCategory) {
        super(I18n.t("calendar.dialog.update.title", original.getTitle()), onSuccess,
                "calendar.dialog.update", service, staffService, parentService, fixedCategory);
        this.original = original;
        setOkButtonText(I18n.t("calendar.dialog.update.button"));

        buildForm();
        fillFrom(original);
        if (fixedCategory != null) {
            categoryCombo.setValue(fixedCategory);
            categoryCombo.setReadOnly(true);
        }

        if (additionalFilesManager != null) {
            additionalFilesManager.setFiles(original.getAdditionalFiles() != null
                    ? new ArrayList<>(original.getAdditionalFiles())
                    : new ArrayList<>());
        }
    }

    @Override
    CalendarEventDto target() {
        return original;
    }

    @Override
    boolean persist(CalendarEventDto dto) {
        var response = service.update(dto.getId(), dto);
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("calendar.dialog.update.error",
                    response == null ? "no response" : "HTTP " + response.getStatusCode()));
            return false;
        }
        return true;
    }

    @Override
    AdditionalFilesManager<CalendarEventLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<CalendarEventLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> fileService.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = fileService.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response =
                            fileService.deleteAdditionalFile(original.getId(), fileId);
                    return response != null
                            && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }
}