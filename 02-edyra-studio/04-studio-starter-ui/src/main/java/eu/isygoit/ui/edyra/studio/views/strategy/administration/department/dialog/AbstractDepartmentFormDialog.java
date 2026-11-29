package eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentLinkedFileDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.enums.IEnumDepartmentType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.DepartmentsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form for create/update department.
 *
 * <p>Services are edited inline:
 * <ul>
 *   <li>+ Service existant → {@link AddServiceToDepartmentDialog} in EXISTING mode</li>
 *   <li>+ Nouveau service → {@link AddServiceToDepartmentDialog} in NEW mode</li>
 * </ul>
 * <b>Save order:</b> new services ({@code id == null}) are persisted one by one
 * through {@link ServiceFacadeServiceApi#create(ServiceDto)} first — the backend
 * assigns their {@code code} — then the department is saved with the resolved
 * list. If the department save fails, the services created in this run are
 * rolled back (best-effort {@link ServiceFacadeServiceApi#delete(Long)}).
 *
 * <p>Attachment categories are backed by the annex table
 * {@value #DEPARTMENT_FILE_CATEGORY_TABLE} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public abstract class AbstractDepartmentFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the department attachment categories.
     */
    private static final String DEPARTMENT_FILE_CATEGORY_TABLE = "DEPFILECAT";

    final DepartmentsPanel parentView;
    final DepartmentFacadeServiceApi service;
    final ServiceFacadeServiceApi serviceService;
    final SchoolSiteServiceApi schoolSiteService;
    final List<ServiceDto> selectedServices = new ArrayList<>();
    private final String messagePrefix;
    private final boolean creating;
    /**
     * Ids of the services created during the current {@link #onOk()} attempt.
     * Used to roll back if the department save fails afterwards.
     */
    private final List<Long> createdServiceIds = new ArrayList<>();
    // Form fields
    TextField nameField;
    ComboBox<IEnumDepartmentType.Types> typeField;
    TextField responsibleField;
    ComboBox<SchoolSiteMinDto> siteCombo;
    TextArea descriptionField;
    Checkbox activeCheckbox;
    AdditionalFilesManager<DepartmentLinkedFileDto> additionalFilesManager;
    // Services editor
    VerticalLayout servicesList;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractDepartmentFormDialog(String title,
                                 Runnable onSuccess,
                                 String messagePrefix,
                                 boolean creating,
                                 DepartmentsPanel parentView,
                                 DepartmentFacadeServiceApi service,
                                 ServiceFacadeServiceApi serviceService,
                                 SchoolSiteServiceApi schoolSiteService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
        this.serviceService = serviceService;
        this.schoolSiteService = schoolSiteService;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    abstract DepartmentDto target();

    abstract Long persist(DepartmentDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    AdditionalFilesManager<DepartmentLinkedFileDto> customizeFiles(
            AdditionalFilesManager<DepartmentLinkedFileDto> manager) {
        return manager;
    }

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildIdentificationSection(),
                buildServicesSection(),
                buildFilesSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("department.dialog.section.identification"), VaadinIcon.SITEMAP);
        FormLayout form = StudioDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("department.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("department.field.name.placeholder"));


        typeField = new ComboBox<>(I18n.t("department.field.type"));
        typeField.setItems(IEnumDepartmentType.Types.values());
        typeField.setItemLabelGenerator(t -> I18n.t("department.type." + t));
        typeField.setRequired(true);

        responsibleField = new TextField(I18n.t("department.field.responsible"));
        responsibleField.setPlaceholder(I18n.t("department.field.responsible.placeholder"));

        siteCombo = new ComboBox<>(I18n.t("department.field.site"));
        List<SchoolSiteMinDto> sites = loadSchoolSites();
        siteCombo.setItems(sites);
        siteCombo.setItemLabelGenerator(site -> site.getName() == null || site.getName().isBlank()
                ? site.getCode()
                : site.getName());
        siteCombo.setRequired(true);
        siteCombo.setClearButtonVisible(true);
        if (sites.isEmpty()) {
            siteCombo.setHelperText(I18n.t("department.site.none.available"));
        }

        descriptionField = new TextArea(I18n.t("department.field.description"));
        descriptionField.setMinHeight("80px");

        activeCheckbox = new Checkbox(I18n.t("department.field.active"));

        form.add(nameField, typeField, responsibleField, siteCombo);
        form.add(descriptionField, 2);
        form.add(activeCheckbox, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildServicesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("department.dialog.section.services"), VaadinIcon.CLUSTER);

        Button addExistingServiceBtn = new Button(
                I18n.t("department.services.add.existing"),
                new Icon(VaadinIcon.PLUS),
                e -> openAddServiceDialog(AddServiceToDepartmentDialog.Mode.EXISTING));
        addExistingServiceBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        Button createNewServiceBtn = new Button(
                I18n.t("department.services.create.new"),
                new Icon(VaadinIcon.PLUS_CIRCLE),
                e -> openAddServiceDialog(AddServiceToDepartmentDialog.Mode.NEW));
        createNewServiceBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST, ButtonVariant.LUMO_SMALL);

        HorizontalLayout actions = new HorizontalLayout(addExistingServiceBtn, createNewServiceBtn);
        actions.setSpacing(true);

        servicesList = new VerticalLayout();
        servicesList.setPadding(false);
        servicesList.setSpacing(true);
        servicesList.setWidthFull();

        section.add(actions, servicesList);
        refreshServicesList();
        return section;
    }

    private List<SchoolSiteMinDto> loadSchoolSites() {
        try {
            ResponseEntity<List<SchoolSiteMinDto>> response = schoolSiteService.findAllList();
            if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                String details = response == null ? "no response" : "HTTP " + response.getStatusCode();
                log.warn("Failed to load school sites: {}", details);
                append(I18n.t("department.error.sites.load", details));
                return List.of();
            }
            return response.getBody() == null ? List.of() : response.getBody().stream()
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception e) {
            log.error("Failed to load school sites", e);
            append(I18n.t("department.error.sites.load", e.getMessage()));
            return List.of();
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Services editor
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildFilesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("department.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeFiles(AdditionalFilesManager.<DepartmentLinkedFileDto>empty()
                .dropLabel(I18n.t("department.upload.drop.label"))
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
                log.warn("AnnexServiceApi unavailable; department file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #DEPARTMENT_FILE_CATEGORY_TABLE}.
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
                    DEPARTMENT_FILE_CATEGORY_TABLE,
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

    private void openAddServiceDialog(AddServiceToDepartmentDialog.Mode mode) {
        List<ServiceDto> pool = loadExistingServicePool();
        new AddServiceToDepartmentDialog(mode, pool, serviceService,
                selected -> {
                    if (selected != null) {
                        selectedServices.add(selected);
                        refreshServicesList();
                    }
                }).open();
    }

    private List<ServiceDto> loadExistingServicePool() {
        ResponseEntity<List<ServiceDto>> resp = serviceService.findAllListFull();
        List<ServiceDto> all = resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null
                ? resp.getBody()
                : List.of();

        List<Long> alreadySelectedIds = selectedServices.stream()
                .map(ServiceDto::getId)
                .filter(Objects::nonNull)
                .toList();

        return all.stream()
                .filter(s -> {
                    if (s.getId() != null && alreadySelectedIds.contains(s.getId())) return false;
                    return s.getDepartmentCode() == null || s.getDepartmentCode().isBlank();
                })
                .toList();
    }

    private void refreshServicesList() {
        servicesList.removeAll();
        if (selectedServices.isEmpty()) {
            Span empty = new Span(I18n.t("department.services.empty"));
            empty.addClassName("wams-dlg-empty");
            servicesList.add(empty);
            return;
        }
        for (ServiceDto svc : selectedServices) {
            servicesList.add(buildServiceRow(svc));
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    private HorizontalLayout buildServiceRow(ServiceDto svc) {
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("wams-dlg-card");

        Icon icon = VaadinIcon.CLUSTER.create();
        icon.addClassName("wams-dlg-card__icon");

        Span name = new Span(svc.getName());
        name.addClassName("wams-dlg-card__title");

        Span typeTag = new Span(I18n.t("service.type." + svc.getServiceType()));
        typeTag.addClassNames("wams-dlg-chip", "wams-dlg-chip--muted");

        Span idTag = new Span(svc.getId() == null
                ? I18n.t("service.row.pending")
                : svc.getCode());
        idTag.addClassNames("wams-dlg-note", "wams-dlg-code");

        Button remove = new Button(new Icon(VaadinIcon.CLOSE_SMALL));
        remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        remove.getElement().setAttribute("title", I18n.t("department.services.remove.tooltip"));
        remove.addClickListener(e -> {
            selectedServices.remove(svc);
            refreshServicesList();
        });

        row.add(icon, name, typeTag, idTag, remove);
        row.expand(name);
        return row;
    }

    final void fillFrom(DepartmentDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        typeField.setValue(dto.getDepartmentType());
        responsibleField.setValue(dto.getResponsibleStaffCode() != null ? dto.getResponsibleStaffCode() : "");
        String siteCode = dto.getSite();
        if (siteCode != null) {
            siteCombo.getListDataView().getItems()
                    .filter(site -> siteCode.equals(site.getCode()))
                    .findFirst()
                    .ifPresent(siteCombo::setValue);
        }
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()));

        selectedServices.clear();
        if (dto.getServices() != null) selectedServices.addAll(dto.getServices());
        refreshServicesList();
    }

    /**
     * Copies the form fields into {@code dto} and replaces its {@code services}
     * list with {@code resolvedServices} (services already persisted — new ones
     * carry their backend-assigned id and code).
     */
    private void applyTo(DepartmentDto dto, List<ServiceDto> resolvedServices) {
        dto.setName(nameField.getValue().trim());
        dto.setDepartmentType(typeField.getValue());
        dto.setResponsibleStaffCode(blankToNull(responsibleField.getValue()));
        dto.setSite(siteCombo.getValue().getCode());
        dto.setDescription(blankToNull(descriptionField.getValue()));
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
        dto.setServices(new ArrayList<>(resolvedServices));
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("department.error.name.required"));
            return false;
        }
        if (typeField.getValue() == null) {
            append(I18n.t("department.error.type.required"));
            return false;
        }
        if (siteCombo.getValue() == null) {
            append(I18n.t("department.error.site.required"));
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save — phase 1 (services) then phase 2 (department) + rollback
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        parentView.showLoading(true);
        try {
            // Phase 1 — persist services one by one (backend assigns code)
            List<ServiceDto> resolvedServices = persistServices();
            if (resolvedServices == null) return false;

            // Phase 2 — save/update department with the resolved list
            DepartmentDto dto = target();
            applyTo(dto, resolvedServices);

            Long deptId = persist(dto);
            if (deptId == null) {
                rollbackCreatedServices();
                return false;
            }

            uploadPendingFiles(deptId);
            createdServiceIds.clear(); // success — nothing to roll back
            return true;
        } catch (Exception e) {
            log.error("Error saving department", e);
            rollbackCreatedServices();
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    /**
     * For each selected service: skip if already persisted ({@code id != null}),
     * otherwise persist via the service API so the backend generates the code.
     * Returns the resolved list, or {@code null} after appending an error.
     * On any failure, services created so far in this run are rolled back.
     */
    private List<ServiceDto> persistServices() {
        List<ServiceDto> resolved = new ArrayList<>();
        for (ServiceDto svc : selectedServices) {
            if (svc.getId() != null) {
                resolved.add(svc);
                continue;
            }
            try {
                ResponseEntity<ServiceDto> resp = serviceService.create(svc);
                if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                    append(I18n.t("department.services.persist.error",
                            svc.getName(), "HTTP " + resp.getStatusCode()));
                    rollbackCreatedServices();
                    return null;
                }
                ServiceDto saved = resp.getBody();
                createdServiceIds.add(saved.getId());
                resolved.add(saved);
            } catch (Exception e) {
                log.error("Failed to persist service {}", svc.getName(), e);
                append(I18n.t("department.services.persist.error", svc.getName(), e.getMessage()));
                rollbackCreatedServices();
                return null;
            }
        }
        return resolved;
    }

    /**
     * Best-effort cleanup of services created during a failed department save.
     * Errors are logged, not surfaced — the user already sees the department
     * save error.
     */
    private void rollbackCreatedServices() {
        for (Long id : createdServiceIds) {
            try {
                serviceService.delete(id);
            } catch (Exception e) {
                log.warn("Failed to rollback service {}", id, e);
            }
        }
        createdServiceIds.clear();
    }

    private void uploadPendingFiles(Long deptId) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<DepartmentLinkedFileDto>> response =
                        service.uploadAdditionalFile(deptId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(deptId, fid, cat));
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    for (DepartmentLinkedFileDto file : response.getBody()) {
                        additionalFilesManager.addFile(file);
                    }
                    uploaded += response.getBody().size();
                } else {
                    failed++;
                    append(I18n.t("department.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failed++;
                log.error("Failed to upload file {}", pending.name, ex);
                append(I18n.t("department.upload.error", ex.getMessage()));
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