package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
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
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.ParentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Create dialog for {@link ParentDto}.
 *
 * <p>Two entry points:
 * <ul>
 *   <li>from {@link ParentView} — {@code parentView} is non-null; loading is
 *       driven by the view.</li>
 *   <li>from inside another dialog (e.g. the student parents editor) —
 *       {@code parentView == null}, and the caller supplies an
 *       {@code onCreated} consumer to receive the freshly-created
 *       {@link ParentDto}.</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class CreateParentDialog extends PilotActionDialog {

    private final ParentView parentView;              // nullable
    private final ParentFacadeServiceApi service;
    private final Runnable onSuccess;
    private final Consumer<ParentDto> onCreated;      // nullable

    /* identity */
    private TextField codeField;
    private Checkbox activeCheckbox;
    private TextField titleField;
    private TextField firstNameField;
    private TextField lastNameField;
    private ComboBox<IEnumGender.Types> genderCombo;
    private DatePicker birthDatePicker;
    private TextField nationalIdField;
    private TextField nationalityField;

    /* contact */
    private EmailField emailField;
    private TextField phoneField;
    private TextField phoneAltField;
    private TextField addressField;
    private TextField cityField;
    private TextField postalCodeField;
    private TextField countryField;

    /* professional & access */
    private TextField occupationField;
    private TextField employerField;
    private TextField accountCodeField;
    private ComboBox<IEnumLanguage.Types> preferredLanguageCombo;
    private Checkbox receiveEmailNotifications;
    private Checkbox receiveSmsNotifications;
    private Checkbox receivePushNotifications;

    /* image */
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button removeImageButton;

    /* single file */
    private OneFilesManager singleFileManager;

    /* multi file */
    private AdditionalFilesManager<ParentLinkedFileDto> filesManager;

    /* ── Constructors ──────────────────────────────────────────── */

    /**
     * Legacy entry point — from {@link ParentView}.
     */
    public CreateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              Runnable onSuccess) {
        this(parentView, service, onSuccess, null);
    }

    /**
     * Rich entry point — the {@code onCreated} consumer receives the freshly
     * created {@link ParentDto} after a successful save (and after staged
     * files have been flushed).
     */
    public CreateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              Runnable onSuccess,
                              Consumer<ParentDto> onCreated) {
        super(I18n.t("parent.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;
        this.onCreated = onCreated;

        setOkButtonText(I18n.t("parent.dialog.create.button"));
        setWidth("var(--dialog-width-standard, 820px)");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.addClassName("edyra-academic-parent-dialog-create-parent-dialog-root-a65a7e9");

        root.add(buildProfilePhotoSection(), buildTabs());
        add(root);
    }

    /**
     * Null-safe wrapper around the host view's loading indicator.
     */
    private void setLoading(boolean show) {
        if (parentView != null) {
            parentView.showLoading(show);
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile photo
     * ══════════════════════════════════════════════════════════════ */

    private Component buildProfilePhotoSection() {
        HorizontalLayout section = new HorizontalLayout();
        section.setWidthFull();
        section.setAlignItems(FlexComponent.Alignment.CENTER);
        section.setSpacing(true);
        section.addClassName("edyra-academic-parent-dialog-create-parent-dialog-section-aeb8375");

        Div avatarWrap = new Div();
        avatarWrap.addClassName("edyra-academic-parent-dialog-create-parent-dialog-avatar-wrap-fcc5251");

        avatarPlaceholderIcon = VaadinIcon.USER.create();
        avatarPlaceholderIcon.setSize("42px");
        avatarPlaceholderIcon.addClassName(

                "edyra-academic-parent-dialog-create-parent-dialog-avatar-placeholder-icon-1a38f4e");

        imageThumbnail = new Image();
        imageThumbnail.setWidth("100%");
        imageThumbnail.setHeight("100%");
        imageThumbnail.addClassName("edyra-academic-parent-dialog-create-parent-dialog-image-thumbnail-1e5126a");
        imageThumbnail.setVisible(false);

        avatarWrap.add(avatarPlaceholderIcon, imageThumbnail);

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("edyra-academic-parent-dialog-create-parent-dialog-info-abaad5e");
        info.setWidthFull();

        Span title = new Span(I18n.t("parent.field.profile.image"));
        title.addClassName("edyra-academic-parent-dialog-create-parent-dialog-title-dd5d684");

        Span help = new Span(I18n.t("parent.field.profile.image.help"));
        help.addClassName("edyra-academic-parent-dialog-create-parent-dialog-help-7964932");

        Button uploadImageButton = new Button(I18n.t("parent.field.upload.image"),
                e -> openCropperDialog());
        uploadImageButton.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        removeImageButton = new Button(I18n.t("parent.field.image.remove"),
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
        return section;
    }

    private void clearImage() {
        selectedImageFile = null;
        imageThumbnail.setVisible(false);
        avatarPlaceholderIcon.setVisible(true);
        removeImageButton.setVisible(false);
    }

    private void openCropperDialog() {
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
        tabs.add(new Tab(I18n.t("parent.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("parent.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("parent.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("parent.tab.files")), buildFilesTab());
        return tabs;
    }

    private FormLayout buildIdentityTab() {
        FormLayout form = twoCol();

        codeField = new TextField("Code");
        codeField.setReadOnly(true);
        codeField.setWidthFull();
        activeCheckbox = new Checkbox("Enabled");
        activeCheckbox.setValue(true);
        activeCheckbox.setWidthFull();

        titleField = new TextField(I18n.t("parent.field.title"));
        titleField.setPlaceholder(I18n.t("parent.field.title.placeholder"));
        titleField.setWidthFull();

        genderCombo = new ComboBox<>(I18n.t("parent.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("student.gender." + g.name()));
        genderCombo.setWidthFull();

        firstNameField = new TextField(I18n.t("parent.field.first.name"));
        firstNameField.setRequired(true);
        firstNameField.setRequiredIndicatorVisible(true);
        firstNameField.setPlaceholder(I18n.t("parent.field.first.name.placeholder"));
        firstNameField.setClearButtonVisible(true);
        firstNameField.setWidthFull();

        lastNameField = new TextField(I18n.t("parent.field.last.name"));
        lastNameField.setRequired(true);
        lastNameField.setRequiredIndicatorVisible(true);
        lastNameField.setPlaceholder(I18n.t("parent.field.last.name.placeholder"));
        lastNameField.setClearButtonVisible(true);
        lastNameField.setWidthFull();

        birthDatePicker = new DatePicker(I18n.t("parent.field.birth.date"));
        birthDatePicker.setMax(LocalDate.now());
        birthDatePicker.setWidthFull();

        nationalIdField = new TextField(I18n.t("parent.field.national.id"));
        nationalIdField.setWidthFull();
        nationalityField = new TextField(I18n.t("parent.field.nationality"));
        nationalityField.setPlaceholder(I18n.t("parent.field.nationality.placeholder"));
        nationalityField.setWidthFull();

        form.add(codeField, activeCheckbox);
        form.add(titleField, genderCombo);
        form.add(firstNameField, lastNameField);
        form.add(birthDatePicker, nationalIdField);
        form.add(nationalityField, 2);
        return form;
    }

    private FormLayout buildContactTab() {
        FormLayout form = twoCol();

        emailField = new EmailField(I18n.t("parent.field.email"));
        emailField.setRequired(true);
        emailField.setPlaceholder(I18n.t("parent.field.email.placeholder"));

        phoneField = new TextField(I18n.t("parent.field.phone"));
        phoneField.setPlaceholder(I18n.t("parent.field.phone.placeholder"));

        phoneAltField = new TextField(I18n.t("parent.field.phone.alt"));
        phoneAltField.setPlaceholder("+216 XX XXX XXX");

        addressField = new TextField(I18n.t("parent.field.address"));
        cityField = new TextField(I18n.t("parent.field.city"));
        postalCodeField = new TextField(I18n.t("parent.field.postal.code"));
        countryField = new TextField(I18n.t("parent.field.country"));

        form.add(emailField, phoneField);
        form.add(phoneAltField, 2);
        form.add(addressField, 2);
        form.add(cityField, postalCodeField);
        form.add(countryField, 2);
        return form;
    }

    private FormLayout buildProfessionalTab() {
        FormLayout form = twoCol();

        occupationField = new TextField(I18n.t("parent.field.occupation"));
        occupationField.setPlaceholder(I18n.t("parent.field.occupation.placeholder"));

        employerField = new TextField(I18n.t("parent.field.employer"));
        employerField.setPlaceholder(I18n.t("parent.field.employer.placeholder"));

        preferredLanguageCombo = new ComboBox<>(I18n.t("parent.field.preferred.language"));
        preferredLanguageCombo.setItems(IEnumLanguage.Types.values());
        preferredLanguageCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        accountCodeField = new TextField(I18n.t("parent.field.account.code"));
        accountCodeField.setHelperText(I18n.t("parent.field.account.code.help"));

        receiveEmailNotifications = new Checkbox(I18n.t("parent.field.notify.email"));
        receiveSmsNotifications = new Checkbox(I18n.t("parent.field.notify.sms"));
        receivePushNotifications = new Checkbox(I18n.t("parent.field.notify.push"));

        form.add(occupationField, employerField);
        form.add(preferredLanguageCombo, accountCodeField);
        form.add(receiveEmailNotifications, receiveSmsNotifications);
        form.add(receivePushNotifications, 2);
        return form;
    }

    private FormLayout twoCol() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));
        return form;
    }

    /* ══════════════════════════════════════════════════════════════
     * Files tab
     * ══════════════════════════════════════════════════════════════ */

    private Component buildFilesTab() {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.addClassName("edyra-academic-parent-dialog-create-parent-dialog-wrap-a65a7e9");
        wrap.add(buildSingleFileSection(), buildMultiFileSection());
        return wrap;
    }

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("parent.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("parent.field.primary.document.help"));
        help.addClassName("edyra-academic-parent-dialog-create-parent-dialog-help-7964932");
        wrap.add(help);

        singleFileManager = OneFilesManager.create()
                .dropLabel(I18n.t("parent.upload.drop.single"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .build();
        wrap.add(singleFileManager);
        return wrap;
    }

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("parent.field.additional.files"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("parent.field.additional.files.help"));
        help.addClassName("edyra-academic-parent-dialog-create-parent-dialog-help-7964932");
        wrap.add(help);

        filesManager = AdditionalFilesManager.<ParentLinkedFileDto>empty()
                .dropLabel(I18n.t("parent.upload.drop.multi"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .build();

        wrap.add(filesManager);
        return wrap;
    }

    private VerticalLayout sectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.addClassName("edyra-academic-parent-dialog-create-parent-dialog-wrap-cbe8902");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("edyra-academic-parent-dialog-create-parent-dialog-ic-c457bbe");

        Span title = new Span(ic, new Span(" " + titleText));
        title.addClassName("edyra-academic-parent-dialog-create-parent-dialog-title-59a595b");

        wrap.add(title);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected boolean onOk() {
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

        setLoading(true);
        try {
            ParentDto newParent = ParentDto.builder()
                    .status(activeCheckbox.getValue()
                            ? IEnumEnabledBinaryStatus.Types.ENABLED
                            : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .title(titleField.getValue())
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .gender(genderCombo.getValue())
                    .birthDate(birthDatePicker.getValue())
                    .nationalId(nationalIdField.getValue())
                    .nationality(nationalityField.getValue())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .phoneAlt(phoneAltField.getValue())
                    .address(addressField.getValue())
                    .city(cityField.getValue())
                    .postalCode(postalCodeField.getValue())
                    .country(countryField.getValue())
                    .occupation(occupationField.getValue())
                    .employer(employerField.getValue())
                    .accountCode(accountCodeField.getValue())
                    .preferredLanguage(preferredLanguageCombo.getValue())
                    .receiveEmailNotifications(receiveEmailNotifications.getValue())
                    .receiveSmsNotifications(receiveSmsNotifications.getValue())
                    .receivePushNotifications(receivePushNotifications.getValue())
                    .build();
            if (codeField.getValue() != null && !codeField.getValue().isBlank()) {
                newParent.setCode(codeField.getValue().trim());
            }

            ResponseEntity<ParentDto> createResponse = service.create(newParent);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("parent.dialog.create.error",
                        "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            ParentDto created = createResponse.getBody();
            Long createdId = created.getId();
            int failures = 0;

            /* 1. Image */
            if (selectedImageFile != null) {
                try {
                    ResponseEntity<ParentDto> imgResp =
                            service.uploadImage(createdId, selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("parent.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    } else if (imgResp.getBody() != null) {
                        created.setImagePath(imgResp.getBody().getImagePath());
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for parent {}", createdId, ex);
                    append(I18n.t("parent.image.upload.error", ex.getMessage()));
                }
            }

            /* 2. Single file */
            if (singleFileManager.getPendingFile() != null) {
                try {
                    ResponseEntity<ParentDto> fileResp =
                            service.uploadFile(createdId,
                                    singleFileManager.getPendingFile().toMultipartFile());
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("parent.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    } else if (fileResp.getBody() != null) {
                        created.setOriginalFileName(fileResp.getBody().getOriginalFileName());
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for parent {}", createdId, ex);
                    append(I18n.t("parent.file.upload.error", ex.getMessage()));
                }
            }

            /* 3. Multi files (staged) */
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<ParentLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (!upResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("parent.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for parent {}", createdId, ex);
                    append(I18n.t("parent.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            /* Notify the caller — used by the student parents editor */
            if (onCreated != null) {
                onCreated.accept(created);
            }

            if (failures == 0) {
                append(I18n.t("parent.dialog.create.success"));
            } else {
                append(I18n.t("parent.dialog.create.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error creating parent", e);
            append(I18n.t("parent.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            setLoading(false);
        }
    }
}