package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolYearsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateSchoolYearDialog extends PilotActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearFacadeServiceApi service;
    private final SchoolYearDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Checkbox activeCheckbox;
    private AdditionalFilesManager<SchoolYearLinkedFileDto> filesManager;

    public UpdateSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearFacadeServiceApi service,
                                  SchoolYearDto original,
                                  Runnable onSuccess) {
        super(I18n.t("school.year.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.year.dialog.update.button"));
        setWidth("700px");
        buildForm();
        prefill();
        loadExistingFiles();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.year.field.name"));
        nameField.setRequired(true);

        codeField = new TextField(I18n.t("school.level.field.code"));
        codeField.setReadOnly(true);

        startDatePicker = new DatePicker(I18n.t("school.year.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("school.year.field.end"));
        endDatePicker.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("school.year.field.active"));

        filesManager = AdditionalFilesManager.<SchoolYearLinkedFileDto>empty()
                .title(I18n.t("school.year.field.additional.files"))
                .dropLabel(I18n.t("school.year.upload.drop.label"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) ->
                        service.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            service.deleteAdditionalFile(original.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles)
                .build();

        form.add(nameField, codeField, startDatePicker, endDatePicker, activeCheckbox, filesManager);
        add(form);
    }

    private void loadExistingFiles() {
        filesManager.setFiles(original.getAdditionalFiles() != null
                ? new ArrayList<>(original.getAdditionalFiles())
                : new ArrayList<>());
    }

    private void prefill() {
        nameField.setValue(original.getName());
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        activeCheckbox.setValue(original.getStatus() != null && IEnumEnabledBinaryStatus.Types.ENABLED.equals(original.getStatus()));
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.year.error.name.required"));
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            append(I18n.t("school.year.error.dates.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("school.year.error.end.before.start"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setStatus(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED);

            if (original.getAdditionalFiles() == null) {
                original.setAdditionalFiles(new ArrayList<>(filesManager.getFiles()));
            }

            ResponseEntity<SchoolYearDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.year.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploadedCount = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<SchoolYearLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful()
                            && uploadResp.getBody() != null) {
                        for (SchoolYearLinkedFileDto f : uploadResp.getBody()) {
                            filesManager.addFile(f);
                        }
                        uploadedCount += uploadResp.getBody().size();
                    } else {
                        append(I18n.t("school.year.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    log.error("Failed to upload pending file {}", pending.name, ex);
                    append(I18n.t("school.year.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (uploadedCount > 0) {
                append(I18n.t("school.year.dialog.update.success.with.files", uploadedCount));
            } else {
                append(I18n.t("school.year.dialog.update.success"));
            }
            return true;

        } catch (Exception e) {
            log.error("Error updating school year", e);
            append(I18n.t("school.year.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}