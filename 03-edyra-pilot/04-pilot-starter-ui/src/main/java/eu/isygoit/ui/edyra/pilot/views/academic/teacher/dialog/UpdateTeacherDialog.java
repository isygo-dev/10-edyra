package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link TeacherDto}.
 * <p>All file operations (profile photo, primary document, additional files)
 * are delegated to the linked {@link StaffDto} through
 * {@link StaffFacadeServiceApi}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final TeacherDto original;
    private final Runnable onSuccess;

    /** Resolved once — the linked staff id, or {@code null} if unlinked. */
    private Long linkedStaffId;

    /* identity */
    private TextField codeField;
    private TextField firstNameField;
    private TextField lastNameField;
    private EmailField emailField;
    private TextField phoneField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;

    /* professional */
    private TextField specializationField;
    private DatePicker hireDatePicker;
    private TextField qualificationsField;
    private TextArea staffNotesArea;

    /* image (staff) */
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button removeImageButton;

    /* multi file (staff) */
    private AdditionalFilesManager<StaffLinkedFileDto> filesManager;
    private OneFilesManager singleFileManager;

    public UpdateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               TeacherDto original,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.original = original;
        this.onSuccess = onSuccess;

        this.linkedStaffId = (original.getStaffRef() != null)
                ? original.getStaffRef().getId() : null;

        setOkButtonText(I18n.t("teacher.dialog.update.button"));
        setWidth("880px");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.getStyle().set("gap", "18px");

        root.add(buildProfilePhotoSection(), buildTabs());
        add(root);

        prefill();
        loadExistingFiles();
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile photo (staff)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildProfilePhotoSection() {
        HorizontalLayout section = new HorizontalLayout();
        section.setWidthFull();
        section.setAlignItems(FlexComponent.Alignment.CENTER);
        section.setSpacing(true);
        section.getStyle()
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("background", "linear-gradient(135deg, var(--lumo-primary-color-5pct), var(--lumo-contrast-5pct))")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "20px");

        Div avatarWrap = new Div();
        avatarWrap.getStyle()
                .set("width", "96px").set("height", "96px")
                .set("border-radius", "50%").set("overflow", "hidden")
                .set("display", "flex").set("align-items", "center")
                .set("justify-content", "center").set("flex-shrink", "0")
                .set("background", "var(--lumo-base-color)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 4px 14px rgba(0,0,0,0.08)");

        avatarPlaceholderIcon = VaadinIcon.USER.create();
        avatarPlaceholderIcon.setSize("42px");
        avatarPlaceholderIcon.getStyle().set("color", "var(--lumo-contrast-40pct)");

        imageThumbnail = new Image();
        imageThumbnail.setWidth("100%");
        imageThumbnail.setHeight("100%");
        imageThumbnail.getStyle().set("object-fit", "cover");
        imageThumbnail.setVisible(false);

        avatarWrap.add(avatarPlaceholderIcon, imageThumbnail);

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "6px");
        info.setWidthFull();

        Span title = new Span(I18n.t("teacher.field.profile.image"));
        title.getStyle().set("font-weight", "600").set("font-size", "15px");

        Span help = new Span(linkedStaffId == null
                ? I18n.t("teacher.field.profile.image.no.staff")
                : I18n.t("teacher.field.profile.image.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

        Button uploadImageButton = new Button(I18n.t("teacher.field.change.image"),
                e -> openCropperDialog());
        uploadImageButton.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        uploadImageButton.setEnabled(linkedStaffId != null);

        removeImageButton = new Button(I18n.t("teacher.field.image.remove"),
                VaadinIcon.TRASH.create());
        removeImageButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        removeImageButton.setVisible(false);
        removeImageButton.addClickListener(e -> clearImage());

        HorizontalLayout actions = new HorizontalLayout(uploadImageButton, removeImageButton);
        actions.setPadding(false);
        actions.setSpacing(true);

        info.add(title, help, actions);
        section.add(avatarWrap, info);
        section.expand(info);

        String imagePath = original.getStaffRef() != null
                ? original.getStaffRef().getImagePath() : null;
        if (imagePath != null && !imagePath.isBlank()) {
            try {
                imageThumbnail.setSrc(imagePath);
                imageThumbnail.setVisible(true);
                avatarPlaceholderIcon.setVisible(false);
                removeImageButton.setVisible(true);
            } catch (Exception ex) {
                log.warn("Failed to render existing image for staff {}", linkedStaffId, ex);
            }
        }
        return section;
    }

    private void clearImage() {
        selectedImageFile = null;
        imageThumbnail.setVisible(false);
        avatarPlaceholderIcon.setVisible(true);
        removeImageButton.setVisible(false);
    }

    private void openCropperDialog() {
        if (linkedStaffId == null) return;
        new ImageCropperDialog(cropped -> {
            if (cropped != null) {
                selectedImageFile = cropped;
                updateImageThumbnail(cropped);
            }
        }).open();
    }

    private void updateImageThumbnail(MultipartFile file) {
        try {
            String base64 = "data:" + file.getContentType() + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(file.getBytes());
            imageThumbnail.setSrc(base64);
            imageThumbnail.setVisible(true);
            avatarPlaceholderIcon.setVisible(false);
            removeImageButton.setVisible(true);
        } catch (Exception ex) {
            log.warn("Failed to render image thumbnail", ex);
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Tabs
     * ══════════════════════════════════════════════════════════════ */

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("teacher.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("teacher.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("teacher.tab.files")), buildFilesTab());
        return tabs;
    }

    private FormLayout buildIdentityTab() {
        FormLayout form = twoCol();
        codeField = new TextField(I18n.t("teacher.field.code"));
        firstNameField = new TextField(I18n.t("teacher.field.first.name"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("teacher.field.last.name"));
        lastNameField.setRequired(true);
        emailField = new EmailField(I18n.t("teacher.field.email"));
        emailField.setRequired(true);
        phoneField = new TextField(I18n.t("teacher.field.phone"));
        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("teacher.status." + s.name()));
        statusCombo.setRequired(true);

        form.add(codeField, statusCombo);
        form.add(firstNameField, lastNameField);
        form.add(emailField, phoneField);
        return form;
    }

    private FormLayout buildProfessionalTab() {
        FormLayout form = twoCol();
        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        hireDatePicker = new DatePicker(I18n.t("teacher.field.hire.date"));
        qualificationsField = new TextField(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder("CSV: PhD Mathematics, Cambridge CELTA");
        staffNotesArea = new TextArea(I18n.t("teacher.field.staff.notes"));
        staffNotesArea.setWidthFull();

        form.add(specializationField, hireDatePicker);
        form.add(qualificationsField, 2);
        form.add(staffNotesArea, 2);
        return form;
    }

    private FormLayout twoCol() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));
        return form;
    }

    private Component buildFilesTab() {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle().set("gap", "18px");

        if (linkedStaffId == null) {
            Span msg = new Span(I18n.t("teacher.files.no.linked.staff"));
            msg.getStyle().set("color", "var(--lumo-secondary-text-color)")
                    .set("font-size", "13px");
            wrap.add(msg);
            return wrap;
        }

        wrap.add(buildSingleFileSection(), buildMultiFileSection());
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Single primary document (staff)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("teacher.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("teacher.field.primary.document.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        singleFileManager = OneFilesManager.create()
                .dropLabel(I18n.t("teacher.upload.drop.single.replace"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) -> linkedStaffId == null
                        ? null : staffService.downloadFile(linkedStaffId, null))
                .build();
        String existingFileName = original.getStaffRef() != null
                ? original.getStaffRef().getOriginalFileName() : null;
        if (linkedStaffId != null && existingFileName != null && !existingFileName.isBlank()) {
            singleFileManager.setFile(existingFileName, original.getStaffRef().getType(), linkedStaffId);
        }
        wrap.add(singleFileManager);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file (staff)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("teacher.field.additional.files"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("teacher.field.additional.files.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        final Long staffId = linkedStaffId;
        filesManager = AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("teacher.upload.drop.multi"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) ->
                        staffId == null ? null : staffService.download(staffId, fileId, version))
                .deleter(fileId -> {
                    if (staffId == null) return false;
                    ResponseEntity<Boolean> resp =
                            staffService.deleteAdditionalFile(staffId, fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(files -> {
                    if (original.getStaffRef() != null) {
                        original.getStaffRef().setAdditionalFiles(files);
                    }
                })
                .build();

        wrap.add(filesManager);
        return wrap;
    }

    private void loadExistingFiles() {
        if (linkedStaffId == null) {
            filesManager.setFiles(new ArrayList<>());
            return;
        }
        StaffDto staff = original.getStaffRef();
        boolean needsReload = staff == null
                || staff.getAdditionalFiles() == null
                || staff.getAdditionalFiles().isEmpty();
        if (needsReload) {
            try {
                var response = staffService.findById(linkedStaffId);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    staff = response.getBody();
                    original.setStaffRef(staff);
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full staff {}", linkedStaffId, ex);
            }
        }
        filesManager.setFiles(staff != null && staff.getAdditionalFiles() != null
                ? new ArrayList<>(staff.getAdditionalFiles())
                : new ArrayList<>());
    }

    /* ══════════════════════════════════════════════════════════════
     * Prefill
     * ══════════════════════════════════════════════════════════════ */

    private void prefill() {
        codeField.setValue(nvl(original.getCode()));
        firstNameField.setValue(nvl(original.getFirstName()));
        lastNameField.setValue(nvl(original.getLastName()));
        emailField.setValue(nvl(original.getEmail()));
        phoneField.setValue(nvl(original.getPhone()));
        statusCombo.setValue(original.getStatus());

        specializationField.setValue(nvl(original.getSpecialization()));
        if (original.getHireDate() != null) {
            hireDatePicker.setValue(original.getHireDate().toLocalDate());
        }
        qualificationsField.setValue(joinStringList(original.getQualifications()));
        if (original.getStaffRef() != null) {
            staffNotesArea.setValue(nvl(original.getStaffRef().getNotes()));
        }

    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private static String joinStringList(List<String> list) {
        return list == null ? "" : String.join(", ", list);
    }

    private VerticalLayout sectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle()
                .set("padding", "16px")
                .set("border-radius", "12px")
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "10px");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.getStyle().set("color", "var(--lumo-primary-color)");

        Span title = new Span(ic, new Span(" " + titleText));
        title.getStyle()
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("display", "inline-flex")
                .set("align-items", "center");

        wrap.add(title);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank()
                || lastNameField.getValue().isBlank()
                || emailField.getValue().isBlank()
                || statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setCode(codeField.getValue());
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setStatus(statusCombo.getValue());

            original.setSpecialization(specializationField.getValue());
            LocalDate hireLocal = hireDatePicker.getValue();
            original.setHireDate(hireLocal != null
                    ? hireLocal.atStartOfDay() : null);
            original.setQualifications(csv(qualificationsField.getValue()));

            if (original.getStaffRef() != null) {
                original.getStaffRef().setNotes(staffNotesArea.getValue());
            }

            ResponseEntity<TeacherDto> updateResponse =
                    service.update(original.getId(), original);
            if (!updateResponse.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("teacher.dialog.update.error",
                        "HTTP " + updateResponse.getStatusCode()));
                return false;
            }

            int failures = 0;

            /* ---- File operations — only when a staff is linked ---- */
            if (linkedStaffId == null) {
                append(I18n.t("teacher.dialog.update.success"));
                return true;
            }

            /* 1. Image */
            if (selectedImageFile != null) {
                try {
                    ResponseEntity<StaffDto> imgResp =
                            staffService.uploadImage(linkedStaffId, selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("teacher.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for staff {}", linkedStaffId, ex);
                    append(I18n.t("teacher.image.upload.error", ex.getMessage()));
                }
            }

            /* 2. Single primary document — delete then optionally replace */
            if (singleFileManager.isMarkedForDeletion()
                    && singleFileManager.getPendingFile() == null) {
                try {
                    staffService.deleteFile(linkedStaffId);
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file delete failed for staff {}", linkedStaffId, ex);
                    append(I18n.t("teacher.file.delete.error", ex.getMessage()));
                }
            }
            if (singleFileManager.getPendingFile() != null) {
                try {
                    ResponseEntity<StaffDto> fileResp =
                            staffService.uploadFile(linkedStaffId,
                                    singleFileManager.getPendingFile().toMultipartFile());
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("teacher.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for staff {}", linkedStaffId, ex);
                    append(I18n.t("teacher.file.upload.error", ex.getMessage()));
                }
            }

            /* 3. Multi files (staged) */
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<StaffLinkedFileDto>> upResp =
                            staffService.uploadAdditionalFile(
                                    linkedStaffId, pending.toMultipartFile());
                    if (!upResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("teacher.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for staff {}", linkedStaffId, ex);
                    append(I18n.t("teacher.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failures == 0) {
                append(I18n.t("teacher.dialog.update.success"));
            } else {
                append(I18n.t("teacher.dialog.update.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error updating teacher", e);
            append(I18n.t("teacher.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}