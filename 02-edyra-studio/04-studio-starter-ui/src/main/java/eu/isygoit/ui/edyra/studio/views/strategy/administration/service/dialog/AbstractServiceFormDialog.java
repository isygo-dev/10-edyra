package eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceLinkedFileDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumServiceType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.ServicesPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form for create/update service.
 * A service always belongs to a department: the department selector is
 * {@code required}.
 *
 * <p>Attachment categories are backed by the annex table
 * {@value #SERVICE_FILE_CATEGORY_TABLE} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public abstract class AbstractServiceFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the service attachment categories.
     */
    private static final String SERVICE_FILE_CATEGORY_TABLE = "SVCFILECAT";

    final ServicesPanel parentView;
    final ServiceFacadeServiceApi service;
    final DepartmentFacadeServiceApi departmentService;
    private final String messagePrefix;
    private final boolean creating;

    TextField nameField;
    ComboBox<IEnumServiceType.Types> typeField;
    ComboBox<DepartmentMinDto> departmentField;
    TextField responsibleField;
    TextField siteField;
    TextArea descriptionField;
    Checkbox activeCheckbox;
    AdditionalFilesManager<ServiceLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractServiceFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              boolean creating,
                              ServicesPanel parentView,
                              ServiceFacadeServiceApi service,
                              DepartmentFacadeServiceApi departmentService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
        this.departmentService = departmentService;
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    abstract ServiceDto target();

    abstract Long persist(ServiceDto dto);

    AdditionalFilesManager<ServiceLinkedFileDto> customizeFiles(
            AdditionalFilesManager<ServiceLinkedFileDto> manager) {
        return manager;
    }

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildIdentificationSection(), buildFilesSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("service.dialog.section.identification"), VaadinIcon.CLUSTER);
        FormLayout form = StudioDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("service.field.name"));
        nameField.setRequired(true);


        typeField = new ComboBox<>(I18n.t("service.field.type"));
        typeField.setItems(IEnumServiceType.Types.values());
        typeField.setItemLabelGenerator(t -> I18n.t("service.type." + t));
        typeField.setRequired(true);

        departmentField = new ComboBox<>(I18n.t("service.field.department"));
        departmentField.setRequired(true);
        departmentField.setItemLabelGenerator(DepartmentMinDto::getName);
        departmentField.setItems(loadDepartments());

        responsibleField = new TextField(I18n.t("service.field.responsible"));
        siteField = new TextField(I18n.t("service.field.site"));

        descriptionField = new TextArea(I18n.t("service.field.description"));
        descriptionField.setMinHeight("70px");

        activeCheckbox = new Checkbox(I18n.t("service.field.active"));

        form.add(nameField, typeField, departmentField, responsibleField, siteField);
        form.add(descriptionField, 2);
        form.add(activeCheckbox, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildFilesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("service.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeFiles(AdditionalFilesManager.<ServiceLinkedFileDto>empty()
                .dropLabel(I18n.t("service.upload.drop.label"))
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
                log.warn("AnnexServiceApi unavailable; service file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #SERVICE_FILE_CATEGORY_TABLE}.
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
                    SERVICE_FILE_CATEGORY_TABLE,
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

    private List<DepartmentMinDto> loadDepartments() {
        var resp = departmentService.findAllList();
        return resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null
                ? resp.getBody()
                : List.of();
    }

    final void fillFrom(ServiceDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        typeField.setValue(dto.getServiceType());
        departmentField.setValue(loadDepartments().stream()
                .filter(d -> Objects.equals(d.getCode(), dto.getDepartmentCode()))
                .findFirst().orElse(null));
        responsibleField.setValue(dto.getResponsibleStaffCode() != null ? dto.getResponsibleStaffCode() : "");
        siteField.setValue(dto.getSite() != null ? dto.getSite() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()));
    }

    private void applyTo(ServiceDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setServiceType(typeField.getValue());
        dto.setDepartmentCode(departmentField.getValue() != null
                ? departmentField.getValue().getCode() : null);
        dto.setResponsibleStaffCode(blankToNull(responsibleField.getValue()));
        dto.setSite(blankToNull(siteField.getValue()));
        dto.setDescription(blankToNull(descriptionField.getValue()));
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("service.error.name.required"));
            return false;
        }
        if (typeField.getValue() == null) {
            append(I18n.t("service.error.type.required"));
            return false;
        }
        if (departmentField.getValue() == null) {
            append(I18n.t("service.error.department.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        parentView.showLoading(true);
        try {
            ServiceDto dto = target();
            applyTo(dto);

            Long svcId = persist(dto);
            if (svcId == null) return false;

            uploadPendingFiles(svcId);
            return true;
        } catch (Exception e) {
            log.error("Error saving service", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private void uploadPendingFiles(Long svcId) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<ServiceLinkedFileDto>> response =
                        service.uploadAdditionalFile(svcId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(svcId, fid, cat));
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    for (ServiceLinkedFileDto f : response.getBody()) additionalFilesManager.addFile(f);
                    uploaded += response.getBody().size();
                } else {
                    failed++;
                    append(I18n.t("service.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failed++;
                log.error("Failed to upload file {}", pending.name, ex);
                append(I18n.t("service.upload.error", ex.getMessage()));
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