package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.HexColorPicker;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolLevelsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link SchoolLevelDto}.
 *
 * <p>Additional files are managed by {@link AdditionalFilesManager} in
 * <b>staging mode</b>:
 * <ul>
 *   <li>Existing files — download via {@code service.download}, delete via
 *       {@code service.deleteAdditionalFile}.</li>
 *   <li>New drops — queued locally with a "pending" chip, flushed by
 *       {@link #onOk()} once {@code service.update(...)} succeeds.</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateSchoolLevelDialog extends BaseActionDialog {

    private static final List<String> GRADE_OPTIONS = Arrays.asList(
            "PS", "MS", "GS",
            "CP", "CE1", "CE2", "CM1", "CM2",
            "6ème", "5ème", "4ème", "3ème",
            "2nde", "1ère", "Terminale"
    );

    private static final List<VaadinIcon> ICON_OPTIONS =
            Arrays.stream(VaadinIcon.values()).toList();

    private final SchoolLevelsPanel parentView;
    private final SchoolLevelFacadeServiceApi service;
    private final SchoolLevelDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private TextArea descriptionField;
    private ComboBox<IEnumSchoolCycle.Types> cycleCombo;
    private IntegerField orderField;
    private IntegerField minAgeField;
    private IntegerField maxAgeField;
    private ComboBox<String> startGradeCombo;
    private ComboBox<String> endGradeCombo;
    private IntegerField capacityField;
    private HexColorPicker colorCodeField;
    private ComboBox<VaadinIcon> iconCombo;
    private Checkbox activeCheckbox;
    private AdditionalFilesManager<SchoolLevelLinkedFileDto> filesManager;

    public UpdateSchoolLevelDialog(SchoolLevelsPanel parentView,
                                   SchoolLevelFacadeServiceApi service,
                                   SchoolLevelDto original,
                                   Runnable onSuccess) {
        super(I18n.t("school.level.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.level.dialog.update.button"));
        setWidth("700px");
        buildForm();
        prefill();
        loadExistingFiles();
    }

    /* ==================================================================
     * Form construction
     * ================================================================== */

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        /* ----- Identification ----- */
        nameField = new TextField(I18n.t("school.level.field.name"));
        nameField.setRequired(true);
        nameField.setMaxLength(100);
        nameField.setClearButtonVisible(true);

        codeField = new TextField(I18n.t("school.level.field.code"));
        codeField.setRequired(true);
        codeField.setMaxLength(20);
        codeField.setHelperText(I18n.t("school.level.field.code.help"));
        codeField.setPattern("[A-Z0-9_-]+");
        codeField.setAllowedCharPattern("[A-Za-z0-9_-]");
        codeField.setClearButtonVisible(true);
        // Business code is immutable on update — keep the value, block edits.
        codeField.setReadOnly(true);

        descriptionField = new TextArea(I18n.t("school.level.field.description"));
        descriptionField.setMaxLength(2000);
        descriptionField.setMinHeight("80px");
        descriptionField.setMaxHeight("200px");

        /* ----- Classification ----- */
        cycleCombo = new ComboBox<>(I18n.t("school.level.field.cycle"));
        cycleCombo.setItems(IEnumSchoolCycle.Types.values());
        cycleCombo.setItemLabelGenerator(this::translateCycle);
        cycleCombo.setRequired(true);
        cycleCombo.setClearButtonVisible(true);

        orderField = new IntegerField(I18n.t("school.level.field.order"));
        orderField.setRequired(true);
        orderField.setMin(0);
        orderField.setMax(999);
        orderField.setStep(1);
        orderField.setStepButtonsVisible(true);
        orderField.setHelperText(I18n.t("school.level.field.order.help"));

        /* ----- Age range ----- */
        minAgeField = new IntegerField(I18n.t("school.level.field.minAge"));
        minAgeField.setMin(0);
        minAgeField.setMax(120);
        minAgeField.setStep(1);
        minAgeField.setStepButtonsVisible(true);

        maxAgeField = new IntegerField(I18n.t("school.level.field.maxAge"));
        maxAgeField.setMin(0);
        maxAgeField.setMax(120);
        maxAgeField.setStep(1);
        maxAgeField.setStepButtonsVisible(true);

        // Auto-fill only on user-driven cycle changes so prefill() doesn't
        // overwrite the entity's stored min/max ages with cycle defaults.
        cycleCombo.addValueChangeListener(event -> {
            if (!event.isFromClient()) return;
            IEnumSchoolCycle.Types cycle = event.getValue();
            if (cycle == null) return;
            minAgeField.setValue(cycle.minAge());
            maxAgeField.setValue(cycle.maxAge());
            minAgeField.setHelperText(cycle.ageRange());
        });

        /* ----- Grade range ----- */
        startGradeCombo = new ComboBox<>(I18n.t("school.level.field.startGrade"));
        startGradeCombo.setItems(GRADE_OPTIONS);
        startGradeCombo.setClearButtonVisible(true);
        startGradeCombo.setAllowCustomValue(true);

        endGradeCombo = new ComboBox<>(I18n.t("school.level.field.endGrade"));
        endGradeCombo.setItems(GRADE_OPTIONS);
        endGradeCombo.setClearButtonVisible(true);
        endGradeCombo.setAllowCustomValue(true);

        /* ----- Capacity & metadata ----- */
        capacityField = new IntegerField(I18n.t("school.level.field.capacity"));
        capacityField.setMin(0);
        capacityField.setMax(10000);
        capacityField.setStep(1);
        capacityField.setStepButtonsVisible(true);

        colorCodeField = new HexColorPicker(I18n.t("school.level.field.colorCode"));
        colorCodeField.setHelperText(I18n.t("school.level.field.colorCode.help"));

        iconCombo = new ComboBox<>(I18n.t("school.level.field.icon"));
        iconCombo.setItems(ICON_OPTIONS);
        iconCombo.setItemLabelGenerator(icon ->
                icon.name().toLowerCase(Locale.ROOT).replace('_', ' '));
        iconCombo.setClearButtonVisible(true);
        iconCombo.setRenderer(new ComponentRenderer<>(icon -> {
            Icon preview = icon.create();
            preview.addClassName("icon-preview");
            Span label = new Span(icon.name().toLowerCase(Locale.ROOT).replace('_', ' '));
            HorizontalLayout row = new HorizontalLayout(preview, label);
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.setSpacing(true);
            return row;
        }));

        activeCheckbox = new Checkbox(I18n.t("school.level.field.active"));

        /* ----- Staged file manager ----- */
        filesManager = AdditionalFilesManager.<SchoolLevelLinkedFileDto>empty()
                .title(I18n.t("school.level.field.additional.files"))
                .dropLabel(I18n.t("school.level.upload.drop.label"))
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

        form.add(nameField, codeField, descriptionField, cycleCombo, orderField,
                minAgeField, maxAgeField, startGradeCombo, endGradeCombo,
                capacityField, colorCodeField, iconCombo, activeCheckbox,
                filesManager);
        add(form);
    }

    /**
     * Cycle item label: "{group} — {name} ({age range})".
     * <p>Example: {@code "Compulsory education — Middle school (collège) (11–15)"}
     */
    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String groupKey = "school.cycle.group."
                + cycle.group().name().toLowerCase(Locale.ROOT);
        String cycleKey = "school.cycle." + cycle.name().toLowerCase(Locale.ROOT);
        return I18n.t(groupKey) + " — " + I18n.t(cycleKey)
                + " (" + cycle.ageRange() + ")";
    }

    /* ==================================================================
     * Prefill / reload
     * ================================================================== */

    private void prefill() {
        nameField.setValue(original.getName() != null ? original.getName() : "");
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        descriptionField.setValue(original.getDescription() != null
                ? original.getDescription() : "");
        cycleCombo.setValue(original.getCycle());
        orderField.setValue(original.getOrderIndex());
        minAgeField.setValue(original.getMinAge());
        maxAgeField.setValue(original.getMaxAge());
        startGradeCombo.setValue(original.getStartGrade());
        endGradeCombo.setValue(original.getEndGrade());
        capacityField.setValue(original.getCapacity());
        colorCodeField.setValue(original.getColorCode());
        iconCombo.setValue(iconFromName(original.getIcon()));
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(original.getStatus()));
    }

    /**
     * The list endpoint returns min DTOs without {@code additionalFiles}.
     * If the DTO passed to this dialog has no files, re-fetch the full DTO
     * by id so the file list can be rendered. Falls back to the original
     * DTO on any error.
     */
    private void loadExistingFiles() {
        SchoolLevelDto source = original;

        boolean needsReload = original != null
                && original.getId() != null
                && (original.getAdditionalFiles() == null
                || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full school level {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }

    private VaadinIcon iconFromName(String name) {
        if (name == null || name.isBlank()) return null;
        try {
            VaadinIcon icon = VaadinIcon.valueOf(name);
            return ICON_OPTIONS.contains(icon) ? icon : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /* ==================================================================
     * Save
     * ================================================================== */

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()
                || cycleCombo.getValue() == null
                || orderField.getValue() == null) {
            append(I18n.t("school.level.error.fields.required"));
            return false;
        }
        if (minAgeField.getValue() != null && maxAgeField.getValue() != null
                && minAgeField.getValue() > maxAgeField.getValue()) {
            append(I18n.t("school.level.error.age.range"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            // Code is immutable on update — do NOT overwrite it here.
            original.setDescription(descriptionField.getValue() != null
                    && !descriptionField.getValue().isBlank()
                    ? descriptionField.getValue().trim() : null);
            original.setCycle(cycleCombo.getValue());
            original.setOrderIndex(orderField.getValue());
            original.setMinAge(minAgeField.getValue());
            original.setMaxAge(maxAgeField.getValue());
            original.setStartGrade(startGradeCombo.getValue());
            original.setEndGrade(endGradeCombo.getValue());
            original.setCapacity(capacityField.getValue());
            original.setColorCode(colorCodeField.getValue());
            original.setIcon(iconCombo.getValue() != null
                    ? iconCombo.getValue().name() : null);
            original.setStatus(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED);

            // Ensure the DTO reflects the current committed list even if
            // onFilesChanged hasn't fired (e.g. no file operations).
            if (original.getAdditionalFiles() == null) {
                original.setAdditionalFiles(new ArrayList<>(filesManager.getFiles()));
            }

            ResponseEntity<SchoolLevelDto> response =
                    service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.level.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploadedCount = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<SchoolLevelLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(
                                    original.getId(), pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful()
                            && uploadResp.getBody() != null) {
                        for (SchoolLevelLinkedFileDto f : uploadResp.getBody()) {
                            filesManager.addFile(f);
                        }
                        uploadedCount += uploadResp.getBody().size();
                    } else {
                        append(I18n.t("school.level.upload.error",
                                uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    log.error("Failed to upload pending file {}", pending.name, ex);
                    append(I18n.t("school.level.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (uploadedCount > 0) {
                append(I18n.t("school.level.dialog.update.success.with.files",
                        uploadedCount));
            } else {
                append(I18n.t("school.level.dialog.update.success"));
            }
            return true;

        } catch (Exception e) {
            log.error("Error updating school level", e);
            append(I18n.t("school.level.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}