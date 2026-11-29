package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolyear.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.academic.timetable.SchoolYearTimetableConfigurationEditor;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolYearsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the school year create/update dialogs: every editable
 * {@link SchoolYearDto} field is declared here once. {@code id} is never shown
 * and {@code code} is always read-only (assigned by the server).
 * Attachments use {@link AdditionalFilesManager} in <b>staging mode</b>: new
 * files are queued locally and flushed once the school year is saved.
 * Subclasses only decide how the DTO is persisted.
 *
 * <p>Attachment categories are backed by the annex table
 * {@value #SCHOOL_YEAR_FILE_CATEGORY_TABLE} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractSchoolYearFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the school year attachment categories.
     */
    private static final String SCHOOL_YEAR_FILE_CATEGORY_TABLE = "SYRFILECAT";

    final SchoolYearsPanel parentView;
    final SchoolYearFacadeServiceApi service;
    private final TimeTableConfigurationServiceApi configurationService;
    private final InstitutionProfileServiceApi institutionProfileService;
    private final SchoolYearDto initialSchoolYear;
    private final String messagePrefix;
    private final boolean creating;

    TextField nameField;
    DatePicker startDatePicker;
    DatePicker endDatePicker;
    ComboBox<IEnumSchoolYearStatus.Type> statusCombo;
    AdditionalFilesManager<SchoolYearLinkedFileDto> additionalFilesManager;
    SchoolYearTimetableConfigurationEditor timetableConfigurationEditor;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractSchoolYearFormDialog(String title,
                                 Runnable onSuccess,
                                 String messagePrefix,
                                 boolean creating,
                                 SchoolYearsPanel parentView,
                                 SchoolYearFacadeServiceApi service,
                                 TimeTableConfigurationServiceApi configurationService,
                                 InstitutionProfileServiceApi institutionProfileService,
                                 SchoolYearDto initialSchoolYear) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
        this.configurationService = configurationService;
        this.institutionProfileService = institutionProfileService;
        this.initialSchoolYear = initialSchoolYear;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /**
     * The DTO that receives the form values on save.
     */
    abstract SchoolYearDto target();

    /**
     * Persists the DTO; returns the stored school year id, or null after appending an error.
     */
    abstract Long persist(SchoolYearDto dto);

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<SchoolYearLinkedFileDto> customizeFiles(
            AdditionalFilesManager<SchoolYearLinkedFileDto> manager) {
        return manager;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        VerticalLayout root = StudioDialogLayout.stack();
        VerticalLayout timetableSection = StudioDialogLayout.section(
                I18n.t("timetable.configuration.title"), VaadinIcon.CALENDAR_CLOCK);
        timetableConfigurationEditor = new SchoolYearTimetableConfigurationEditor(
                configurationService,
                institutionProfileService,
                initialSchoolYear == null ? null : initialSchoolYear.getCode(),
                initialSchoolYear == null ? null : initialSchoolYear.getName(),
                initialSchoolYear == null ? null : initialSchoolYear.getStartDate(),
                initialSchoolYear == null ? null : initialSchoolYear.getEndDate(),
                false);
        timetableSection.add(timetableConfigurationEditor);
        root.add(buildIdentificationSection(), timetableSection, buildFilesSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.year.dialog.details.section.identification"), VaadinIcon.CALENDAR);
        FormLayout form = StudioDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("school.year.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.year.field.name.placeholder"));


        startDatePicker = new DatePicker(I18n.t("school.year.field.start"));
        startDatePicker.setRequired(true);
        MaskedDatePicker.applyMask(startDatePicker);

        endDatePicker = new DatePicker(I18n.t("school.year.field.end"));
        endDatePicker.setRequired(true);
        MaskedDatePicker.applyMask(endDatePicker);

        DatePeriodBinder.bind(startDatePicker, endDatePicker);

        statusCombo = new ComboBox<>(I18n.t("school.year.field.status"));
        statusCombo.setItems(IEnumSchoolYearStatus.Type.values());
        statusCombo.setItemLabelGenerator(status -> StudioEnumTag.label(status, "school.year.status"));
        statusCombo.setRequired(true);

        form.add(nameField, startDatePicker, endDatePicker, statusCombo);
        section.add(form);
        return section;
    }

    private VerticalLayout buildFilesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.year.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeFiles(AdditionalFilesManager.<SchoolYearLinkedFileDto>empty()
                .dropLabel(I18n.t("school.year.upload.drop.label"))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(additionalFilesManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * File category editor (annex-backed)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Resolves {@link AnnexServiceApi} on first use; a failure here degrades
     * the file-category cells to plain text fields rather than breaking the
     * whole dialog.
     */
    private AnnexServiceApi annexService() {
        if (annexServiceApi == null) {
            try {
                annexServiceApi = SpringContextUtil.getBean(AnnexServiceApi.class);
            } catch (Exception e) {
                log.warn("AnnexServiceApi unavailable; school year file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #SCHOOL_YEAR_FILE_CATEGORY_TABLE}.
     * Free text is allowed: a value not already in the annex is inserted with
     * the current UI language (see {@link AnnexPickers}).
     *
     * <p>Returns {@code null} when the annex service cannot be resolved, so
     * callers keep the default text-field behaviour.
     */
    private BiFunction<String, Consumer<String>, Component> fileCategoryEditor() {
        AnnexServiceApi svc = annexService();
        if (svc == null) {
            return null;
        }
        return (currentValue, onChange) -> {
            ComboBox<String> picker = AnnexPickers.pickerWithoutLabel(
                    "files.category.placeholder",
                    SCHOOL_YEAR_FILE_CATEGORY_TABLE,
                    svc,
                    AnnexPickers.currentLanguage());
            picker.addThemeVariants(ComboBoxVariant.LUMO_SMALL);
            picker.setAriaLabel(I18n.t("files.category.placeholder"));
            picker.setWidthFull();
            // Seed the value before the listener so the initial set does not fire
            // onChange (which, for a committed file, would hit the backend).
            AnnexPickers.select(picker, currentValue);
            picker.addValueChangeListener(e -> onChange.accept(e.getValue()));
            return picker;
        };
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills the form from an existing school year (update flow).
     */
    final void fillFrom(SchoolYearDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        startDatePicker.setValue(dto.getStartDate());
        endDatePicker.setValue(dto.getEndDate());
        statusCombo.setValue(dto.getStatus() != null
                ? dto.getStatus()
                : IEnumSchoolYearStatus.Type.PLANNED);
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(SchoolYearDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setStartDate(startDatePicker.getValue());
        dto.setEndDate(endDatePicker.getValue());
        dto.setStatus(statusCombo.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.year.error.name.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("school.year.error.status.required"));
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
        timetableConfigurationEditor.setSchoolYearDates(
                startDatePicker.getValue(), endDatePicker.getValue());
        String configurationError = timetableConfigurationEditor.validationError(
                startDatePicker.getValue(), endDatePicker.getValue());
        if (configurationError != null) {
            append(configurationError);
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolYearDto dto = target();
            applyTo(dto);

            Long yearId = persist(dto);
            if (yearId == null) {
                return false;
            }

            if (dto.getCode() == null || dto.getCode().isBlank()
                    || !persistTimetableConfiguration(dto.getCode())) {
                return false;
            }

            uploadPendingFiles(yearId);
            return true;
        } catch (Exception e) {
            log.error("Error saving school year", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private boolean persistTimetableConfiguration(String schoolYearCode) {
        try {
            ResponseEntity<eu.isygoit.dto.data.TimeTableConfigurationDto> response =
                    configurationService.saveAggregate(
                            timetableConfigurationEditor.configurationForYear(schoolYearCode));
            if (response != null && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return true;
            }
            append(I18n.t("school.year.timetable.configuration.save.error",
                    response == null ? "no response" : response.getStatusCode()));
        } catch (Exception exception) {
            log.error("Failed to save timetable configuration for school year {}", schoolYearCode, exception);
            append(I18n.t("school.year.timetable.configuration.save.error", exception.getMessage()));
        }
        return false;
    }

    /**
     * Flushes the queued attachments and appends the matching success message.
     */
    private void uploadPendingFiles(Long yearId) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<SchoolYearLinkedFileDto>> response =
                        service.uploadAdditionalFile(yearId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(yearId, fid, cat));
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    for (SchoolYearLinkedFileDto file : response.getBody()) {
                        additionalFilesManager.addFile(file);
                    }
                    uploaded += response.getBody().size();
                } else {
                    failed++;
                    append(I18n.t("school.year.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failed++;
                log.error("Failed to upload file {}", pending.name, ex);
                append(I18n.t("school.year.upload.error", ex.getMessage()));
            }
        }
        additionalFilesManager.clearPendingFiles();

        if (creating && failed > 0) {
            append(I18n.t(messagePrefix + ".success.but.upload.failed", failed));
        } else if (uploaded > 0) {
            append(I18n.t(messagePrefix + ".success.with.files", uploaded));
        } else {
            append(I18n.t(messagePrefix + ".success"));
        }
    }
}