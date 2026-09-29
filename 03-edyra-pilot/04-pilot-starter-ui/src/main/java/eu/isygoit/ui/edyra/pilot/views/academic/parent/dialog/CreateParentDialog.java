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
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.ParentView;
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
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class CreateParentDialog extends BaseActionDialog {

    private final ParentView parentView;              // nullable
    private final ParentFacadeServiceApi service;
    private final Runnable onSuccess;
    private final Consumer<ParentDto> onCreated;      // nullable

    /* identity */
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
    private Upload singleFileUpload;
    private MultiFileMemoryBuffer singleFileBuffer;
    private MultipartFile selectedSingleFile;
    private Span singleFileNameSpan;
    private Icon singleFileIcon;
    private HorizontalLayout singleFileRow;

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
        setWidth("820px");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.getStyle().set("gap", "18px");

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
        section.getStyle()
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("background", "linear-gradient(135deg, var(--lumo-primary-color-5pct), var(--lumo-contrast-5pct))")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "20px");

        Div avatarWrap = new Div();
        avatarWrap.getStyle()
                .set("width", "96px")
                .set("height", "96px")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0")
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

        Span title = new Span(I18n.t("parent.field.profile.image"));
        title.getStyle().set("font-weight", "600").set("font-size", "15px");

        Span help = new Span(I18n.t("parent.field.profile.image.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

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

        titleField = new TextField(I18n.t("parent.field.title"));
        titleField.setPlaceholder("M., Mme, Dr");

        genderCombo = new ComboBox<>(I18n.t("parent.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("gender." + g.name()));

        firstNameField = new TextField(I18n.t("parent.field.first.name"));
        firstNameField.setRequired(true);
        firstNameField.setPlaceholder(I18n.t("parent.field.first.name.placeholder"));
        firstNameField.setClearButtonVisible(true);

        lastNameField = new TextField(I18n.t("parent.field.last.name"));
        lastNameField.setRequired(true);
        lastNameField.setPlaceholder(I18n.t("parent.field.last.name.placeholder"));
        lastNameField.setClearButtonVisible(true);

        birthDatePicker = new DatePicker(I18n.t("parent.field.birth.date"));
        birthDatePicker.setMax(LocalDate.now());

        nationalIdField = new TextField(I18n.t("parent.field.national.id"));
        nationalityField = new TextField(I18n.t("parent.field.nationality"));
        nationalityField.setPlaceholder("Tunisia");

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
        occupationField.setPlaceholder("Engineer, Teacher, …");

        employerField = new TextField(I18n.t("parent.field.employer"));
        employerField.setPlaceholder("Company / organisation");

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
        wrap.getStyle().set("gap", "18px");
        wrap.add(buildSingleFileSection(), buildMultiFileSection());
        return wrap;
    }

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("parent.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("parent.field.primary.document.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        singleFileIcon = LinkedFilesSupport.getFileIcon(null);
        singleFileIcon.addClassName("file-row__icon");

        singleFileNameSpan = new Span();
        singleFileNameSpan.addClassName("file-row__name");

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.addClassName("file-row__remove-pending");
        removeBtn.setTooltipText(I18n.t("files.remove.pending"));
        removeBtn.addClickListener(e -> {
            selectedSingleFile = null;
            singleFileRow.setVisible(false);
            singleFileUpload.clearFileList();
        });

        singleFileRow = new HorizontalLayout(singleFileIcon, singleFileNameSpan, removeBtn);
        singleFileRow.setAlignItems(FlexComponent.Alignment.CENTER);
        singleFileRow.setSpacing(true);
        singleFileRow.setWidthFull();
        singleFileRow.addClassName("file-row");
        singleFileRow.getStyle()
                .set("padding", "8px 12px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-success-color-10pct)")
                .set("border", "1px solid var(--lumo-success-color-50pct)");
        singleFileRow.setVisible(false);

        singleFileBuffer = new MultiFileMemoryBuffer();
        singleFileUpload = new Upload(singleFileBuffer);
        singleFileUpload.setWidthFull();
        singleFileUpload.setMaxFiles(1);
        singleFileUpload.setAutoUpload(true);
        singleFileUpload.setMaxFileSize(20 * 1024 * 1024);
        singleFileUpload.setDropLabel(new Span(I18n.t("parent.upload.drop.single")));
        singleFileUpload.setAcceptedFileTypes(
                "application/pdf", "image/*",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        singleFileUpload.addClassName("files-section__upload");
        singleFileUpload.addClassName("upload-dragger");
        singleFileUpload.addClassName("hide-upload-file-list");

        singleFileUpload.addSucceededListener(event -> {
            try {
                byte[] content = singleFileBuffer.getInputStream(event.getFileName()).readAllBytes();
                selectedSingleFile = new LinkedFilesSupport.ByteArrayMultipartFile(
                        event.getFileName(), event.getFileName(),
                        event.getMIMEType(), content);
                singleFileNameSpan.setText(event.getFileName());
                updateSingleFileIcon(event.getMIMEType());
                singleFileRow.setVisible(true);
                singleFileUpload.clearFileList();
            } catch (Exception ex) {
                log.error("Failed to stage single file", ex);
            }
        });

        wrap.add(singleFileRow, singleFileUpload);
        return wrap;
    }

    private void updateSingleFileIcon(String mimeType) {
        singleFileRow.remove(singleFileIcon);
        singleFileIcon = LinkedFilesSupport.getFileIcon(mimeType);
        singleFileIcon.addClassName("file-row__icon");
        singleFileRow.addComponentAtIndex(0, singleFileIcon);
    }

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("parent.field.additional.files"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("parent.field.additional.files.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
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
            if (selectedSingleFile != null) {
                try {
                    ResponseEntity<ParentDto> fileResp =
                            service.uploadFile(createdId, selectedSingleFile);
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