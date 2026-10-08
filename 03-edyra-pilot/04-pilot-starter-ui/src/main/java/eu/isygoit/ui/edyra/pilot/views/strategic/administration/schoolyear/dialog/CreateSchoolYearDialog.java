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

import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class CreateSchoolYearDialog extends PilotActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearFacadeServiceApi service;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Checkbox activeCheckbox;
    private AdditionalFilesManager<SchoolYearLinkedFileDto> filesManager;

    public CreateSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearFacadeServiceApi service,
                                  Runnable onSuccess) {
        super(I18n.t("school.year.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.year.dialog.create.button"));
        setWidth("600px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.year.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.year.field.name.placeholder"));

        codeField = new TextField(I18n.t("school.level.field.code"));
        codeField.setReadOnly(true);

        startDatePicker = new DatePicker(I18n.t("school.year.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("school.year.field.end"));
        endDatePicker.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("school.year.field.active"));
        activeCheckbox.setValue(false);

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
                .build();

        form.add(nameField, codeField, startDatePicker, endDatePicker, activeCheckbox, filesManager);
        add(form);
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
            SchoolYearDto newYear = SchoolYearDto.builder()
                    .name(nameField.getValue().trim())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .status(activeCheckbox.getValue()
                            ? IEnumEnabledBinaryStatus.Types.ENABLED
                            : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .build();

            ResponseEntity<SchoolYearDto> createResponse = service.create(newYear);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("school.year.dialog.create.error",
                        "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            Long createdId = createResponse.getBody().getId();

            if (!filesManager.hasPendingFiles()) {
                append(I18n.t("school.year.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<SchoolYearLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful()
                            && uploadResp.getBody() != null) {
                        uploaded += uploadResp.getBody().size();
                    } else {
                        failed++;
                        append(I18n.t("school.year.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed to upload file {}", pending.name, ex);
                    append(I18n.t("school.year.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failed == 0) {
                append(I18n.t("school.year.dialog.create.success.with.files", uploaded));
            } else {
                append(I18n.t("school.year.dialog.create.success.but.upload.failed", failed));
            }
            return true;

        } catch (Exception e) {
            log.error("Error creating school year", e);
            append(I18n.t("school.year.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}