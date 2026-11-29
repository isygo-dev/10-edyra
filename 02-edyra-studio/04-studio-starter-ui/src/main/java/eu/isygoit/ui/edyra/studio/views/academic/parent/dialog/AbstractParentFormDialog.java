package eu.isygoit.ui.edyra.studio.views.academic.parent.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.studio.views.academic.parent.ParentView;
import eu.isygoit.ui.edyra.studio.views.academic.student.dialog.ParentAnnexTables;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the parent create/update dialogs: every {@link ParentDto}
 * field is edited here once, in four tabs (identity, contact, professional &amp;
 * access, files). {@code id} is never shown and {@code code} is always
 * read-only. Subclasses only decide how the DTO is persisted.
 *
 * <p>The host {@code parentView} may be {@code null} (dialog opened from another
 * dialog, e.g. the student parents editor): loading is then not reported.
 *
 * <p>The profile photo is <b>downloaded</b> through the
 * {@link #downloadProfileImage(Long)} hook (implemented by the update dialog
 * using the matching image service) rather than read from the DTO's static
 * {@code imagePath}; the path is only used as a fallback.
 *
 * <p>Linked-file categories are backed by the annex table
 * {@value ParentAnnexTables#PARENT_FILE_CATEGORY} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 *
 * <p>Civility ({@code CIVILITY}, shared with the student form), occupation ({@value ParentAnnexTables#PROFESSION}) and
 * employer ({@value ParentAnnexTables#EMPLOYER}) are annex-backed {@link AnnexPickers}: a new value is added to the annex only
 * after Enter + confirmation.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractParentFormDialog extends AbstractEditionDialog {

    final ParentFacadeServiceApi service;
    private final ParentView parentView; // nullable
    private final String messagePrefix;

    /* identity */
    Checkbox activeCheckbox;
    ComboBox<String> titleCombo;
    TextField firstNameField;
    TextField lastNameField;
    ComboBox<IEnumGender.Types> genderCombo;
    DatePicker birthDatePicker;
    TextField nationalIdField;
    TextField nationalityField;

    /* contact */
    EmailField emailField;
    PhoneField phoneField;
    PhoneField phoneAltField;
    TextField addressField;
    TextField cityField;
    TextField postalCodeField;
    TextField countryField;

    /* professional & access */
    ComboBox<String> occupationCombo;
    ComboBox<String> employerCombo;
    ComboBox<IEnumLanguage.Types> preferredLanguageCombo;
    TextField accountCodeField;
    Checkbox receiveEmailNotifications;
    Checkbox receiveSmsNotifications;
    Checkbox receivePushNotifications;

    /* files */
    ProfilePhotoSection photoSection;
    OneFilesManager singleFileManager;
    AdditionalFilesManager<ParentLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractParentFormDialog(String title,
                             Runnable onSuccess,
                             String messagePrefix,
                             ParentView parentView,
                             ParentFacadeServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static TextField requiredText(String labelKey, String placeholderKey) {
        TextField field = new TextField(I18n.t(labelKey));
        field.setRequired(true);
        field.setPlaceholder(I18n.t(placeholderKey));
        field.setClearButtonVisible(true);
        return field;
    }

    private static String toImageDataUri(byte[] bytes) {
        return "data:" + detectImageMime(bytes) + ";base64,"
                + Base64.getEncoder().encodeToString(bytes);
    }

    /**
     * Best-effort sniff of the image MIME type; defaults to JPEG.
     */
    private static String detectImageMime(byte[] b) {
        if (b.length >= 4) {
            if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
            if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return "image/gif";
        }
        return "image/jpeg";
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    /**
     * I18n key of the "upload / change photo" button.
     */
    abstract String photoButtonKey();

    /**
     * I18n key of the drop label of the primary document upload.
     */
    abstract String singleFileDropKey();

    /**
     * The DTO that receives the form values on save.
     */
    abstract ParentDto target();

    /**
     * Persists the DTO; returns the stored parent id, or null after appending an error.
     */
    abstract Long persist(ParentDto dto);

    /**
     * Lets the subclass add download support to the primary document upload.
     */
    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager;
    }

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<ParentLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<ParentLinkedFileDto> manager) {
        return manager;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Called with the server response after the photo has been uploaded.
     */
    void onImageUploaded(ParentDto stored) {
    }

    /**
     * Called with the server response after the primary document has been uploaded.
     */
    void onFileUploaded(ParentDto stored) {
    }

    /**
     * Called once the parent and its attachments have been processed, before the success message.
     */
    void afterSave() {
    }

    /**
     * Hook for subclasses that want to <em>download</em> the profile image
     * rather than rely on the DTO's static {@code imagePath}. Default returns
     * {@code null}.
     *
     * <p>Called from {@link #fillFrom(ParentDto)} on the UI thread, so
     * implementations may perform blocking I/O (e.g. a Feign call). Returning
     * {@code null} (or an empty array) makes {@link #fillFrom} fall back to
     * {@link ParentDto#getImagePath()}.
     *
     * @param id the parent id (never {@code null} when this method is invoked)
     * @return raw image bytes, or {@code null}/empty to fall back to the
     * static path
     */
    protected byte[] downloadProfileImage(Long id) {
        return null;
    }

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        photoSection = new ProfilePhotoSection(
                I18n.t("parent.field.profile.image"),
                I18n.t("parent.field.profile.image.help"),
                I18n.t(photoButtonKey()),
                I18n.t("parent.field.image.remove"));

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(photoSection, buildTabs());
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("parent.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("parent.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("parent.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("parent.tab.files")), buildFilesTab());
        return tabs;
    }

    private Component buildIdentityTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("parent.dialog.details.section.identity"), VaadinIcon.USER_CARD);
        FormLayout form = StudioDialogLayout.responsiveForm();


        activeCheckbox = new Checkbox(I18n.t("parent.status.enabled"));

        titleCombo = AnnexPickers.picker("parent.field.title", "parent.field.title.placeholder", ParentAnnexTables.PRENT_CIVILITY);

        genderCombo = new ComboBox<>(I18n.t("parent.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("student.gender." + g.name()));

        firstNameField = requiredText("parent.field.first.name", "parent.field.first.name.placeholder");
        lastNameField = requiredText("parent.field.last.name", "parent.field.last.name.placeholder");

        birthDatePicker = new DatePicker(I18n.t("parent.field.birth.date"));
        MaskedDatePicker.applyMask(birthDatePicker);
        birthDatePicker.setMax(LocalDate.now());

        nationalIdField = new TextField(I18n.t("parent.field.national.id"));

        nationalityField = new TextField(I18n.t("parent.field.nationality"));
        nationalityField.setPlaceholder(I18n.t("parent.field.nationality.placeholder"));

        form.add(activeCheckbox);
        form.add(titleCombo, genderCombo);
        form.add(firstNameField, lastNameField);
        form.add(birthDatePicker, nationalIdField);
        form.add(nationalityField, 2);

        section.add(form);
        return section;
    }

    private Component buildContactTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("parent.dialog.details.section.contact"), VaadinIcon.PHONE);
        FormLayout form = StudioDialogLayout.responsiveForm();

        emailField = new EmailField(I18n.t("parent.field.email"));
        emailField.setRequired(true);
        emailField.setPlaceholder(I18n.t("parent.field.email.placeholder"));

        phoneField = new PhoneField(I18n.t("parent.field.phone"));
        phoneField.setPlaceholder(I18n.t("parent.field.phone.placeholder"));

        phoneAltField = new PhoneField(I18n.t("parent.field.phone.alt"));
        phoneAltField.setPlaceholder(I18n.t("parent.field.phone.placeholder"));

        addressField = new TextField(I18n.t("parent.field.address"));
        cityField = new TextField(I18n.t("parent.field.city"));
        postalCodeField = new TextField(I18n.t("parent.field.postal.code"));
        countryField = new TextField(I18n.t("parent.field.country"));

        form.add(emailField, phoneField);
        form.add(phoneAltField, 2);
        form.add(addressField, 2);
        form.add(cityField, postalCodeField);
        form.add(countryField, 2);

        section.add(form);
        return section;
    }

    private Component buildProfessionalTab() {
        VerticalLayout tab = StudioDialogLayout.stack();

        VerticalLayout professional = StudioDialogLayout.section(
                I18n.t("parent.dialog.details.section.professional"), VaadinIcon.BRIEFCASE);
        FormLayout form = StudioDialogLayout.responsiveForm();

        occupationCombo = AnnexPickers.picker("parent.field.occupation", "parent.field.occupation.placeholder",
                ParentAnnexTables.PROFESSION);
        employerCombo = AnnexPickers.picker("parent.field.employer", "parent.field.employer.placeholder",
                ParentAnnexTables.EMPLOYER);

        preferredLanguageCombo = new ComboBox<>(I18n.t("parent.field.preferred.language"));
        preferredLanguageCombo.setItems(IEnumLanguage.Types.values());
        preferredLanguageCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        accountCodeField = new TextField(I18n.t("parent.field.account.code"));
        accountCodeField.setPlaceholder(I18n.t("parent.field.account.code.placeholder"));
        accountCodeField.setHelperText(I18n.t("parent.field.account.code.help"));

        form.add(occupationCombo, employerCombo);
        form.add(preferredLanguageCombo, accountCodeField);
        professional.add(form);

        VerticalLayout notifications = StudioDialogLayout.section(
                I18n.t("parent.dialog.details.section.notifications"), VaadinIcon.BELL);
        FormLayout notifyForm = StudioDialogLayout.responsiveForm();

        receiveEmailNotifications = new Checkbox(I18n.t("parent.field.notify.email"));
        receiveSmsNotifications = new Checkbox(I18n.t("parent.field.notify.sms"));
        receivePushNotifications = new Checkbox(I18n.t("parent.field.notify.push"));

        notifyForm.add(receiveEmailNotifications, receiveSmsNotifications);
        notifyForm.add(receivePushNotifications, 2);
        notifications.add(notifyForm);

        tab.add(professional, notifications);
        return tab;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    private Component buildFilesTab() {
        VerticalLayout tab = StudioDialogLayout.stack();
        tab.add(buildSingleFileSection(), buildMultiFileSection());
        return tab;
    }

    private Component buildSingleFileSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("parent.field.primary.document"), VaadinIcon.FILE_TEXT_O);

        singleFileManager = customizeSingleFile(OneFilesManager.create()
                .dropLabel(I18n.t(singleFileDropKey()))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(StudioDialogLayout.help(I18n.t("parent.field.primary.document.help")), singleFileManager);
        return section;
    }

    private Component buildMultiFileSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("parent.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeMultiFile(AdditionalFilesManager.<ParentLinkedFileDto>empty()
                .dropLabel(I18n.t("parent.upload.drop.multi"))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(StudioDialogLayout.help(I18n.t("parent.field.additional.files.help")), additionalFilesManager);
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
                log.warn("AnnexServiceApi unavailable; parent file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value ParentAnnexTables#PARENT_FILE_CATEGORY}.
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
                    ParentAnnexTables.PARENT_FILE_CATEGORY,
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
     * Save
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills every field from the DTO (update flow).
     */
    final void fillFrom(ParentDto dto) {
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()));
        AnnexPickers.select(titleCombo, dto.getTitle());
        firstNameField.setValue(nvl(dto.getFirstName()));
        lastNameField.setValue(nvl(dto.getLastName()));
        genderCombo.setValue(dto.getGender());
        birthDatePicker.setValue(dto.getBirthDate());
        nationalIdField.setValue(nvl(dto.getNationalId()));
        nationalityField.setValue(nvl(dto.getNationality()));

        emailField.setValue(nvl(dto.getEmail()));
        phoneField.setValue(nvl(dto.getPhone()));
        phoneAltField.setValue(nvl(dto.getPhoneAlt()));
        addressField.setValue(nvl(dto.getAddress()));
        cityField.setValue(nvl(dto.getCity()));
        postalCodeField.setValue(nvl(dto.getPostalCode()));
        countryField.setValue(nvl(dto.getCountry()));

        AnnexPickers.select(occupationCombo, dto.getOccupation());
        AnnexPickers.select(employerCombo, dto.getEmployer());
        preferredLanguageCombo.setValue(dto.getPreferredLanguage());
        accountCodeField.setValue(nvl(dto.getAccountCode()));
        receiveEmailNotifications.setValue(Boolean.TRUE.equals(dto.getReceiveEmailNotifications()));
        receiveSmsNotifications.setValue(Boolean.TRUE.equals(dto.getReceiveSmsNotifications()));
        receivePushNotifications.setValue(Boolean.TRUE.equals(dto.getReceivePushNotifications()));

        applyExistingPhoto(dto);
    }

    /**
     * Copies every field into the DTO. {@code id} and {@code code} are left untouched.
     */
    private void applyTo(ParentDto dto) {
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
        dto.setTitle(titleCombo.getValue());
        dto.setFirstName(firstNameField.getValue().trim());
        dto.setLastName(lastNameField.getValue().trim());
        dto.setGender(genderCombo.getValue());
        dto.setBirthDate(birthDatePicker.getValue());
        dto.setNationalId(nationalIdField.getValue());
        dto.setNationality(nationalityField.getValue());

        dto.setEmail(emailField.getValue().trim());
        dto.setPhone(phoneField.getValue());
        dto.setPhoneAlt(phoneAltField.getValue());
        dto.setAddress(addressField.getValue());
        dto.setCity(cityField.getValue());
        dto.setPostalCode(postalCodeField.getValue());
        dto.setCountry(countryField.getValue());

        dto.setOccupation(occupationCombo.getValue());
        dto.setEmployer(employerCombo.getValue());
        dto.setPreferredLanguage(preferredLanguageCombo.getValue());
        dto.setAccountCode(accountCodeField.getValue());
        dto.setReceiveEmailNotifications(receiveEmailNotifications.getValue());
        dto.setReceiveSmsNotifications(receiveSmsNotifications.getValue());
        dto.setReceivePushNotifications(receivePushNotifications.getValue());

        dto.setFileCategory(singleFileManager.getFileCategory());
    }

    private boolean isValid() {
        if (firstNameField.getValue().isBlank()) {
            append(I18n.t("parent.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue().isBlank()) {
            append(I18n.t("parent.error.last.name.required"));
            return false;
        }
        if (emailField.getValue().isBlank()) {
            append(I18n.t("parent.error.email.required"));
            return false;
        }
        if (CommonValidators.email("Invalid email address")
                .apply(emailField.getValue(), null).isError()) {
            append("Invalid email address");
            return false;
        }
        if (!phoneField.getValue().isBlank()
                && CommonValidators.phone("Invalid phone number")
                .apply(phoneField.getValue(), null).isError()) {
            append("Invalid phone number");
            return false;
        }
        if (!phoneAltField.getValue().isBlank()
                && CommonValidators.phone("Invalid phone number")
                .apply(phoneAltField.getValue(), null).isError()) {
            append("Invalid phone number");
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Photo resolution
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Null-safe wrapper around the host view's loading indicator.
     */
    private void setLoading(boolean show) {
        if (parentView != null) {
            parentView.showLoading(show);
        }
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        setLoading(true);
        try {
            ParentDto dto = target();
            applyTo(dto);

            Long parentId = persist(dto);
            if (parentId == null) {
                return false;
            }

            int failures = uploadAttachments(parentId);
            afterSave();
            if (failures == 0) {
                append(I18n.t(messagePrefix + ".success"));
            } else {
                append(I18n.t(messagePrefix + ".success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error saving parent", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            setLoading(false);
        }
    }

    /**
     * Uploads photo, primary document and attachments; returns the number of failures.
     */
    private int uploadAttachments(Long parentId) {
        int failures = 0;

        if (photoSection.getSelectedFile() != null) {
            try {
                ResponseEntity<ParentDto> response =
                        service.uploadImage(parentId, photoSection.getSelectedFile());
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("parent.image.upload.error", "HTTP " + response.getStatusCode()));
                } else if (response.getBody() != null) {
                    onImageUploaded(response.getBody());
                }
            } catch (Exception ex) {
                failures++;
                log.error("Image upload failed for parent {}", parentId, ex);
                append(I18n.t("parent.image.upload.error", ex.getMessage()));
            }
        }

        if (singleFileManager.isMarkedForDeletion() && singleFileManager.getPendingFile() == null) {
            try {
                service.deleteFile(parentId);
            } catch (Exception ex) {
                failures++;
                log.error("Single file delete failed for parent {}", parentId, ex);
                append(I18n.t("parent.file.delete.error", ex.getMessage()));
            }
        }
        if (singleFileManager.getPendingFile() != null) {
            try {
                ResponseEntity<ParentDto> response = service.uploadFile(
                        parentId, singleFileManager.getPendingFile().toMultipartFile());
                singleFileManager.getPendingFile().storeSingleCategory(cat -> service.updateFileCategory(parentId, cat));
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("parent.file.upload.error", "HTTP " + response.getStatusCode()));
                } else if (response.getBody() != null) {
                    onFileUploaded(response.getBody());
                }
            } catch (Exception ex) {
                failures++;
                log.error("Single file upload failed for parent {}", parentId, ex);
                append(I18n.t("parent.file.upload.error", ex.getMessage()));
            }
        }

        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<ParentLinkedFileDto>> response =
                        service.uploadAdditionalFile(parentId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(parentId, fid, cat));
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("parent.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Multi-file upload failed for parent {}", parentId, ex);
                append(I18n.t("parent.upload.error", ex.getMessage()));
            }
        }
        additionalFilesManager.clearPendingFiles();
        return failures;
    }

    /**
     * Shows the existing profile photo by preferring freshly-downloaded bytes
     * (via {@link #downloadProfileImage(Long)}) and falling back to the DTO's
     * static {@link ParentDto#getImagePath()} when the download yields
     * nothing.
     */
    private void applyExistingPhoto(ParentDto dto) {
        String avatar = resolveAvatar(dto);
        if (avatar != null && !avatar.isBlank()) {
            photoSection.showExisting(avatar);
        }
    }

    private String resolveAvatar(ParentDto dto) {
        if (dto == null) return null;
        if (dto.getId() != null) {
            try {
                byte[] bytes = downloadProfileImage(dto.getId());
                if (bytes != null && bytes.length > 0) {
                    return toImageDataUri(bytes);
                }
            } catch (Exception e) {
                log.warn("Failed to download avatar for parent {}", dto.getId(), e);
            }
        }
        return dto.getImagePath();
    }
}