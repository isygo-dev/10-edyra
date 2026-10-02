package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Anchor;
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
import com.vaadin.flow.server.StreamResource;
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
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.ParentView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link ParentDto}.
 *
 * <p>Same layout as {@link CreateParentDialog}: profile photo hero + tabs.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateParentDialog extends BaseActionDialog {

    private final ParentView parentView;
    private final ParentFacadeServiceApi service;
    private final ParentDto original;
    private final Runnable onSuccess;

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
    private boolean singleFileMarkedForDeletion = false;
    private VerticalLayout singleFileExistingRow;
    private Span singleFileNameSpan;
    private Icon singleFileIcon;
    private HorizontalLayout singleFileRow;

    /* multi file */
    private AdditionalFilesManager<ParentLinkedFileDto> filesManager;
    private OneFilesManager singleFileManager;

    public UpdateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              ParentDto original,
                              Runnable onSuccess) {
        super(I18n.t("parent.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("parent.dialog.update.button"));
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

        prefillData();
        loadExistingFiles();
    }

    /* ==================================================================
     * Profile photo
     * ================================================================== */

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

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

        Button uploadImageButton = new Button(I18n.t("parent.field.change.image"),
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

        if (original.getImagePath() != null && !original.getImagePath().isBlank()) {
            try {
                imageThumbnail.setSrc(original.getImagePath());
                imageThumbnail.setVisible(true);
                avatarPlaceholderIcon.setVisible(false);
                removeImageButton.setVisible(true);
            } catch (Exception ex) {
                log.warn("Failed to render existing image for parent {}", original.getId(), ex);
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
        new ImageCropperDialog(cropped -> {
            if (cropped != null) {
                selectedImageFile = cropped;
                updateImageThumbnail(cropped);
            }
        }).open();
    }

    /* ==================================================================
     * Tabs
     * ================================================================== */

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
        genderCombo = new ComboBox<>(I18n.t("parent.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("gender." + g.name()));
        firstNameField = new TextField(I18n.t("parent.field.first.name"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("parent.field.last.name"));
        lastNameField.setRequired(true);
        birthDatePicker = new DatePicker(I18n.t("parent.field.birth.date"));
        nationalIdField = new TextField(I18n.t("parent.field.national.id"));
        nationalityField = new TextField(I18n.t("parent.field.nationality"));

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
        phoneField = new TextField(I18n.t("parent.field.phone"));
        phoneAltField = new TextField(I18n.t("parent.field.phone.alt"));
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
        employerField = new TextField(I18n.t("parent.field.employer"));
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

    /* ── Files tab ────────────────────────────────────────────────── */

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

        singleFileExistingRow = new VerticalLayout();
        singleFileExistingRow.setPadding(false);
        singleFileExistingRow.setSpacing(false);
        singleFileExistingRow.setWidthFull();
        singleFileExistingRow.setVisible(false);

        singleFileIcon = LinkedFilesSupport.getFileIcon(null);
        singleFileIcon.addClassName("file-row__icon");

        singleFileNameSpan = new Span();
        singleFileNameSpan.addClassName("file-row__name");

        Button removePendingBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removePendingBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removePendingBtn.addClassName("file-row__remove-pending");
        removePendingBtn.setTooltipText(I18n.t("files.remove.pending"));
        removePendingBtn.addClickListener(e -> {
            selectedSingleFile = null;
            singleFileRow.setVisible(false);
            singleFileUpload.clearFileList();
        });

        singleFileRow = new HorizontalLayout(singleFileIcon, singleFileNameSpan, removePendingBtn);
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
        singleFileUpload.setDropLabel(new Span(I18n.t("parent.upload.drop.single.replace")));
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

        singleFileManager = OneFilesManager.create()
                .dropLabel(I18n.t("parent.upload.drop.single.replace"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) -> service.downloadFile(original.getId(), null))
                .build();
        if (original.getOriginalFileName() != null && !original.getOriginalFileName().isBlank()) {
            singleFileManager.setFile(original.getOriginalFileName(), original.getType(), original.getId());
        }
        wrap.remove(singleFileExistingRow, singleFileRow, singleFileUpload);
        wrap.add(singleFileManager);
        return wrap;
    }

    private void updateSingleFileIcon(String mimeType) {
        singleFileRow.remove(singleFileIcon);
        singleFileIcon = LinkedFilesSupport.getFileIcon(mimeType);
        singleFileIcon.addClassName("file-row__icon");
        singleFileRow.addComponentAtIndex(0, singleFileIcon);
    }

    private void renderExistingSingleFile() {
        singleFileExistingRow.removeAll();
        if (singleFileMarkedForDeletion) {
            singleFileExistingRow.setVisible(false);
            return;
        }
        String name = original.getOriginalFileName();
        if (name == null || name.isBlank()) {
            singleFileExistingRow.setVisible(false);
            return;
        }

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "8px 12px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-20pct)");

        Icon icon = LinkedFilesSupport.getFileIcon(original.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Anchor download = new Anchor(buildDownloadResource(), "");
        download.add(VaadinIcon.DOWNLOAD.create());
        download.setTarget("_blank");
        download.addClassName("file-row__download");
        download.getElement().setAttribute("title", I18n.t("files.download.tooltip"));

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
        deleteBtn.setTooltipText(I18n.t("files.delete.tooltip"));
        deleteBtn.addClickListener(e -> {
            singleFileMarkedForDeletion = true;
            renderExistingSingleFile();
        });

        row.add(icon, fileName, download, deleteBtn);
        row.expand(fileName);
        singleFileExistingRow.add(row);
        singleFileExistingRow.setVisible(true);
    }

    private StreamResource buildDownloadResource() {
        String name = original.getOriginalFileName() != null ? original.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            try {
                ResponseEntity<Resource> resp = service.downloadFile(original.getId(), null);
                if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                    return resp.getBody().getInputStream();
                }
            } catch (Exception ex) {
                log.error("Failed to open stream for parent file {}", original.getId(), ex);
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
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
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            service.deleteAdditionalFile(original.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles)
                .build();

        wrap.add(filesManager);
        return wrap;
    }

    private void loadExistingFiles() {
        ParentDto source = original;
        boolean needsReload = original != null
                && original.getId() != null
                && (original.getAdditionalFiles() == null
                || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full parent {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }

    /* ==================================================================
     * Prefill
     * ================================================================== */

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

    private void prefillData() {
        titleField.setValue(nvl(original.getTitle()));
        firstNameField.setValue(nvl(original.getFirstName()));
        lastNameField.setValue(nvl(original.getLastName()));
        genderCombo.setValue(original.getGender());
        birthDatePicker.setValue(original.getBirthDate());
        nationalIdField.setValue(nvl(original.getNationalId()));
        nationalityField.setValue(nvl(original.getNationality()));

        emailField.setValue(nvl(original.getEmail()));
        phoneField.setValue(nvl(original.getPhone()));
        phoneAltField.setValue(nvl(original.getPhoneAlt()));
        addressField.setValue(nvl(original.getAddress()));
        cityField.setValue(nvl(original.getCity()));
        postalCodeField.setValue(nvl(original.getPostalCode()));
        countryField.setValue(nvl(original.getCountry()));

        occupationField.setValue(nvl(original.getOccupation()));
        employerField.setValue(nvl(original.getEmployer()));
        accountCodeField.setValue(nvl(original.getAccountCode()));
        preferredLanguageCombo.setValue(original.getPreferredLanguage());
        receiveEmailNotifications.setValue(Boolean.TRUE.equals(original.getReceiveEmailNotifications()));
        receiveSmsNotifications.setValue(Boolean.TRUE.equals(original.getReceiveSmsNotifications()));
        receivePushNotifications.setValue(Boolean.TRUE.equals(original.getReceivePushNotifications()));

        renderExistingSingleFile();
    }

    /* ==================================================================
     * Save
     * ================================================================== */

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

        parentView.showLoading(true);
        try {
            original.setTitle(titleField.getValue());
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setGender(genderCombo.getValue());
            original.setBirthDate(birthDatePicker.getValue());
            original.setNationalId(nationalIdField.getValue());
            original.setNationality(nationalityField.getValue());

            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setPhoneAlt(phoneAltField.getValue());
            original.setAddress(addressField.getValue());
            original.setCity(cityField.getValue());
            original.setPostalCode(postalCodeField.getValue());
            original.setCountry(countryField.getValue());

            original.setOccupation(occupationField.getValue());
            original.setEmployer(employerField.getValue());
            original.setAccountCode(accountCodeField.getValue());
            original.setPreferredLanguage(preferredLanguageCombo.getValue());
            original.setReceiveEmailNotifications(receiveEmailNotifications.getValue());
            original.setReceiveSmsNotifications(receiveSmsNotifications.getValue());
            original.setReceivePushNotifications(receivePushNotifications.getValue());

            ResponseEntity<ParentDto> updateResponse = service.update(original.getId(), original);
            if (!updateResponse.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("parent.dialog.update.error",
                        "HTTP " + updateResponse.getStatusCode()));
                return false;
            }

            int failures = 0;

            /* 1. Image */
            if (selectedImageFile != null) {
                try {
                    ResponseEntity<ParentDto> imgResp =
                            service.uploadImage(original.getId(), selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("parent.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for parent {}", original.getId(), ex);
                    append(I18n.t("parent.image.upload.error", ex.getMessage()));
                }
            }

            /* 2. Single file */
            if (singleFileManager.isMarkedForDeletion()
                    && singleFileManager.getPendingFile() == null) {
                try {
                    service.deleteFile(original.getId());
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file delete failed for parent {}", original.getId(), ex);
                    append(I18n.t("parent.file.delete.error", ex.getMessage()));
                }
            }
            if (singleFileManager.getPendingFile() != null) {
                try {
                    ResponseEntity<ParentDto> fileResp =
                            service.uploadFile(original.getId(),
                                    singleFileManager.getPendingFile().toMultipartFile());
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("parent.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for parent {}", original.getId(), ex);
                    append(I18n.t("parent.file.upload.error", ex.getMessage()));
                }
            }

            /* 3. Multi files (staged) */
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<ParentLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (!upResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("parent.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for parent {}", original.getId(), ex);
                    append(I18n.t("parent.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failures == 0) {
                append(I18n.t("parent.dialog.update.success"));
            } else {
                append(I18n.t("parent.dialog.update.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error updating parent", e);
            append(I18n.t("parent.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}