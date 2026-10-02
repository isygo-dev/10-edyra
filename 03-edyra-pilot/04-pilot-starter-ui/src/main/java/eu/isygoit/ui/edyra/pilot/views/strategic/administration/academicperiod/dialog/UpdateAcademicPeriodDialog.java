package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.AcademicPeriodsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link AcademicPeriodDto}.
 *
 * <p>Uses {@link AdditionalFilesManager} in <b>staging mode</b>:
 * <ul>
 *   <li>Existing files — download via {@code service.download}, delete via
 *       {@code service.deleteAdditionalFile}.</li>
 *   <li>New files — queued locally and flushed by {@link #onOk()} after
 *       {@code service.update(...)} succeeds.</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateAcademicPeriodDialog extends BaseActionDialog {

    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodFacadeServiceApi service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final AcademicPeriodDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private ComboBox<IEnumAcademicPeriodType.Types> typeCombo;
    private Checkbox activeCheckbox;
    private ComboBox<SchoolYearMinDto> schoolYearCombo;
    private AdditionalFilesManager<AcademicPeriodLinkedFileDto> filesManager;

    public UpdateAcademicPeriodDialog(AcademicPeriodsPanel parentView,
                                      AcademicPeriodFacadeServiceApi service,
                                      SchoolYearFacadeServiceApi schoolYearService,
                                      AcademicPeriodDto original,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("period.dialog.update.button"));
        setWidth("700px");
        buildForm();
        prefill();
        loadExistingFiles();
    }

    /* ─── Form construction ──────────────────────────────────────── */

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("period.field.name"));
        nameField.setRequired(true);
        nameField.setMaxLength(50);
        nameField.setClearButtonVisible(true);

        codeField = new TextField(I18n.t("period.field.code"));
        codeField.setRequired(true);
        codeField.setMaxLength(20);
        codeField.setHelperText(I18n.t("period.field.code.help"));
        codeField.setAllowedCharPattern("[A-Za-z0-9_-]");
        codeField.setClearButtonVisible(true);

        typeCombo = new ComboBox<>(I18n.t("period.field.type"));
        typeCombo.setItems(IEnumAcademicPeriodType.Types.values());
        typeCombo.setItemLabelGenerator(this::translateType);
        typeCombo.setRequired(true);
        typeCombo.setClearButtonVisible(true);

        startDatePicker = new DatePicker(I18n.t("period.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("period.field.end"));
        endDatePicker.setRequired(true);

        schoolYearCombo = new ComboBox<>(I18n.t("period.field.schoolYear"));
        schoolYearCombo.setItems(loadSchoolYears());
        schoolYearCombo.setItemLabelGenerator(SchoolYearMinDto::getName);
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setClearButtonVisible(true);

        activeCheckbox = new Checkbox(I18n.t("period.field.active"));

        filesManager = AdditionalFilesManager.<AcademicPeriodLinkedFileDto>empty()
                .title(I18n.t("period.field.additional.files"))
                .dropLabel(I18n.t("period.upload.drop.label"))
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

        form.add(nameField, codeField, typeCombo, startDatePicker, endDatePicker,
                schoolYearCombo, activeCheckbox, filesManager);
        add(form);
    }

    private List<SchoolYearMinDto> loadSchoolYears() {
        if (schoolYearService == null) return List.of();
        try {
            ResponseEntity<List<SchoolYearMinDto>> response = schoolYearService.findAllList();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Failed to load school years", e);
        }
        return List.of();
    }

    private String translateType(IEnumAcademicPeriodType.Types type) {
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }

    /**
     * The list endpoint returns min DTOs without {@code additionalFiles}.
     * If the DTO passed to this dialog has no files, re-fetch the full DTO
     * by id so the file list can be rendered.
     */
    private void loadExistingFiles() {
        AcademicPeriodDto source = original;

        boolean needsReload = original != null
                && original.getId() != null
                && (original.getAdditionalFiles() == null
                || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full academic period {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }

    /* ─── Prefill ────────────────────────────────────────────────── */

    private void prefill() {
        nameField.setValue(original.getName() != null ? original.getName() : "");
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        typeCombo.setValue(original.getType());
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        activeCheckbox.setValue(original.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);

        String code = original.getSchoolYear();
        if (code != null && !code.isBlank()) {
            schoolYearCombo.getListDataView().getItems()
                    .filter(y -> code.equals(y.getCode()))
                    .findFirst()
                    .ifPresent(schoolYearCombo::setValue);
        }
    }

    /* ─── Save ───────────────────────────────────────────────────── */

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank() || codeField.getValue().isBlank()
                || typeCombo.getValue() == null
                || startDatePicker.getValue() == null
                || endDatePicker.getValue() == null
                || schoolYearCombo.getValue() == null) {
            append(I18n.t("period.error.fields.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("period.error.end.before.start"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setCode(codeField.getValue().trim().toUpperCase(Locale.ROOT));
            original.setType(typeCombo.getValue());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setSchoolYear(schoolYearCombo.getValue().getCode());
            original.setStatus(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED);

            // Ensure the DTO reflects the current committed list even if
            // onFilesChanged hasn't fired (e.g. no changes).
            if (original.getAdditionalFiles() == null) {
                original.setAdditionalFiles(new ArrayList<>(filesManager.getFiles()));
            }

            ResponseEntity<AcademicPeriodDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("period.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploadedCount = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful()
                            && uploadResp.getBody() != null) {
                        for (AcademicPeriodLinkedFileDto f : uploadResp.getBody()) {
                            filesManager.addFile(f);
                        }
                        uploadedCount += uploadResp.getBody().size();
                    } else {
                        append(I18n.t("period.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    log.error("Failed to upload pending file {}", pending.name, ex);
                    append(I18n.t("period.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (uploadedCount > 0) {
                append(I18n.t("period.dialog.update.success.with.files", uploadedCount));
            } else {
                append(I18n.t("period.dialog.update.success"));
            }
            return true;

        } catch (Exception e) {
            log.error("Error updating academic period", e);
            append(I18n.t("period.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}