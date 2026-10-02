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

import java.util.List;
import java.util.Locale;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Create dialog for {@link AcademicPeriodDto}.
 *
 * <p>Uses {@link AdditionalFilesManager} in <b>staging mode</b>: the entity
 * does not exist yet, so uploaded files are queued locally and flushed by
 * {@link #onOk()} after {@code service.create(...)} has returned an id.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class CreateAcademicPeriodDialog extends BaseActionDialog {

    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodFacadeServiceApi service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private ComboBox<IEnumAcademicPeriodType.Types> typeCombo;
    private Checkbox activeCheckbox;
    private ComboBox<SchoolYearMinDto> schoolYearCombo;
    private AdditionalFilesManager<AcademicPeriodLinkedFileDto> filesManager;

    public CreateAcademicPeriodDialog(AcademicPeriodsPanel parentView,
                                      AcademicPeriodFacadeServiceApi service,
                                      SchoolYearFacadeServiceApi schoolYearService,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("period.dialog.create.button"));
        setWidth("700px");
        buildForm();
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
        activeCheckbox.setValue(true);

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
            AcademicPeriodDto newPeriod = AcademicPeriodDto.builder()
                    .name(nameField.getValue().trim())
                    .code(codeField.getValue().trim().toUpperCase(Locale.ROOT))
                    .type(typeCombo.getValue())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .schoolYear(schoolYearCombo.getValue().getCode())
                    .status(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .build();

            ResponseEntity<AcademicPeriodDto> createResponse = service.create(newPeriod);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("period.dialog.create.error",
                        "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            Long createdId = createResponse.getBody().getId();

            if (!filesManager.hasPendingFiles()) {
                append(I18n.t("period.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful()
                            && uploadResp.getBody() != null) {
                        uploaded += uploadResp.getBody().size();
                    } else {
                        failed++;
                        append(I18n.t("period.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed to upload file {}", pending.name, ex);
                    append(I18n.t("period.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failed == 0) {
                append(I18n.t("period.dialog.create.success.with.files", uploaded));
            } else {
                append(I18n.t("period.dialog.create.success.but.upload.failed", failed));
            }
            return true;

        } catch (Exception e) {
            log.error("Error creating academic period", e);
            append(I18n.t("period.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}