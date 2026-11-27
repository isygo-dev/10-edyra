package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the student create/update dialogs: every {@link StudentDto}
 * field is edited here once, in six tabs (identity, contact, academic, parents,
 * learning &amp; medical, files). {@code id} is never shown and {@code code}, the admission number,
 * the registration number and the enrollment date are read-only: the backend owns them. Subclasses only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 *
 * <p>The profile photo is <b>downloaded</b> through the
 * {@link #downloadProfileImage(Long)} hook (implemented by the update dialog
 * using the matching image service) rather than read from the DTO's static
 * {@code imagePath}; the path is only used as a fallback.
 *
 * <p>Blood type is chosen from the eight canonical ABO/Rh groups. Each value
 * is stored as its short code ({@code "A+"}, {@code "O-"}, …) and displayed
 * with a translated description; the following i18n keys are expected:
 * <pre>
 * student.blood.type.A_POS   = Groupe A positif
 * student.blood.type.A_NEG   = Groupe A négatif
 * student.blood.type.B_POS   = Groupe B positif
 * student.blood.type.B_NEG   = Groupe B négatif
 * student.blood.type.AB_POS  = Groupe AB positif
 * student.blood.type.AB_NEG  = Groupe AB négatif
 * student.blood.type.O_POS   = Groupe O positif
 * student.blood.type.O_NEG   = Groupe O négatif
 * </pre>
 *
 * <p>Linked-file categories are backed by the annex table
 * {@value #STUDENT_FILE_CATEGORY_TABLE} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 *
 * <p>The same annex mechanism feeds five identity/academic/medical fields (see {@link #annexPicker}):
 * civility ({@value #CIVILITY_TABLE}), student category ({@value #STUDENT_CATEGORY_TABLE}), previous school
 * ({@value #PREVIOUS_SCHOOL_TABLE}), previous class ({@value #PREVIOUS_CLASS_TABLE}) and allergies
 * ({@value #ALLERGY_TABLE}). Each stores the selected annex value as a plain string in the DTO.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractStudentFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the student file categories (primary document
     * and additional files).
     */
    private static final String STUDENT_FILE_CATEGORY_TABLE = "STUFILECAT";

    /** Annex tables behind the pickers of the identity, academic and medical tabs. */
    private static final String CIVILITY_TABLE = "CIVILITY";
    private static final String STUDENT_CATEGORY_TABLE = "STUCAT";
    private static final String PREVIOUS_SCHOOL_TABLE = "PREVSCHOOL";
    private static final String PREVIOUS_CLASS_TABLE = "PREVCLASS";
    private static final String ALLERGY_TABLE = "ALLERGY";

    /**
     * Canonical ABO/Rh blood types offered by the picker. The set is closed:
     * the backend is expected to only ever return one of these values (or
     * {@code null}).
     */
    private static final List<String> BLOOD_TYPES = List.of(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    final StudentView parentView;
    final StudentFacadeServiceApi service;
    /* schooling: the enrollments (and their payments) of the student, shown when editing */
    final Div enrollmentsSlot = new Div();
    private final ParentFacadeServiceApi parentService;
    private final SchoolLevelServiceApi levelService;
    private final SchoolClassServiceApi classService;
    private final String messagePrefix;
    /* identity */
    ComboBox<String> titleCombo;
    TextField firstNameField;
    TextField lastNameField;
    ComboBox<IEnumGender.Types> genderCombo;
    DatePicker birthDatePicker;
    TextField birthPlaceField;
    TextField nationalIdField;
    TextField nationalityField;
    /* contact */
    EmailField emailField;
    PhoneField phoneField;
    TextField addressField;
    TextField cityField;
    TextField postalCodeField;
    TextField countryField;
    /* academic */
    ComboBox<String> categoryCombo;
    /* assigned by the backend, read-only: see showAssignedNumbers() */
    TextField admissionNumberField;
    TextField registrationNumberField;
    TextField enrollmentDateField;
    ComboBox<String> previousSchoolCombo;
    ComboBox<String> previousClassCombo;
    ComboBox<IEnumStudentStatus.Types> statusCombo;
    /* parents */
    StudentParentsEditor parentsEditor;

    /* learning & medical */
    MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    Checkbox hasSpecialNeedsCheck;
    TextArea specialNeedsDescriptionArea;
    Checkbox hasScholarshipCheck;
    TextField scholarshipReferenceField;
    ComboBox<String> bloodTypeField;
    ComboBox<String> allergiesCombo;
    TextArea medicalNotesArea;
    TextArea notesArea;

    /* files */
    ProfilePhotoSection photoSection;
    OneFilesManager singleFileManager;
    AdditionalFilesManager<StudentLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractStudentFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              StudentView parentView,
                              StudentFacadeServiceApi service,
                              ParentFacadeServiceApi parentService,
                              SchoolLevelServiceApi levelService,
                              SchoolClassServiceApi classService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.parentService = parentService;
        this.levelService = levelService;
        this.classService = classService;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /**
     * A field the user can read and copy but not edit, with a short explanation of where its value comes from.
     */
    private static TextField readOnly(String labelKey, String helpKey) {
        TextField field = new TextField(I18n.t(labelKey));
        field.setReadOnly(true);
        field.setHelperText(I18n.t(helpKey));
        return field;
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : BidiLtr.wrap(LocaleAwareDateFormat.format(date));
    }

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
     * Maps a blank string to {@code null}; needed because a non-custom
     * {@link ComboBox} silently drops the empty string.
     */
    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    /**
     * Builds the display label for a blood type code: the code followed by the
     * translated ABO/Rh description (e.g. {@code "A+ — Groupe A positif"}).
     * Unknown legacy values are returned verbatim so they stay visible.
     */
    private static String bloodTypeLabel(String code) {
        if (code == null) {
            return "";
        }
        String key = switch (code) {
            case "A+" -> "student.blood.type.A_POS";
            case "A-" -> "student.blood.type.A_NEG";
            case "B+" -> "student.blood.type.B_POS";
            case "B-" -> "student.blood.type.B_NEG";
            case "AB+" -> "student.blood.type.AB_POS";
            case "AB-" -> "student.blood.type.AB_NEG";
            case "O+" -> "student.blood.type.O_POS";
            case "O-" -> "student.blood.type.O_NEG";
            default -> null;
        };
        return key == null ? code : code + " — " + I18n.t(key);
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
    abstract StudentDto target();

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Whether the numbers assigned by the backend (admission number, registration number and enrollment date of
     * the latest enrollment) are shown. They exist only once the student does, so the create dialog hides them.
     */
    boolean showAssignedNumbers() {
        return true;
    }

    /**
     * Persists the DTO; returns the stored student id, or null after appending an error.
     */
    abstract Long persist(StudentDto dto);

    /**
     * Lets the subclass add download support to the primary document upload.
     */
    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager;
    }

    /**
     * Lets the subclass add download, delete and change handlers to the attachments upload.
     */
    AdditionalFilesManager<StudentLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<StudentLinkedFileDto> manager) {
        return manager;
    }

    /**
     * Hook for subclasses that want to <em>download</em> the profile image
     * (rather than relying on the DTO's static {@code imagePath}). Default
     * returns {@code null}.
     *
     * <p>Called from {@link #fillFrom(StudentDto)} on the UI thread, so
     * implementations may perform blocking I/O (e.g. a Feign call). Returning
     * {@code null} (or an empty array) makes {@link #fillFrom} fall back to
     * {@link StudentDto#getImagePath()}.
     *
     * @param id the student id (never {@code null} when this method is invoked)
     * @return raw image bytes, or {@code null}/empty to fall back to the
     * static path
     */
    protected byte[] downloadProfileImage(Long id) {
        return null;
    }

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        photoSection = new ProfilePhotoSection(
                I18n.t("student.field.profile.image"),
                I18n.t("student.field.profile.image.help"),
                I18n.t(photoButtonKey()),
                I18n.t("student.field.image.remove"));

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(photoSection, buildTabs());
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("student.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("student.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("student.tab.academic")), buildAcademicTab());
        tabs.add(new Tab(I18n.t("student.tab.parents")), buildParentsTab());
        tabs.add(new Tab(I18n.t("student.tab.learning")), buildLearningTab());
        tabs.add(new Tab(I18n.t("student.tab.files")), buildFilesTab());
        return tabs;
    }

    private Component buildIdentityTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("student.section.identity"), VaadinIcon.USER_CARD);
        FormLayout form = PilotDialogLayout.responsiveForm();


        titleCombo = annexPicker("student.field.title", "student.field.title.placeholder", CIVILITY_TABLE);

        genderCombo = new ComboBox<>(I18n.t("student.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("student.gender." + g.name()));

        firstNameField = requiredText("student.field.first.name", "student.field.first.name.placeholder");
        lastNameField = requiredText("student.field.last.name", "student.field.last.name.placeholder");

        birthDatePicker = new DatePicker(I18n.t("student.field.birth.date"));
        MaskedDatePicker.applyMask(birthDatePicker);
        birthDatePicker.setMax(LocalDate.now());

        birthPlaceField = new TextField(I18n.t("student.field.birth.place"));
        birthPlaceField.setPlaceholder(I18n.t("student.field.birth.place.placeholder"));

        nationalIdField = new TextField(I18n.t("student.field.national.id"));
        nationalityField = new TextField(I18n.t("student.field.nationality"));

        form.add(titleCombo);
        form.add(genderCombo, firstNameField);
        form.add(lastNameField, birthDatePicker);
        form.add(birthPlaceField, nationalIdField);
        form.add(nationalityField, 2);

        section.add(form);
        return section;
    }

    private Component buildContactTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("student.section.contact"), VaadinIcon.PHONE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        emailField = new EmailField(I18n.t("student.field.email"));
        emailField.setRequired(true);
        emailField.setPlaceholder(I18n.t("student.field.email.placeholder"));

        phoneField = new PhoneField(I18n.t("student.field.phone"));
        phoneField.setPlaceholder(I18n.t("student.field.phone.placeholder"));

        addressField = new TextField(I18n.t("student.field.address"));
        cityField = new TextField(I18n.t("student.field.city"));
        postalCodeField = new TextField(I18n.t("student.field.postal.code"));
        countryField = new TextField(I18n.t("student.field.country"));

        form.add(emailField, phoneField);
        form.add(addressField, 2);
        form.add(cityField, postalCodeField);
        form.add(countryField, 2);

        section.add(form);
        return section;
    }

    private Component buildAcademicTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("student.section.academic"), VaadinIcon.ACADEMY_CAP);
        FormLayout form = PilotDialogLayout.responsiveForm();

        categoryCombo = annexPicker("student.field.category", "student.field.category.placeholder",
                STUDENT_CATEGORY_TABLE);

        statusCombo = new ComboBox<>(I18n.t("student.field.status"));
        statusCombo.setItems(IEnumStudentStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("student.status." + s.name()));
        statusCombo.setRequired(true);

        admissionNumberField = readOnly("student.field.admission.number", "student.field.admission.number.help");
        registrationNumberField = readOnly("student.field.registration.number",
                "student.field.registration.number.help");
        enrollmentDateField = readOnly("student.field.enrollment.date", "student.field.enrollment.date.help");

        previousSchoolCombo = annexPicker("student.field.previous.school",
                "student.field.previous.school.placeholder", PREVIOUS_SCHOOL_TABLE);
        previousClassCombo = annexPicker("student.field.previous.class",
                "student.field.previous.class.placeholder", PREVIOUS_CLASS_TABLE);

        enrollmentsSlot.setVisible(false);
        enrollmentsSlot.setWidthFull();

        form.add(categoryCombo, statusCombo);
        if (showAssignedNumbers()) {
            form.add(admissionNumberField, registrationNumberField);
            form.add(enrollmentDateField, previousSchoolCombo);
            form.add(previousClassCombo, 2);
        } else {
            form.add(previousSchoolCombo, previousClassCombo);
        }
        form.add(enrollmentsSlot, 2);

        section.add(form);
        return section;
    }

    private Component buildParentsTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("student.section.parents"), VaadinIcon.USER_HEART);
        parentsEditor = new StudentParentsEditor(parentService);
        section.add(PilotDialogLayout.help(I18n.t("student.parents.help")), parentsEditor);
        return section;
    }

    private Component buildLearningTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("student.section.learning.medical"), VaadinIcon.HEART);
        FormLayout form = PilotDialogLayout.responsiveForm();

        languagesCombo = new MultiSelectComboBox<>(I18n.t("student.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));
        languagesCombo.setWidthFull();

        bloodTypeField = new ComboBox<>(I18n.t("student.field.blood.type"));
        bloodTypeField.setItems(BLOOD_TYPES);
        bloodTypeField.setItemLabelGenerator(AbstractStudentFormDialog::bloodTypeLabel);
        bloodTypeField.setPlaceholder(I18n.t("student.field.blood.type.placeholder"));
        bloodTypeField.setClearButtonVisible(true);
        bloodTypeField.setAllowCustomValue(false);

        allergiesCombo = annexPicker("student.field.allergies", "student.field.allergies.placeholder", ALLERGY_TABLE);

        hasSpecialNeedsCheck = new Checkbox(I18n.t("student.field.has.special.needs"));
        specialNeedsDescriptionArea = PilotDialogLayout.tall(
                new TextArea(I18n.t("student.field.special.needs.description")));

        hasScholarshipCheck = new Checkbox(I18n.t("student.field.has.scholarship"));
        scholarshipReferenceField = new TextField(I18n.t("student.field.scholarship.reference"));

        medicalNotesArea = PilotDialogLayout.tall(new TextArea(I18n.t("student.field.medical.notes")));
        notesArea = PilotDialogLayout.tall(new TextArea(I18n.t("student.field.notes")));

        form.add(languagesCombo, 2);
        form.add(hasSpecialNeedsCheck, bloodTypeField);
        form.add(specialNeedsDescriptionArea, 2);
        form.add(hasScholarshipCheck, scholarshipReferenceField);
        form.add(allergiesCombo, 2);
        form.add(medicalNotesArea, 2);
        form.add(notesArea, 2);

        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    private Component buildFilesTab() {
        VerticalLayout tab = PilotDialogLayout.stack();
        tab.add(buildSingleFileSection(), buildMultiFileSection());
        return tab;
    }

    private Component buildSingleFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("student.field.primary.document"), VaadinIcon.FILE_TEXT_O);

        singleFileManager = customizeSingleFile(OneFilesManager.create()
                .dropLabel(I18n.t(singleFileDropKey()))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("student.field.primary.document.help")), singleFileManager);
        return section;
    }

    private Component buildMultiFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("student.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeMultiFile(AdditionalFilesManager.<StudentLinkedFileDto>empty()
                .dropLabel(I18n.t("student.upload.drop.multi"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("student.field.additional.files.help")), additionalFilesManager);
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
                log.warn("AnnexServiceApi unavailable; student file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Builds a labelled, annex-backed combo fed from {@code table}. Free text is allowed: a value not yet in the
     * annex is inserted with the current UI language (see {@link AnnexPickers}). When the annex service cannot be
     * resolved, a plain combo that accepts custom values is returned so the dialog keeps working.
     */
    private ComboBox<String> annexPicker(String labelKey, String placeholderKey, String table) {
        AnnexServiceApi svc = annexService();
        ComboBox<String> picker;
        if (svc == null) {
            picker = new ComboBox<>();
            picker.setPlaceholder(I18n.t(placeholderKey));
            picker.setAllowCustomValue(true);
            picker.addCustomValueSetListener(e -> picker.setValue(e.getDetail()));
        } else {
            picker = AnnexPickers.pickerWithoutLabel(
                    placeholderKey, table, svc, AnnexPickers.currentLanguage());
        }
        picker.setLabel(I18n.t(labelKey));
        picker.setClearButtonVisible(true);
        return picker;
    }

    /**
     * Selects a stored value on an annex picker; a blank value clears it.
     */
    private static void selectAnnex(ComboBox<String> picker, String value) {
        String v = blankToNull(value);
        if (v == null) {
            picker.clear();
        } else {
            AnnexPickers.select(picker, v);
        }
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #STUDENT_FILE_CATEGORY_TABLE}.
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
                    STUDENT_FILE_CATEGORY_TABLE,
                    svc,
                    AnnexPickers.currentLanguage());
            picker.addThemeVariants(ComboBoxVariant.LUMO_SMALL);
            picker.setAriaLabel(I18n.t("files.category.placeholder"));
            picker.setWidthFull();
            // Seed the value before the listener so the initial set doesn't fire onChange
            // (which for committed files would hit the backend).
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
    final void fillFrom(StudentDto dto) {
        selectAnnex(titleCombo, dto.getTitle());
        firstNameField.setValue(nvl(dto.getFirstName()));
        lastNameField.setValue(nvl(dto.getLastName()));
        genderCombo.setValue(dto.getGender());
        birthDatePicker.setValue(dto.getBirthDate());
        birthPlaceField.setValue(nvl(dto.getBirthPlace()));
        nationalIdField.setValue(nvl(dto.getNationalId()));
        nationalityField.setValue(nvl(dto.getNationality()));

        emailField.setValue(nvl(dto.getEmail()));
        phoneField.setValue(nvl(dto.getPhone()));
        addressField.setValue(nvl(dto.getAddress()));
        cityField.setValue(nvl(dto.getCity()));
        postalCodeField.setValue(nvl(dto.getPostalCode()));
        countryField.setValue(nvl(dto.getCountry()));

        selectAnnex(categoryCombo, dto.getStudentCategory());
        statusCombo.setValue(dto.getStatus());
        // Moved by the workflow (Change status action), never edited here.
        statusCombo.setReadOnly(true);
        statusCombo.setHelperText(I18n.t("student.field.status.workflow.hint"));
        showAssigned(dto);
        selectAnnex(previousSchoolCombo, dto.getPreviousSchool());
        selectAnnex(previousClassCombo, dto.getPreviousClass());
        enrollmentsSlot.removeAll();
        enrollmentsSlot.add(new StudentEnrollmentList(service, dto.getId(), dto.getCode(), this::close));
        enrollmentsSlot.setVisible(true);

        parentsEditor.setValue(dto.getParents());

        languagesCombo.setValue(dto.getLanguages() == null
                ? new HashSet<>()
                : new HashSet<>(dto.getLanguages()));
        hasSpecialNeedsCheck.setValue(Boolean.TRUE.equals(dto.getHasSpecialNeeds()));
        specialNeedsDescriptionArea.setValue(nvl(dto.getSpecialNeedsDescription()));
        hasScholarshipCheck.setValue(Boolean.TRUE.equals(dto.getHasScholarship()));
        scholarshipReferenceField.setValue(nvl(dto.getScholarshipReference()));
        applyBloodType(dto.getBloodType());
        selectAnnex(allergiesCombo, dto.getAllergies());
        medicalNotesArea.setValue(nvl(dto.getMedicalNotes()));
        notesArea.setValue(nvl(dto.getNotes()));

        applyExistingPhoto(dto);
    }

    /**
     * Selects the stored blood type on the picker. If the backend still holds
     * a value that is not one of the eight canonical codes (legacy free-text),
     * it is appended to the items so the value is displayed and preserved on
     * save.
     */
    private void applyBloodType(String bloodType) {
        String value = blankToNull(bloodType);
        if (value == null) {
            bloodTypeField.setValue(null);
            return;
        }
        if (!BLOOD_TYPES.contains(value)) {
            List<String> items = new ArrayList<>(BLOOD_TYPES);
            items.add(value);
            bloodTypeField.setItems(items);
        }
        bloodTypeField.setValue(value);
    }

    /**
     * Shows the values assigned by the backend; an empty value means the student has no enrollment yet.
     */
    final void showAssigned(StudentDto dto) {
        admissionNumberField.setValue(nvl(dto.getAdmissionNumber()));
        registrationNumberField.setValue(nvl(dto.getRegistrationNumber()));
        enrollmentDateField.setValue(formatDate(dto.getEnrollmentDate()));
        boolean noEnrollment = dto.getRegistrationNumber() == null;
        registrationNumberField.setPlaceholder(noEnrollment ? I18n.t("student.field.no.enrollment") : "");
        enrollmentDateField.setPlaceholder(noEnrollment ? I18n.t("student.field.no.enrollment") : "");
    }

    /**
     * Copies every field into the DTO. {@code id} and {@code code} are left untouched.
     */
    private void applyTo(StudentDto dto) {
        dto.setTitle(titleCombo.getValue());
        dto.setFirstName(firstNameField.getValue().trim());
        dto.setLastName(lastNameField.getValue().trim());
        dto.setGender(genderCombo.getValue());
        dto.setBirthDate(birthDatePicker.getValue());
        dto.setBirthPlace(birthPlaceField.getValue());
        dto.setNationalId(nationalIdField.getValue());
        dto.setNationality(nationalityField.getValue());

        dto.setEmail(emailField.getValue().trim());
        dto.setPhone(phoneField.getValue());
        dto.setAddress(addressField.getValue());
        dto.setCity(cityField.getValue());
        dto.setPostalCode(postalCodeField.getValue());
        dto.setCountry(countryField.getValue());

        dto.setStudentCategory(categoryCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setPreviousSchool(previousSchoolCombo.getValue());
        dto.setPreviousClass(previousClassCombo.getValue());

        dto.setParents(parentsEditor.getValue());

        dto.setLanguages(languagesCombo.getValue() == null
                ? List.of() : List.copyOf(languagesCombo.getValue()));
        dto.setHasSpecialNeeds(hasSpecialNeedsCheck.getValue());
        dto.setSpecialNeedsDescription(specialNeedsDescriptionArea.getValue());
        dto.setHasScholarship(hasScholarshipCheck.getValue());
        dto.setScholarshipReference(scholarshipReferenceField.getValue());
        dto.setBloodType(bloodTypeField.getValue());
        dto.setAllergies(allergiesCombo.getValue());
        dto.setMedicalNotes(medicalNotesArea.getValue());
        dto.setNotes(notesArea.getValue());

        dto.setFileCategory(singleFileManager.getFileCategory());
    }

    /* ══════════════════════════════════════════════════════════════
     * Photo resolution
     * ══════════════════════════════════════════════════════════════ */

    private boolean isValid() {
        if (firstNameField.getValue().isBlank()) {
            append(I18n.t("student.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue().isBlank()) {
            append(I18n.t("student.error.last.name.required"));
            return false;
        }
        if (emailField.getValue().isBlank()) {
            append(I18n.t("student.error.email.required"));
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
        if (statusCombo.getValue() == null) {
            append(I18n.t("student.error.status.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            StudentDto dto = target();
            applyTo(dto);

            Long studentId = persist(dto);
            if (studentId == null) {
                return false;
            }

            int failures = uploadAttachments(studentId);
            if (failures == 0) {
                append(I18n.t(messagePrefix + ".success"));
            } else {
                append(I18n.t(messagePrefix + ".success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error saving student", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    /**
     * Uploads photo, primary document and attachments; returns the number of failures.
     */
    private int uploadAttachments(Long studentId) {
        int failures = 0;

        if (photoSection.getSelectedFile() != null) {
            try {
                ResponseEntity<StudentDto> response =
                        service.uploadImage(studentId, photoSection.getSelectedFile());
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("student.image.upload.error", "HTTP " + response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Image upload failed for student {}", studentId, ex);
                append(I18n.t("student.image.upload.error", ex.getMessage()));
            }
        }

        if (singleFileManager.isMarkedForDeletion() && singleFileManager.getPendingFile() == null) {
            try {
                service.deleteFile(studentId);
            } catch (Exception ex) {
                failures++;
                log.error("Single file delete failed for student {}", studentId, ex);
                append(I18n.t("student.file.delete.error", ex.getMessage()));
            }
        }
        if (singleFileManager.getPendingFile() != null) {
            try {
                ResponseEntity<StudentDto> response = service.uploadFile(
                        studentId, singleFileManager.getPendingFile().toMultipartFile());
                singleFileManager.getPendingFile().storeSingleCategory(cat -> service.updateFileCategory(studentId, cat));
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("student.file.upload.error", "HTTP " + response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Single file upload failed for student {}", studentId, ex);
                append(I18n.t("student.file.upload.error", ex.getMessage()));
            }
        }

        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<StudentLinkedFileDto>> response =
                        service.uploadAdditionalFile(studentId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(studentId, fid, cat));
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("student.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Multi-file upload failed for student {}", studentId, ex);
                append(I18n.t("student.upload.error", ex.getMessage()));
            }
        }
        additionalFilesManager.clearPendingFiles();
        return failures;
    }

    /**
     * Shows the existing profile photo by preferring freshly-downloaded bytes
     * (via {@link #downloadProfileImage(Long)}) and falling back to the DTO's
     * static {@link StudentDto#getImagePath()} when the download yields
     * nothing.
     */
    private void applyExistingPhoto(StudentDto dto) {
        String avatar = resolveAvatar(dto);
        if (avatar != null && !avatar.isBlank()) {
            photoSection.showExisting(avatar);
        }
    }

    private String resolveAvatar(StudentDto dto) {
        if (dto == null) return null;
        if (dto.getId() != null) {
            try {
                byte[] bytes = downloadProfileImage(dto.getId());
                if (bytes != null && bytes.length > 0) {
                    return toImageDataUri(bytes);
                }
            } catch (Exception e) {
                log.warn("Failed to download avatar for student {}", dto.getId(), e);
            }
        }
        return dto.getImagePath();
    }
}