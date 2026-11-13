package eu.isygoit.ui.edyra.pilot.views.strategy.administration.academicperiod.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.AcademicPeriodsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the academic period create/update dialogs: every editable
 * {@link AcademicPeriodDto} field is declared here once. {@code id} is never
 * shown and {@code code} is always read-only (assigned by the server).
 * Attachments use {@link AdditionalFilesManager} in <b>staging mode</b>: new
 * files are queued locally and flushed once the period is saved.
 * Subclasses only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractAcademicPeriodFormDialog extends AbstractEditionDialog {

    final AcademicPeriodsPanel parentView;
    final AcademicPeriodFacadeServiceApi service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final String messagePrefix;
    private final boolean creating;

    TextField nameField;
    TextField codeField;
    ComboBox<IEnumAcademicPeriodType.Types> typeCombo;
    ComboBox<IEnumAcademicPeriodStatus.Types> statusCombo;
    ComboBox<SchoolYearMinDto> schoolYearCombo;
    DatePicker startDatePicker;
    DatePicker endDatePicker;
    AdditionalFilesManager<AcademicPeriodLinkedFileDto> filesManager;

    AbstractAcademicPeriodFormDialog(String title,
                                     Runnable onSuccess,
                                     String messagePrefix,
                                     boolean creating,
                                     AcademicPeriodsPanel parentView,
                                     AcademicPeriodFacadeServiceApi service,
                                     SchoolYearFacadeServiceApi schoolYearService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /**
     * The DTO that receives the form values on save.
     */
    abstract AcademicPeriodDto target();

    /**
     * Persists the DTO; returns the stored period id, or null after appending an error.
     */
    abstract Long persist(AcademicPeriodDto dto);

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<AcademicPeriodLinkedFileDto> customizeFiles(
            AdditionalFilesManager<AcademicPeriodLinkedFileDto> manager) {
        return manager;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildIdentificationSection(), buildScheduleSection(), buildFilesSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("period.dialog.details.section.identification"), VaadinIcon.TAG);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("period.field.name"));
        nameField.setRequired(true);
        nameField.setMaxLength(50);
        nameField.setClearButtonVisible(true);

        codeField = new TextField(I18n.t("period.field.code"));
        codeField.setReadOnly(true);
        codeField.setMaxLength(20);

        typeCombo = new ComboBox<>(I18n.t("period.field.type"));
        typeCombo.setItems(IEnumAcademicPeriodType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("academic.period.type." + type.name()));
        typeCombo.setRequired(true);
        typeCombo.setClearButtonVisible(true);

        schoolYearCombo = new ComboBox<>(I18n.t("period.field.schoolYear"));
        schoolYearCombo.setItems(loadSchoolYears());
        schoolYearCombo.setItemLabelGenerator(SchoolYearMinDto::getName);
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setClearButtonVisible(true);

        statusCombo = new ComboBox<>(I18n.t("period.field.status"));
        statusCombo.setItems(IEnumAcademicPeriodStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("academic.period.status." + status.name()));
        statusCombo.setRequired(true);

        form.add(nameField, codeField, typeCombo, schoolYearCombo, statusCombo);
        section.add(form);
        return section;
    }

    private VerticalLayout buildScheduleSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("period.dialog.details.section.schedule"), VaadinIcon.CALENDAR_CLOCK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        startDatePicker = new DatePicker(I18n.t("period.field.start"));
        startDatePicker.setRequired(true);
        MaskedDatePicker.applyMask(startDatePicker);

        endDatePicker = new DatePicker(I18n.t("period.field.end"));
        endDatePicker.setRequired(true);
        MaskedDatePicker.applyMask(endDatePicker);

        DatePeriodBinder.bind(startDatePicker, endDatePicker);

        form.add(startDatePicker, endDatePicker);
        section.add(form);
        return section;
    }

    private VerticalLayout buildFilesSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("period.field.additional.files"), VaadinIcon.FILE);

        filesManager = customizeFiles(AdditionalFilesManager.<AcademicPeriodLinkedFileDto>empty()
                .dropLabel(I18n.t("period.upload.drop.label"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES))
                .build();

        section.add(filesManager);
        return section;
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

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills the form from an existing period (update flow).
     */
    final void fillFrom(AcademicPeriodDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        typeCombo.setValue(dto.getType());
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        statusCombo.setValue(dto.getStatus());

        String code = dto.getSchoolYear();
        if (code != null && !code.isBlank()) {
            schoolYearCombo.getListDataView().getItems()
                    .filter(year -> code.equals(year.getCode()))
                    .findFirst()
                    .ifPresent(schoolYearCombo::setValue);
        }
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(AcademicPeriodDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setType(typeCombo.getValue());
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setSchoolYear(schoolYearCombo.getValue().getCode());
        dto.setStatus(statusCombo.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue().isBlank() || typeCombo.getValue() == null
                || startDatePicker.getValue() == null
                || endDatePicker.getValue() == null
                || schoolYearCombo.getValue() == null
                || statusCombo.getValue() == null) {
            append(I18n.t("period.error.fields.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("period.error.end.before.start"));
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            AcademicPeriodDto dto = target();
            applyTo(dto);

            Long periodId = persist(dto);
            if (periodId == null) {
                return false;
            }

            uploadPendingFiles(periodId);
            return true;
        } catch (Exception e) {
            log.error("Error saving academic period", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    /**
     * Flushes the queued attachments and appends the matching success message.
     */
    private void uploadPendingFiles(Long periodId) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : filesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<AcademicPeriodLinkedFileDto>> response =
                        service.uploadAdditionalFile(periodId, pending.toMultipartFile());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    for (AcademicPeriodLinkedFileDto file : response.getBody()) {
                        filesManager.addFile(file);
                    }
                    uploaded += response.getBody().size();
                } else {
                    failed++;
                    append(I18n.t("period.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failed++;
                log.error("Failed to upload file {}", pending.name, ex);
                append(I18n.t("period.upload.error", ex.getMessage()));
            }
        }
        filesManager.clearPendingFiles();

        if (creating && failed > 0) {
            append(I18n.t(messagePrefix + ".success.but.upload.failed", failed));
        } else if (uploaded > 0) {
            append(I18n.t(messagePrefix + ".success.with.files", uploaded));
        } else {
            append(I18n.t(messagePrefix + ".success"));
        }
    }
}
