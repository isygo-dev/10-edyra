package eu.isygoit.ui.edyra.pilot.views.strategy.administration.department.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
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
import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentLinkedFileDto;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.enums.IEnumDepartmentType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.DepartmentsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form for create/update department.
 * <p>Services are edited inline:
 * <ul>
 *   <li>+ Service existant → {@link AddServiceToDepartmentDialog} in EXISTING mode</li>
 *   <li>+ Nouveau service → {@link AddServiceToDepartmentDialog} in NEW mode</li>
 * </ul>
 * Selected / new services are held in {@link #selectedServices} and persisted
 * with the department (cascade).
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public abstract class AbstractDepartmentFormDialog extends PilotActionDialog {

    final DepartmentsPanel parentView;
    final DepartmentFacadeServiceApi service;
    final ServiceFacadeServiceApi serviceService;
    private final String messagePrefix;
    private final boolean creating;

    // Form fields
    TextField nameField;
    TextField codeField;
    ComboBox<IEnumDepartmentType.Types> typeField;
    TextField responsibleField;
    TextField siteField;
    TextArea descriptionField;
    Checkbox activeCheckbox;
    AdditionalFilesManager<DepartmentLinkedFileDto> filesManager;

    // Services editor
    VerticalLayout servicesList;
    final List<ServiceDto> selectedServices = new ArrayList<>();

    AbstractDepartmentFormDialog(String title,
                                 Runnable onSuccess,
                                 String messagePrefix,
                                 boolean creating,
                                 DepartmentsPanel parentView,
                                 DepartmentFacadeServiceApi service,
                                 ServiceFacadeServiceApi serviceService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
        this.serviceService = serviceService;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    abstract DepartmentDto target();

    abstract Long persist(DepartmentDto dto);

    AdditionalFilesManager<DepartmentLinkedFileDto> customizeFiles(
            AdditionalFilesManager<DepartmentLinkedFileDto> manager) {
        return manager;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildIdentificationSection(),
                buildServicesSection(),
                buildFilesSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("department.dialog.section.identification"), VaadinIcon.SITEMAP);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("department.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("department.field.name.placeholder"));

        codeField = new TextField(I18n.t("department.field.code"));
        codeField.setReadOnly(true);

        typeField = new ComboBox<>(I18n.t("department.field.type"));
        typeField.setItems(IEnumDepartmentType.Types.values());
        typeField.setItemLabelGenerator(t -> I18n.t("department.type." + t));
        typeField.setRequired(true);

        responsibleField = new TextField(I18n.t("department.field.responsible"));
        responsibleField.setPlaceholder(I18n.t("department.field.responsible.placeholder"));

        siteField = new TextField(I18n.t("department.field.site"));

        descriptionField = new TextArea(I18n.t("department.field.description"));
        descriptionField.setMinHeight("80px");

        activeCheckbox = new Checkbox(I18n.t("department.field.active"));

        form.add(nameField, codeField, typeField, responsibleField, siteField);
        form.add(descriptionField, 2);
        form.add(activeCheckbox, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildServicesSection() {
        VerticalLayout section = PilotDialogLayout.section(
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

    private VerticalLayout buildFilesSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("department.field.additional.files"), VaadinIcon.FILE);

        filesManager = customizeFiles(AdditionalFilesManager.<DepartmentLinkedFileDto>empty()
                .dropLabel(I18n.t("department.upload.drop.label"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES))
                .build();
        section.add(filesManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Services editor
     * ══════════════════════════════════════════════════════════════ */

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
            empty.getStyle()
                    .set("color", "var(--lumo-secondary-text-color)")
                    .set("font-style", "italic")
                    .set("font-size", "var(--lumo-font-size-s)");
            servicesList.add(empty);
            return;
        }
        for (ServiceDto svc : selectedServices) {
            servicesList.add(buildServiceRow(svc));
        }
    }

    private HorizontalLayout buildServiceRow(ServiceDto svc) {
        HorizontalLayout row = new HorizontalLayout();
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.getStyle()
                .set("padding", "8px 12px")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");

        Icon icon = VaadinIcon.CLUSTER.create();
        icon.setSize("16px");

        Span name = new Span(svc.getName());
        name.getStyle().set("font-weight", "600");

        Span typeTag = new Span(I18n.t("service.type." + svc.getServiceType()));
        typeTag.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("padding", "2px 8px")
                .set("background", "var(--lumo-contrast-10pct)")
                .set("border-radius", "10px");

        Span idTag = new Span(svc.getId() == null
                ? I18n.t("service.row.pending")
                : svc.getCode());
        idTag.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("font-family", "monospace");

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

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(DepartmentDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        typeField.setValue(dto.getDepartmentType());
        responsibleField.setValue(dto.getResponsibleStaffCode() != null ? dto.getResponsibleStaffCode() : "");
        siteField.setValue(dto.getSite() != null ? dto.getSite() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()));

        selectedServices.clear();
        if (dto.getServices() != null) selectedServices.addAll(dto.getServices());
        refreshServicesList();
    }

    private void applyTo(DepartmentDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDepartmentType(typeField.getValue());
        dto.setResponsibleStaffCode(blankToNull(responsibleField.getValue()));
        dto.setSite(blankToNull(siteField.getValue()));
        dto.setDescription(blankToNull(descriptionField.getValue()));
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
        dto.setServices(new ArrayList<>(selectedServices));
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
        return true;
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        parentView.showLoading(true);
        try {
            DepartmentDto dto = target();
            applyTo(dto);

            Long deptId = persist(dto);
            if (deptId == null) return false;

            uploadPendingFiles(deptId);
            return true;
        } catch (Exception e) {
            log.error("Error saving department", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private void uploadPendingFiles(Long deptId) {
        int uploaded = 0;
        int failed = 0;
        for (PendingFile pending : filesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<DepartmentLinkedFileDto>> response =
                        service.uploadAdditionalFile(deptId, pending.toMultipartFile());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    for (DepartmentLinkedFileDto file : response.getBody()) {
                        filesManager.addFile(file);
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