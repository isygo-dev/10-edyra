package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.HexColorPicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolLevelsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the school level create/update dialogs: every editable
 * {@link SchoolLevelDto} field is declared here once, in four tabs
 * (identification &amp; classification, age/grade &amp; capacity, metadata,
 * files). {@code id} is never shown and {@code code} is always read-only
 * (assigned by the server). Attachments use {@link AdditionalFilesManager} in
 * <b>staging mode</b>: new files are queued locally and flushed once the level
 * is saved. Subclasses only decide how the DTO is persisted.
 *
 * <p>Attachment categories are backed by the annex table
 * {@value #SCHOOL_LEVEL_FILE_CATEGORY_TABLE} (see
 * {@link #fileCategoryEditor()}): the user picks an existing value or types a
 * new one, which is inserted into the annex with the current UI language.
 * Rows fall back to a plain text field when the annex service is unreachable.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractSchoolLevelFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the school level attachment categories.
     */
    private static final String SCHOOL_LEVEL_FILE_CATEGORY_TABLE = "LEVFILECAT";

    private static final List<String> GRADE_OPTIONS = Arrays.asList(
            "PS", "MS", "GS",
            "CP", "CE1", "CE2", "CM1", "CM2",
            "6ème", "5ème", "4ème", "3ème",
            "2nde", "1ère", "Terminale"
    );

    private static final List<VaadinIcon> ICON_OPTIONS = Arrays.stream(VaadinIcon.values()).toList();

    final SchoolLevelsPanel parentView;
    final SchoolLevelFacadeServiceApi service;
    private final String messagePrefix;
    private final boolean creating;

    /* identification & classification */
    TextField nameField;
    TextArea descriptionField;
    Checkbox activeCheckbox;
    ComboBox<IEnumSchoolCycle.Types> cycleCombo;
    IntegerField orderField;

    /* age / grade & capacity */
    IntegerField minAgeField;
    IntegerField maxAgeField;
    ComboBox<String> startGradeCombo;
    ComboBox<String> endGradeCombo;
    IntegerField capacityField;

    /* metadata */
    HexColorPicker colorCodeField;
    ComboBox<VaadinIcon> iconCombo;

    /* files */
    AdditionalFilesManager<SchoolLevelLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractSchoolLevelFormDialog(String title,
                                  Runnable onSuccess,
                                  String messagePrefix,
                                  boolean creating,
                                  SchoolLevelsPanel parentView,
                                  SchoolLevelFacadeServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static String iconLabel(VaadinIcon icon) {
        return icon.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static VaadinIcon iconFromName(String name) {
        if (name == null || name.isBlank()) return null;
        try {
            VaadinIcon icon = VaadinIcon.valueOf(name);
            return ICON_OPTIONS.contains(icon) ? icon : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract SchoolLevelDto target();

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Persists the DTO; returns the stored level id, or null after appending an error.
     */
    abstract Long persist(SchoolLevelDto dto);

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<SchoolLevelLinkedFileDto> customizeFiles(
            AdditionalFilesManager<SchoolLevelLinkedFileDto> manager) {
        return manager;
    }

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildTabs());
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("school.level.dialog.details.section.identification")), buildIdentificationTab());
        tabs.add(new Tab(I18n.t("school.level.dialog.details.section.ageRange")), buildAgeAndCapacityTab());
        tabs.add(new Tab(I18n.t("school.level.dialog.details.section.metadata")), buildMetadataTab());
        tabs.add(new Tab(I18n.t("school.level.field.additional.files")), buildFilesTab());
        return tabs;
    }

    private Component buildIdentificationTab() {
        VerticalLayout tab = StudioDialogLayout.stack();
        tab.add(buildIdentificationSection(), buildClassificationSection());
        return tab;
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.dialog.details.section.identification"), VaadinIcon.TAG);
        FormLayout form = StudioDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("school.level.field.name"));
        nameField.setRequired(true);
        nameField.setMaxLength(100);
        nameField.setClearButtonVisible(true);


        descriptionField = StudioDialogLayout.tall(new TextArea(I18n.t("school.level.field.description")));
        descriptionField.setMaxLength(2000);

        activeCheckbox = new Checkbox(I18n.t("school.level.field.active"));

        form.add(nameField, descriptionField, activeCheckbox);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildClassificationSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.dialog.details.section.classification"), VaadinIcon.SITEMAP);
        FormLayout form = StudioDialogLayout.responsiveForm();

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

        form.add(cycleCombo, orderField);
        section.add(form);
        return section;
    }

    private Component buildAgeAndCapacityTab() {
        VerticalLayout tab = StudioDialogLayout.stack();
        tab.add(buildAgeRangeSection(), buildCapacitySection());
        return tab;
    }

    private VerticalLayout buildAgeRangeSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.dialog.details.section.ageRange"), VaadinIcon.USER);
        FormLayout form = StudioDialogLayout.responsiveForm();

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

        // Auto-fill only on user-driven cycle changes so fillFrom() does not
        // overwrite the stored min/max ages with the cycle defaults.
        cycleCombo.addValueChangeListener(event -> {
            if (!event.isFromClient()) return;
            IEnumSchoolCycle.Types cycle = event.getValue();
            if (cycle == null) return;
            minAgeField.setValue(cycle.minAge());
            maxAgeField.setValue(cycle.maxAge());
            minAgeField.setHelperText(cycle.ageRange());
        });

        startGradeCombo = new ComboBox<>(I18n.t("school.level.field.startGrade"));
        startGradeCombo.setItems(GRADE_OPTIONS);
        startGradeCombo.setClearButtonVisible(true);
        startGradeCombo.setAllowCustomValue(true);

        endGradeCombo = new ComboBox<>(I18n.t("school.level.field.endGrade"));
        endGradeCombo.setItems(GRADE_OPTIONS);
        endGradeCombo.setClearButtonVisible(true);
        endGradeCombo.setAllowCustomValue(true);

        form.add(minAgeField, maxAgeField, startGradeCombo, endGradeCombo);
        section.add(form);
        return section;
    }

    private VerticalLayout buildCapacitySection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.dialog.details.section.capacity"), VaadinIcon.GROUP);
        FormLayout form = StudioDialogLayout.responsiveForm();

        capacityField = new IntegerField(I18n.t("school.level.field.capacity"));
        capacityField.setMin(0);
        capacityField.setMax(10000);
        capacityField.setStep(1);
        capacityField.setStepButtonsVisible(true);

        form.add(capacityField);
        section.add(form);
        return section;
    }

    private Component buildMetadataTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.dialog.details.section.metadata"), VaadinIcon.PAINTBRUSH);
        FormLayout form = StudioDialogLayout.responsiveForm();

        colorCodeField = new HexColorPicker(I18n.t("school.level.field.colorCode"));
        colorCodeField.setHelperText(I18n.t("school.level.field.colorCode.help"));

        iconCombo = new ComboBox<>(I18n.t("school.level.field.icon"));
        iconCombo.setItems(ICON_OPTIONS);
        iconCombo.setItemLabelGenerator(AbstractSchoolLevelFormDialog::iconLabel);
        iconCombo.setClearButtonVisible(true);
        iconCombo.setRenderer(new ComponentRenderer<>(icon -> {
            Icon preview = icon.create();
            preview.addClassName("icon-preview");
            HorizontalLayout row = new HorizontalLayout(preview, new Span(iconLabel(icon)));
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.setSpacing(true);
            return row;
        }));

        form.add(colorCodeField, iconCombo);
        section.add(form);
        return section;
    }

    private Component buildFilesTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("school.level.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeFiles(AdditionalFilesManager.<SchoolLevelLinkedFileDto>empty()
                .dropLabel(I18n.t("school.level.upload.drop.label"))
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
                log.warn("AnnexServiceApi unavailable; school level file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #SCHOOL_LEVEL_FILE_CATEGORY_TABLE}.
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
                    SCHOOL_LEVEL_FILE_CATEGORY_TABLE,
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

    /**
     * Cycle item label: "{group} - {name} ({age range})".
     */
    private String translateCycle(IEnumSchoolCycle.Types cycle) {
        String groupKey = "school.cycle.group." + cycle.group().name();
        String cycleKey = "school.cycle." + cycle.name();
        return I18n.t(groupKey) + " — " + I18n.t(cycleKey) + " (" + cycle.ageRange() + ")";
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills the form from an existing level (update flow).
     */
    final void fillFrom(SchoolLevelDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()));
        cycleCombo.setValue(dto.getCycle());
        orderField.setValue(dto.getOrderIndex());
        minAgeField.setValue(dto.getMinAge());
        maxAgeField.setValue(dto.getMaxAge());
        startGradeCombo.setValue(dto.getStartGrade());
        endGradeCombo.setValue(dto.getEndGrade());
        capacityField.setValue(dto.getCapacity());
        colorCodeField.setValue(dto.getColorCode());
        iconCombo.setValue(iconFromName(dto.getIcon()));
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(SchoolLevelDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionField.getValue() != null && !descriptionField.getValue().isBlank()
                ? descriptionField.getValue().trim() : null);
        dto.setCycle(cycleCombo.getValue());
        dto.setOrderIndex(orderField.getValue());
        dto.setMinAge(minAgeField.getValue());
        dto.setMaxAge(maxAgeField.getValue());
        dto.setStartGrade(startGradeCombo.getValue());
        dto.setEndGrade(endGradeCombo.getValue());
        dto.setCapacity(capacityField.getValue());
        dto.setColorCode(colorCodeField.getValue());
        dto.setIcon(iconCombo.getValue() != null ? iconCombo.getValue().name() : null);
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
    }

    private boolean isValid() {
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
            SchoolLevelDto dto = target();
            applyTo(dto);

            Long levelId = persist(dto);
            if (levelId == null) {
                return false;
            }

            uploadPendingFiles(levelId);
            return true;
        } catch (Exception e) {
            log.error("Error saving school level", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    /**
     * Flushes the queued attachments and appends the matching success message.
     */
    private void uploadPendingFiles(Long levelId) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<SchoolLevelLinkedFileDto>> response =
                        service.uploadAdditionalFile(levelId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(levelId, fid, cat));
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    for (SchoolLevelLinkedFileDto file : response.getBody()) {
                        additionalFilesManager.addFile(file);
                    }
                    uploaded += response.getBody().size();
                } else {
                    failed++;
                    append(I18n.t("school.level.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failed++;
                log.error("Failed to upload file {}", pending.name, ex);
                append(I18n.t("school.level.upload.error", ex.getMessage()));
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