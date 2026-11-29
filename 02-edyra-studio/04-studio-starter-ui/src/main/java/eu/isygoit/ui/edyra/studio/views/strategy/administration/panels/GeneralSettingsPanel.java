package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.popover.PopoverPosition;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.data.validator.RegexpValidator;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.InstitutionFacadeServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionLinkedFileDto;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.enums.IEnumCurrency;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.HexColorPicker;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioMoney;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * General settings of the institution (identity, address, contact, leadership,
 * academic, localization, theme, files, maintenance).
 *
 * <p>Linked-file categories (primary document and additional files) are
 * annex-backed, fed from {@value #INSTITUTION_FILE_CATEGORY_TABLE}: the user
 * picks an existing value or types a new one, which is inserted into the
 * annex with the current UI language (see {@link AnnexPickers}). The picker
 * degrades to a plain text field when {@link AnnexServiceApi} cannot be
 * resolved.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class GeneralSettingsPanel extends VerticalLayout {

    /**
     * Annex table that stores the institution attachment categories
     * (primary document and additional files).
     */
    private static final String INSTITUTION_FILE_CATEGORY_TABLE = "INSFILECAT";

    // ==================================================================
    // Services & state
    // ==================================================================
    private final InstitutionFacadeServiceApi service;
    private final InstitutionDto institution;
    private final Binder<InstitutionDto> binder = new Binder<>(InstitutionDto.class);

    // ─── Identity ─────────────────────────────────────────────────────
    private Checkbox activeCheck;
    private TextField legalNameField;
    private TextField displayNameField;
    private TextField shortNameField;
    private ComboBox<String> institutionTypeCombo;
    private ComboBox<String> fundingTypeCombo;
    private TextField legalFormField;
    private TextField registrationNumberField;
    private TextField taxIdentifierField;
    private TextField accreditationBodyField;
    private TextArea descriptionArea;
    private IntegerField foundedYearField;
    private DatePicker establishedDatePicker;

    // ─── Address ──────────────────────────────────────────────────────
    private TextField campusNameField;
    private TextField addressLine1Field;
    private TextField addressLine2Field;
    private TextField cityField;
    private TextField stateField;
    private TextField postalCodeField;
    private TextField countryField;
    private NumberField latitudeField;
    private NumberField longitudeField;

    // ─── Contact ──────────────────────────────────────────────────────
    private PhoneField phoneField;
    private PhoneField phoneAltField;
    private TextField faxField;
    private EmailField contactEmailField;
    private EmailField emailAltField;
    private TextField websiteField;
    private TextField facebookUrlField;
    private TextField twitterUrlField;
    private TextField linkedinUrlField;
    private TextField instagramUrlField;

    // ─── Leadership ───────────────────────────────────────────────────
    private TextField principalNameField;
    private EmailField principalEmailField;
    private PhoneField principalPhoneField;
    private TextField vicePrincipalNameField;
    private EmailField vicePrincipalEmailField;
    private PhoneField vicePrincipalPhoneField;
    private TextField academicDirectorNameField;

    // ─── Academic ─────────────────────────────────────────────────────
    private MultiSelectComboBox<String> academicLevelsCombo;
    private IntegerField studentCountField;
    private IntegerField teacherCountField;
    private IntegerField staffCountField;
    private IntegerField maxStudentCapacityField;
    private TextField openingHoursField;
    private TextField currentSchoolYearCodeField;
    private TextField currentAcademicPeriodCodeField;
    private ComboBox<String> gradingSystemCombo;
    private IntegerField passingGradeField;
    private IntegerField maxGradeField;

    // ─── Localization ─────────────────────────────────────────────────
    private ComboBox<String> defaultLanguageCombo;
    private ComboBox<eu.isygoit.enums.IEnumCurrency.Types> currencyCombo;
    private ComboBox<eu.isygoit.enums.IEnumNumeralSystem.Types> numeralSystemCombo;
    private ComboBox<String> timezoneCombo;
    private ComboBox<String> dateFormatCombo;

    // ─── Theme / colors (logo lives in the hero) ──────────────────────
    private TextField faviconUrlField;
    private HexColorPicker primaryHexColorPicker;
    private HexColorPicker secondaryHexColorPicker;
    private TextField loginBackgroundImageField;
    private Checkbox showPoweredByCheck;

    // ─── Maintenance ──────────────────────────────────────────────────
    private Checkbox maintenanceModeCheck;
    private TextArea maintenanceMessageArea;

    // ─── Logo / image ─────────────────────────────────────────────────
    private Div logoWrap;
    private Image logoThumbnail;
    private Icon logoPlaceholderIcon;
    private MultipartFile selectedLogoFile;
    private boolean logoMarkedForRemoval;
    private int logoLoadToken;
    private Button uploadLogoButton;
    private Button removeLogoButton;
    private Span heroName;
    private Span heroCode;
    private Span heroStatus;

    // ─── Single file ──────────────────────────────────────────────────
    private OneFilesManager singleFileManager;

    // ─── Multi-file ───────────────────────────────────────────────────
    private AdditionalFilesManager<InstitutionLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break the panel.
     */
    private AnnexServiceApi annexServiceApi;

    // ==================================================================
    // Constructor
    // ==================================================================
    public GeneralSettingsPanel(InstitutionFacadeServiceApi service) {
        this.service = service;

        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");
        addClassName("institution-panel");

        this.institution = loadOrCreateInstitution();

        buildForm();
        bindFields();
        binder.readBean(institution);

        // Hydrate media UI from the DTO
        hydrateLogoFromDto();
        renderExistingSingleFile();
        loadExistingFiles();
    }

    private static RegexpValidator urlValidator(boolean required) {
        return new RegexpValidator(
                I18n.t("administration.institution.error.invalidUrl"),
                "^(https?://).+") {
            @Override
            public ValidationResult apply(String value, ValueContext context) {
                if (!required && (value == null || value.isBlank())) {
                    return ValidationResult.ok();
                }
                return super.apply(value, context);
            }
        };
    }

    /**
     * A field followed by a "?" button that opens a short explanation of the data expected
     * ({@code administration.institution.help.<key>}).
     */
    private static Field helped(Component component, String key, int colspan) {
        Button help = new Button(VaadinIcon.QUESTION_CIRCLE_O.create());
        help.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_CONTRAST);
        help.addClassName("institution-help__button");
        help.setAriaLabel(I18n.t("administration.institution.help.button"));

        Div text = new Div(new Span(I18n.t("administration.institution.help." + key)));
        text.addClassName("institution-help__text");
        Popover popover = new Popover();
        popover.setTarget(help);
        popover.setOpenOnClick(true);
        popover.setOpenOnHover(false);
        popover.setOpenOnFocus(false);
        popover.setPosition(PopoverPosition.BOTTOM_END);
        popover.add(text);

        Div row = new Div(component, help);
        row.addClassName("institution-help");
        return new Field(row, colspan);
    }

    private static Field field(Component c) {
        return new Field(c, 1);
    }

    private static Field wide(Component c, int colspan) {
        return new Field(c, colspan);
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : (b != null && !b.isBlank() ? b : null);
    }

    /**
     * Public API for the parent view to reload from the backend.
     */
    public void refresh() {
        InstitutionDto fresh = loadOrCreateInstitution();
        copyInto(fresh, institution);
        binder.readBean(institution);

        // reset media UI
        selectedLogoFile = null;
        hydrateLogoFromDto();
        renderExistingSingleFile();
        loadExistingFiles();
    }

    // ==================================================================
    // Load / Create via the facade service
    // ==================================================================
    private InstitutionDto loadOrCreateInstitution() {
        ResponseEntity<List<InstitutionDto>> list = service.findAllListFull();
        if (list.getStatusCode().is2xxSuccessful()
                && list.getBody() != null
                && !list.getBody().isEmpty()) {
            InstitutionDto institutionDto = list.getBody().get(0);
            if (institutionDto.getInstitutionProfile() == null) {
                institutionDto.setInstitutionProfile(new InstitutionProfileDto());
            }
            return institutionDto;
        }

        InstitutionDto seed = InstitutionDto.builder()
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .institutionProfile(InstitutionProfileDto.builder()
                        .academicLevels(new ArrayList<>())
                        .build())
                .build();
        ResponseEntity<InstitutionDto> created = null;
        try {
            created = service.create(seed);
        } catch (Exception ex) {
            log.warn("Institution creation failed", ex);
        }
        if (created != null && created.getStatusCode().is2xxSuccessful() && created.getBody() != null) {
            InstitutionDto dto = created.getBody();
            if (dto.getInstitutionProfile() == null) {
                dto.setInstitutionProfile(new InstitutionProfileDto());
            }
            return dto;
        }

        // No fake id: the institution stays unsaved (id == null), so the next save creates it
        log.warn("Could not load or create Institution via facade API (create status: {}); it will be created on save",
                created == null ? "error" : created.getStatusCode());
        return seed;
    }

    /* ══════════════════════════════════════════════════════════════════
     * Branding hero — logo + identity summary
     * ══════════════════════════════════════════════════════════════════ */

    // ==================================================================
    // Form construction
    // ==================================================================
    private void buildForm() {
        // ══════════════════════════════════════════════════════════════
        // 1. Branding hero — logo + colors (top of the panel)
        // ══════════════════════════════════════════════════════════════
        Div brandingHero = buildBrandingHeroSection();

        // ── Identity ────────────────────────────────────────────────

        activeCheck = new Checkbox(I18n.t("administration.institution.field.active"));

        legalNameField = new TextField(I18n.t("administration.institution.field.legalName"));
        legalNameField.setPlaceholder(I18n.t("administration.institution.helper.legalName"));

        displayNameField = new TextField(I18n.t("administration.institution.field.displayName"));
        shortNameField = new TextField(I18n.t("administration.institution.field.shortName"));
        shortNameField.setMaxLength(20);

        institutionTypeCombo = new ComboBox<>(I18n.t("administration.institution.field.institutionType"));
        institutionTypeCombo.setItems("NURSERY", "PRIMARY_SCHOOL", "MIDDLE_SCHOOL",
                "HIGH_SCHOOL", "UNIVERSITY", "VOCATIONAL", "OTHER");
        institutionTypeCombo.setItemLabelGenerator(
                type -> I18n.t("administration.institution.type." + type));

        fundingTypeCombo = new ComboBox<>(I18n.t("administration.institution.field.fundingType"));
        fundingTypeCombo.setItems("PUBLIC", "PRIVATE", "MIXED", "CHARTER");
        fundingTypeCombo.setItemLabelGenerator(
                type -> I18n.t("administration.institution.fundingType." + type));

        legalFormField = new TextField(I18n.t("administration.institution.field.legalForm"));
        legalFormField.setPlaceholder(I18n.t("administration.institution.field.legalForm.placeholder"));

        registrationNumberField = new TextField(I18n.t("administration.institution.field.registrationNumber"));
        taxIdentifierField = new TextField(I18n.t("administration.institution.field.taxIdentifier"));
        accreditationBodyField = new TextField(I18n.t("administration.institution.field.accreditationBody"));

        descriptionArea = new TextArea(I18n.t("administration.institution.field.description"));
        descriptionArea.setMinHeight("100px");
        descriptionArea.setMaxLength(2000);

        foundedYearField = new IntegerField(I18n.t("administration.institution.field.foundedYear"));
        foundedYearField.setMin(1000);
        foundedYearField.setMax(Year.now().getValue());
        foundedYearField.setStepButtonsVisible(true);

        establishedDatePicker = new DatePicker(I18n.t("administration.institution.field.establishedDate"));
        MaskedDatePicker.applyMask(establishedDatePicker);

        Div identitySection = createSection("administration.institution.section.identity",
                VaadinIcon.BUILDING, new Field[]{
                        helped(activeCheck, "active", 1),
                        wide(legalNameField, 2),
                        field(displayNameField), helped(shortNameField, "shortName", 1),
                        field(institutionTypeCombo), helped(fundingTypeCombo, "fundingType", 1), helped(legalFormField, "legalForm", 1),
                        helped(registrationNumberField, "registrationNumber", 1), helped(taxIdentifierField, "taxIdentifier", 1), helped(accreditationBodyField, "accreditationBody", 1),
                        wide(descriptionArea, 3),
                        helped(foundedYearField, "foundedYear", 1), helped(establishedDatePicker, "establishedDate", 1)
                });

        // ── Address ─────────────────────────────────────────────────
        campusNameField = new TextField(I18n.t("administration.institution.field.campusName"));
        addressLine1Field = new TextField(I18n.t("administration.institution.field.addressLine1"));
        addressLine2Field = new TextField(I18n.t("administration.institution.field.addressLine2"));
        cityField = new TextField(I18n.t("administration.institution.field.city"));
        stateField = new TextField(I18n.t("administration.institution.field.state"));
        postalCodeField = new TextField(I18n.t("administration.institution.field.postalCode"));
        countryField = new TextField(I18n.t("administration.institution.field.country"));

        latitudeField = new NumberField(I18n.t("administration.institution.field.latitude"));
        latitudeField.setMin(-90);
        latitudeField.setMax(90);
        latitudeField.setStep(0.000001);
        latitudeField.setHelperText(I18n.t("administration.institution.helper.latitude"));

        longitudeField = new NumberField(I18n.t("administration.institution.field.longitude"));
        longitudeField.setMin(-180);
        longitudeField.setMax(180);
        longitudeField.setStep(0.000001);
        longitudeField.setHelperText(I18n.t("administration.institution.helper.longitude"));

        Div addressSection = createSection("administration.institution.section.address",
                VaadinIcon.MAP_MARKER, new Field[]{
                        helped(campusNameField, "campusName", 3),
                        wide(addressLine1Field, 2), field(postalCodeField),
                        wide(addressLine2Field, 2), field(cityField),
                        field(stateField), field(countryField),
                        helped(latitudeField, "latitude", 1), helped(longitudeField, "longitude", 1)
                });

        // ── Contact ─────────────────────────────────────────────────
        phoneField = new PhoneField(I18n.t("administration.institution.field.phone"));
        phoneAltField = new PhoneField(I18n.t("administration.institution.field.phoneAlt"));
        faxField = new TextField(I18n.t("administration.institution.field.fax"));

        contactEmailField = new EmailField(I18n.t("administration.institution.field.contactEmail"));
        emailAltField = new EmailField(I18n.t("administration.institution.field.emailAlt"));
        websiteField = new TextField(I18n.t("administration.institution.field.website"));

        facebookUrlField = new TextField(I18n.t("administration.institution.field.facebookUrl"));
        twitterUrlField = new TextField(I18n.t("administration.institution.field.twitterUrl"));
        linkedinUrlField = new TextField(I18n.t("administration.institution.field.linkedinUrl"));
        instagramUrlField = new TextField(I18n.t("administration.institution.field.instagramUrl"));

        Div contactSection = createSection("administration.institution.section.contact",
                VaadinIcon.PHONE, new Field[]{
                        field(phoneField), field(phoneAltField), field(faxField),
                        field(contactEmailField), field(emailAltField), field(websiteField),
                        field(facebookUrlField), field(twitterUrlField), field(linkedinUrlField),
                        field(instagramUrlField)
                });

        // ── Leadership ──────────────────────────────────────────────
        principalNameField = new TextField(I18n.t("administration.institution.field.principalName"));
        principalEmailField = new EmailField(I18n.t("administration.institution.field.principalEmail"));
        principalPhoneField = new PhoneField(I18n.t("administration.institution.field.principalPhone"));
        vicePrincipalNameField = new TextField(I18n.t("administration.institution.field.vicePrincipalName"));
        vicePrincipalEmailField = new EmailField(I18n.t("administration.institution.field.vicePrincipalEmail"));
        vicePrincipalPhoneField = new PhoneField(I18n.t("administration.institution.field.vicePrincipalPhone"));
        academicDirectorNameField = new TextField(I18n.t("administration.institution.field.academicDirectorName"));

        Div leadershipSection = createSection("administration.institution.section.leadership",
                VaadinIcon.USER_STAR, new Field[]{
                        field(principalNameField), field(principalEmailField), field(principalPhoneField),
                        field(vicePrincipalNameField), field(vicePrincipalEmailField), field(vicePrincipalPhoneField),
                        wide(academicDirectorNameField, 2)
                });

        // ── Academic ────────────────────────────────────────────────
        academicLevelsCombo = new MultiSelectComboBox<>(I18n.t("administration.institution.field.academicLevels"));
        academicLevelsCombo.setItems("ELEMENTARY", "MIDDLE", "HIGH", "UNDERGRADUATE",
                "GRADUATE", "DOCTORATE", "PROFESSIONAL", "CONTINUING_ED",
                "ADULT_LEARNING", "SENIOR_LEARNING");
        academicLevelsCombo.setItemLabelGenerator(
                level -> I18n.t("administration.institution.academicLevel." + level));
        academicLevelsCombo.setWidthFull();

        studentCountField = new IntegerField(I18n.t("administration.institution.field.studentCount"));
        studentCountField.setMin(0);
        studentCountField.setStepButtonsVisible(true);

        teacherCountField = new IntegerField(I18n.t("administration.institution.field.teacherCount"));
        teacherCountField.setMin(0);
        teacherCountField.setStepButtonsVisible(true);

        staffCountField = new IntegerField(I18n.t("administration.institution.field.staffCount"));
        staffCountField.setMin(0);
        staffCountField.setStepButtonsVisible(true);

        maxStudentCapacityField = new IntegerField(I18n.t("administration.institution.field.maxStudentCapacity"));
        maxStudentCapacityField.setMin(0);
        maxStudentCapacityField.setStepButtonsVisible(true);

        openingHoursField = new TextField(I18n.t("administration.institution.field.openingHours"));
        openingHoursField.setPlaceholder("08:00 – 18:00");

        currentSchoolYearCodeField = new TextField(I18n.t("administration.institution.field.currentSchoolYearCode"));
        currentSchoolYearCodeField.setPlaceholder("2025-2026");

        currentAcademicPeriodCodeField = new TextField(I18n.t("administration.institution.field.currentAcademicPeriodCode"));
        currentAcademicPeriodCodeField.setPlaceholder("S1");

        gradingSystemCombo = new ComboBox<>(I18n.t("administration.institution.field.gradingSystem"));
        gradingSystemCombo.setItems("PERCENTAGE", "LETTER", "GPA", "ECTS", "PASS_FAIL", "COMPETENCY");
        gradingSystemCombo.setItemLabelGenerator(
                system -> I18n.t("administration.institution.gradingSystem." + system));

        passingGradeField = new IntegerField(I18n.t("administration.institution.field.passingGrade"));
        passingGradeField.setMin(0);
        passingGradeField.setMax(100);

        maxGradeField = new IntegerField(I18n.t("administration.institution.field.maxGrade"));
        maxGradeField.setMin(0);
        maxGradeField.setMax(100);

        Div academicSection = createSection("administration.institution.section.academic",
                VaadinIcon.ACADEMY_CAP, new Field[]{
                        wide(academicLevelsCombo, 3),
                        helped(studentCountField, "studentCount", 1), helped(teacherCountField, "teacherCount", 1), helped(staffCountField, "staffCount", 1),
                        helped(maxStudentCapacityField, "maxStudentCapacity", 1), helped(openingHoursField, "openingHours", 1),
                        helped(currentSchoolYearCodeField, "currentSchoolYearCode", 1), helped(currentAcademicPeriodCodeField, "currentAcademicPeriodCode", 1),
                        helped(gradingSystemCombo, "gradingSystem", 1), helped(passingGradeField, "passingGrade", 1), helped(maxGradeField, "maxGrade", 1)
                });

        // ── Localization ────────────────────────────────────────────
        defaultLanguageCombo = new ComboBox<>(I18n.t("administration.institution.field.defaultLanguage"));
        // only the languages the application is translated in
        defaultLanguageCombo.setItems(I18n.getSupportedLocales().stream()
                .map(java.util.Locale::getLanguage).distinct().toList());
        defaultLanguageCombo.setItemLabelGenerator(
                language -> I18n.t("language." + language.toUpperCase()));

        timezoneCombo = new ComboBox<>(I18n.t("administration.institution.field.timezone"));
        timezoneCombo.setItems("Europe/Paris", "Europe/London", "Europe/Berlin",
                "America/New_York", "America/Los_Angeles", "Asia/Tokyo",
                "Asia/Dubai", "Africa/Tunis", "Australia/Sydney");

        dateFormatCombo = new ComboBox<>(I18n.t("administration.institution.field.dateFormat"));
        dateFormatCombo.setItems("DD/MM/YYYY", "MM/DD/YYYY", "YYYY-MM-DD");

        // Currency of every amount of the institution (fees, payments, budgets, prices)
        currencyCombo = new ComboBox<>(I18n.t("administration.institution.field.currency"));
        currencyCombo.setItems(IEnumCurrency.Types.values());
        currencyCombo.setItemLabelGenerator(currency -> currency.symbol() + "  "
                + I18n.t("currency." + currency.name()) + " (" + currency.isoCode() + ")");
        currencyCombo.setValue(IEnumCurrency.DEFAULT);
        currencyCombo.setAllowCustomValue(false);

        // Digits of numbers and dates: Latin (1,600,000) or Arabic-Indic
        numeralSystemCombo = new ComboBox<>(I18n.t("administration.institution.field.numeralSystem"));
        numeralSystemCombo.setItems(eu.isygoit.enums.IEnumNumeralSystem.Types.values());
        numeralSystemCombo.setItemLabelGenerator(system -> I18n.t("numeral.system." + system.name())
                + "  (" + system.sample() + ")");
        numeralSystemCombo.setValue(eu.isygoit.enums.IEnumNumeralSystem.DEFAULT);
        numeralSystemCombo.setAllowCustomValue(false);

        Div localizationSection = createSection("administration.institution.section.localization",
                VaadinIcon.GLOBE, new Field[]{
                        helped(defaultLanguageCombo, "defaultLanguage", 1), helped(timezoneCombo, "timezone", 1), helped(dateFormatCombo, "dateFormat", 1),
                        helped(currencyCombo, "currency", 1), helped(numeralSystemCombo, "numeralSystem", 1)
                });

        // ── Theme / colors (logo lives in the hero above) ───────────
        faviconUrlField = new TextField(I18n.t("administration.institution.field.faviconUrl"));
        faviconUrlField.setPlaceholder("/images/favicon.ico");

        primaryHexColorPicker = new HexColorPicker(I18n.t("administration.institution.field.primaryColor"));
        primaryHexColorPicker.setHelperText(I18n.t("administration.institution.helper.colorFormat"));

        secondaryHexColorPicker = new HexColorPicker(I18n.t("administration.institution.field.secondaryColor"));
        secondaryHexColorPicker.setHelperText(I18n.t("administration.institution.helper.colorFormat"));

        loginBackgroundImageField = new TextField(I18n.t("administration.institution.field.loginBackgroundImage"));
        loginBackgroundImageField.setPlaceholder("/images/login-bg.jpg");

        showPoweredByCheck = new Checkbox(I18n.t("administration.institution.field.showPoweredBy"));

        Div themeSection = createSection("administration.institution.section.theme",
                VaadinIcon.PALETTE, new Field[]{
                        helped(primaryHexColorPicker, "primaryColor", 1), helped(secondaryHexColorPicker, "secondaryColor", 1),
                        helped(faviconUrlField, "faviconUrl", 1), helped(loginBackgroundImageField, "loginBackgroundImage", 1),
                        helped(showPoweredByCheck, "showPoweredBy", 2)
                });

        // ── Maintenance ─────────────────────────────────────────────
        maintenanceModeCheck = new Checkbox(I18n.t("administration.institution.field.maintenanceMode"));

        maintenanceMessageArea = new TextArea(I18n.t("administration.institution.field.maintenanceMessage"));
        maintenanceMessageArea.setMinHeight("80px");
        maintenanceMessageArea.setMaxLength(500);

        Div maintenanceSection = createSection("administration.institution.section.maintenance",
                VaadinIcon.TOOLS, new Field[]{
                        helped(maintenanceModeCheck, "maintenanceMode", 1),
                        helped(maintenanceMessageArea, "maintenanceMessage", 3)
                });

        // ══════════════════════════════════════════════════════════════
        // 2. Files & documents — primary document + multi-file
        // ══════════════════════════════════════════════════════════════
        Div filesSection = buildFilesAndDocumentsSection();

        // ── Save bar ────────────────────────────────────────────────
        Button discardButton = new Button(I18n.t("administration.institution.button.discard"),
                VaadinIcon.REFRESH.create());
        discardButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        discardButton.addClickListener(e -> onDiscard());

        Button saveButton = new Button(I18n.t("administration.institution.button.save"),
                VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        saveButton.addClickListener(e -> onSave());

        HorizontalLayout saveBar = new HorizontalLayout(discardButton, saveButton);
        saveBar.setWidthFull();
        saveBar.setSpacing(true);
        saveBar.setPadding(false);
        saveBar.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        saveBar.addClassName("admin-save-bar");

        add(brandingHero,
                identitySection,
                addressSection,
                contactSection,
                leadershipSection,
                academicSection,
                localizationSection,
                themeSection,
                filesSection,
                maintenanceSection,
                saveBar);
    }

    private Div buildBrandingHeroSection() {
        Div hero = new Div();
        hero.setWidthFull();
        hero.addClassName("institution-hero");

        logoWrap = new Div();
        logoWrap.addClassName("institution-hero__logo");

        logoPlaceholderIcon = VaadinIcon.BUILDING.create();
        logoPlaceholderIcon.setSize("40px");
        logoPlaceholderIcon.addClassName("institution-hero__placeholder");

        logoThumbnail = new Image();
        logoThumbnail.setAlt(I18n.t("administration.institution.field.logo"));
        logoThumbnail.addClassName("institution-hero__image");
        logoThumbnail.setVisible(false);
        logoWrap.add(logoPlaceholderIcon, logoThumbnail);

        heroName = new Span();
        heroName.addClassName("institution-hero__name");

        heroCode = new Span();
        heroCode.addClassName("institution-hero__chip");
        heroStatus = new Span();
        heroStatus.addClassName("institution-hero__chip");
        Div chips = new Div(heroCode, heroStatus);
        chips.addClassName("institution-hero__chips");

        Span help = new Span(I18n.t("administration.institution.helper.logo"));
        help.addClassName("institution-hero__help");

        uploadLogoButton = new Button(I18n.t("administration.institution.button.uploadLogo"),
                VaadinIcon.CAMERA.create(), e -> openLogoCropper());
        uploadLogoButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);

        removeLogoButton = new Button(I18n.t("administration.institution.button.removeLogo"),
                VaadinIcon.TRASH.create(), e -> clearLogo());
        removeLogoButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
        removeLogoButton.setVisible(false);

        Div actions = new Div(uploadLogoButton, removeLogoButton);
        actions.addClassName("institution-hero__actions");

        Div info = new Div(heroName, chips, help, actions);
        info.addClassName("institution-hero__info");

        hero.add(logoWrap, info);
        return hero;
    }

    private void updateHeroSummary() {
        InstitutionProfileDto p = institution.getInstitutionProfile();
        String name = p == null ? null : firstNonBlank(p.getDisplayName(), p.getLegalName());
        heroName.setText(name == null ? I18n.t("administration.institution.hero.unnamed") : name);
        String code = institution.getCode();
        heroCode.setText(code == null || code.isBlank() ? "—" : code);
        boolean enabled = institution.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        heroStatus.setText(I18n.t(enabled ? "administration.institution.status.active"
                : "administration.institution.status.inactive"));
        heroStatus.getElement().setAttribute("data-on", String.valueOf(enabled));
    }

    private void openLogoCropper() {
        new ImageCropperDialog(cropped -> {
            if (cropped != null) {
                selectedLogoFile = cropped;
                logoMarkedForRemoval = false;
                renderLogoThumbnail(cropped);
            }
        }).open();
    }

    private void renderLogoThumbnail(MultipartFile file) {
        try {
            String base64 = "data:" + file.getContentType() + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(file.getBytes());
            logoThumbnail.setSrc(base64);
            logoThumbnail.setVisible(true);
            logoPlaceholderIcon.setVisible(false);
            removeLogoButton.setVisible(true);
        } catch (Exception ex) {
            log.warn("Failed to render logo thumbnail", ex);
        }
    }

    private void clearLogo() {
        if (selectedLogoFile != null) {
            // first click: drop the logo chosen but not saved yet
            selectedLogoFile = null;
            hydrateLogoFromDto();
            return;
        }
        logoMarkedForRemoval = true;
        logoThumbnail.setVisible(false);
        logoPlaceholderIcon.setVisible(true);
        removeLogoButton.setVisible(false);
    }

    private void hydrateLogoFromDto() {
        updateHeroSummary();
        logoMarkedForRemoval = false;
        showLogoPlaceholder();
        loadSavedLogoAsync();
    }

    private void showLogoPlaceholder() {
        logoThumbnail.setVisible(false);
        logoPlaceholderIcon.setVisible(true);
        removeLogoButton.setVisible(false);
    }

    /**
     * Downloads the saved logo off the UI thread (security context propagated by {@link ContextAwareAsync}) and
     * shows it through a {@link StreamResource}, like the student photo. The path stored on the institution is a
     * server-side file path, never a URL the browser could load. A newer call makes an older, slower one a no-op.
     */
    private void loadSavedLogoAsync() {
        final int token = ++logoLoadToken;
        final Long id = institution.getId();
        final String path = institution.getImagePath();
        logoWrap.removeClassName("institution-hero__logo--loading");
        UI ui = UI.getCurrent();
        if (ui == null || id == null || path == null || path.isBlank()) {
            return;
        }
        logoWrap.addClassName("institution-hero__logo--loading");
        ContextAwareAsync.supplyAsync(() -> {
                    try {
                        ResponseEntity<Resource> response = service.downloadImage(id);
                        if (response != null && response.getStatusCode().is2xxSuccessful()
                                && response.getBody() != null) {
                            byte[] bytes = response.getBody().getContentAsByteArray();
                            return bytes.length > 0 ? bytes : null;
                        }
                    } catch (Exception ex) {
                        log.warn("Failed to download the logo of institution {}", id, ex);
                    }
                    return null;
                })
                .whenComplete((bytes, error) -> ui.access(() -> {
                    if (token != logoLoadToken) {
                        return;
                    }
                    logoWrap.removeClassName("institution-hero__logo--loading");
                    if (error == null && bytes != null && selectedLogoFile == null && !logoMarkedForRemoval) {
                        logoThumbnail.setSrc(new StreamResource("institution-logo-" + System.nanoTime(),
                                () -> new ByteArrayInputStream(bytes)));
                        logoThumbnail.setVisible(true);
                        logoPlaceholderIcon.setVisible(false);
                        removeLogoButton.setVisible(true);
                    }
                }));
    }

    /* ══════════════════════════════════════════════════════════════════
     * Files & Documents section — single + multi
     * ══════════════════════════════════════════════════════════════════ */

    private Div buildFilesAndDocumentsSection() {
        Div section = createEmptySection("administration.institution.section.files",
                VaadinIcon.FOLDER_OPEN);

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);
        content.setWidthFull();
        content.addClassName("edyra-strategic-administration-panels-general-settings-panel-content-a65a7e9");

        content.add(buildSingleFileBlock(), buildMultiFileBlock());
        section.add(content);
        return section;
    }

    /* ── Single primary document ───────────────────────────────────── */

    private VerticalLayout buildSingleFileBlock() {
        VerticalLayout block = subSectionWrapper(
                I18n.t("administration.institution.field.primaryDocument"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("administration.institution.helper.primaryDocument"));
        help.addClassName("edyra-strategic-administration-panels-general-settings-panel-help-7964932");
        block.add(help);

        singleFileManager = OneFilesManager.create()
                .dropLabel(I18n.t("administration.institution.upload.single"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .categoryEditor(fileCategoryEditor())
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateFileCategory(institution.getId(), category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .downloader((fileId, version) -> service.downloadFile(institution.getId(), null))
                .build();
        block.add(singleFileManager);
        return block;
    }

    private void renderExistingSingleFile() {
        String name = institution.getOriginalFileName();
        if (singleFileManager != null) {
            if (name == null || name.isBlank()) {
                singleFileManager.clearFile();
            } else {
                singleFileManager.setFile(institution);
            }
        }
    }

    /* ── Multi-file block ──────────────────────────────────────────── */

    private VerticalLayout buildMultiFileBlock() {
        VerticalLayout block = subSectionWrapper(
                I18n.t("administration.institution.field.additionalFiles"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("administration.institution.helper.additionalFiles"));
        help.addClassName("edyra-strategic-administration-panels-general-settings-panel-help-7964932");
        block.add(help);

        additionalFilesManager = AdditionalFilesManager.<InstitutionLinkedFileDto>empty()
                .dropLabel(I18n.t("administration.institution.upload.multi"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .categoryEditor(fileCategoryEditor())
                .downloader((fileId, version) -> service.download(institution.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(institution.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            service.deleteAdditionalFile(institution.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(institution::setAdditionalFiles)
                .build();

        block.add(additionalFilesManager);
        return block;
    }

    private void loadExistingFiles() {
        InstitutionDto source = institution;
        boolean needsReload = institution != null
                && institution.getId() != null
                && (institution.getAdditionalFiles() == null
                || institution.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(institution.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full institution {}", institution.getId(), ex);
            }
        }

        additionalFilesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }

    /* ══════════════════════════════════════════════════════════════════
     * File category editor (annex-backed)
     * ══════════════════════════════════════════════════════════════════ */

    /**
     * Resolves {@link AnnexServiceApi} on first use; a failure here degrades
     * the file-category cells to plain text fields rather than breaking the
     * whole panel.
     */
    private AnnexServiceApi annexService() {
        if (annexServiceApi == null) {
            try {
                annexServiceApi = SpringContextUtil.getBean(AnnexServiceApi.class);
            } catch (Exception e) {
                log.warn("AnnexServiceApi unavailable; institution file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row (primary
     * document and additional files) into an annex-backed picker fed from
     * {@value #INSTITUTION_FILE_CATEGORY_TABLE}. Free text is allowed: a value
     * not already in the annex is inserted with the current UI language (see
     * {@link AnnexPickers}).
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
                    INSTITUTION_FILE_CATEGORY_TABLE,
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

    /* ══════════════════════════════════════════════════════════════════
     * Sub-section wrapper (nested inside Files section)
     * ══════════════════════════════════════════════════════════════════ */

    private VerticalLayout subSectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.addClassName("institution-file-block");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("edyra-strategic-administration-panels-general-settings-panel-ic-c457bbe");

        Span title = new Span(ic, new Span(" " + titleText));
        title.addClassName("edyra-strategic-administration-panels-general-settings-panel-title-59a595b");

        wrap.add(title);
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════════
     * Modern section card (icon chip + title + responsive form)
     * ══════════════════════════════════════════════════════════════════ */

    private Div createSection(String titleKey, VaadinIcon icon, Field[] fields) {
        Div section = createEmptySection(titleKey, icon);

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 2),
                new FormLayout.ResponsiveStep("1100px", 3)
        );
        form.setWidthFull();
        form.addClassName("admin-section__form");

        for (Field f : fields) {
            form.add(f.component());
            if (f.colspan() > 1) {
                form.setColspan(f.component(), f.colspan());
            }
        }

        section.add(form);
        return section;
    }

    private Div createEmptySection(String titleKey, VaadinIcon icon) {
        Div section = new Div();
        section.addClassName("admin-section");
        section.setWidthFull();
        section.addClassName("edyra-strategic-administration-panels-general-settings-panel-section-8942a90");

        Div header = new Div();
        header.addClassName("admin-section__header");
        header.addClassName("edyra-strategic-administration-panels-general-settings-panel-header-601003c");

        /* Icon chip */
        Icon chipIcon = icon.create();
        chipIcon.setSize("16px");

        Div iconChip = new Div(chipIcon);
        iconChip.addClassName("edyra-strategic-administration-panels-general-settings-panel-icon-chip-12b1db2");

        H4 title = new H4(I18n.t(titleKey));
        title.addClassName("admin-section__title");
        title.addClassName(LumoUtility.Margin.NONE);
        title.addClassName("edyra-strategic-administration-panels-general-settings-panel-title-b6c82d9");

        header.add(iconChip, title);
        section.add(header);
        return section;
    }

    // ==================================================================
    // Binding
    // ==================================================================
    private void bindFields() {
        // ── Root InstitutionDto fields ──────────────────────────────
        binder.forField(activeCheck)
                .bind(dto -> dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED,
                        (dto, value) -> dto.setStatus(value ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED));

        // ── Identity (profile) ──────────────────────────────────────
        bindProfile(binder.forField(legalNameField)
                        .asRequired(I18n.t("administration.institution.error.legalNameRequired")),
                InstitutionProfileDto::getLegalName, InstitutionProfileDto::setLegalName);
        bindProfile(binder.forField(displayNameField),
                InstitutionProfileDto::getDisplayName, InstitutionProfileDto::setDisplayName);
        bindProfile(binder.forField(shortNameField),
                InstitutionProfileDto::getShortName, InstitutionProfileDto::setShortName);
        bindProfile(binder.forField(institutionTypeCombo),
                InstitutionProfileDto::getInstitutionType, InstitutionProfileDto::setInstitutionType);
        bindProfile(binder.forField(fundingTypeCombo),
                InstitutionProfileDto::getFundingType, InstitutionProfileDto::setFundingType);
        bindProfile(binder.forField(legalFormField),
                InstitutionProfileDto::getLegalForm, InstitutionProfileDto::setLegalForm);
        bindProfile(binder.forField(registrationNumberField),
                InstitutionProfileDto::getRegistrationNumber, InstitutionProfileDto::setRegistrationNumber);
        bindProfile(binder.forField(taxIdentifierField),
                InstitutionProfileDto::getTaxIdentifier, InstitutionProfileDto::setTaxIdentifier);
        bindProfile(binder.forField(accreditationBodyField),
                InstitutionProfileDto::getAccreditationBody, InstitutionProfileDto::setAccreditationBody);
        bindProfile(binder.forField(descriptionArea),
                InstitutionProfileDto::getDescription, InstitutionProfileDto::setDescription);
        bindProfile(binder.forField(foundedYearField),
                InstitutionProfileDto::getFoundedYear, InstitutionProfileDto::setFoundedYear);
        bindProfile(binder.forField(establishedDatePicker),
                InstitutionProfileDto::getEstablishedDate, InstitutionProfileDto::setEstablishedDate);

        // ── Address ─────────────────────────────────────────────────
        bindProfile(binder.forField(campusNameField),
                InstitutionProfileDto::getCampusName, InstitutionProfileDto::setCampusName);
        bindProfile(binder.forField(addressLine1Field),
                InstitutionProfileDto::getAddressLine1, InstitutionProfileDto::setAddressLine1);
        bindProfile(binder.forField(addressLine2Field),
                InstitutionProfileDto::getAddressLine2, InstitutionProfileDto::setAddressLine2);
        bindProfile(binder.forField(cityField),
                InstitutionProfileDto::getCity, InstitutionProfileDto::setCity);
        bindProfile(binder.forField(stateField),
                InstitutionProfileDto::getState, InstitutionProfileDto::setState);
        bindProfile(binder.forField(postalCodeField),
                InstitutionProfileDto::getPostalCode, InstitutionProfileDto::setPostalCode);
        bindProfile(binder.forField(countryField),
                InstitutionProfileDto::getCountry, InstitutionProfileDto::setCountry);
        bindProfile(binder.forField(latitudeField),
                InstitutionProfileDto::getLatitude, InstitutionProfileDto::setLatitude);
        bindProfile(binder.forField(longitudeField),
                InstitutionProfileDto::getLongitude, InstitutionProfileDto::setLongitude);

        // ── Contact ─────────────────────────────────────────────────
        bindProfile(binder.forField(phoneField)
                        .withValidator(CommonValidators.phone("Invalid phone number")),
                InstitutionProfileDto::getPhone, InstitutionProfileDto::setPhone);
        bindProfile(binder.forField(phoneAltField)
                        .withValidator(CommonValidators.phone("Invalid phone number")),
                InstitutionProfileDto::getPhoneAlt, InstitutionProfileDto::setPhoneAlt);
        bindProfile(binder.forField(faxField),
                InstitutionProfileDto::getFax, InstitutionProfileDto::setFax);
        bindProfile(binder.forField(contactEmailField)
                        .withValidator(CommonValidators.email("Invalid email address")),
                InstitutionProfileDto::getContactEmail, InstitutionProfileDto::setContactEmail);
        bindProfile(binder.forField(emailAltField)
                        .withValidator(CommonValidators.email("Invalid email address")),
                InstitutionProfileDto::getEmailAlt, InstitutionProfileDto::setEmailAlt);
        bindProfile(binder.forField(websiteField)
                        .withValidator(urlValidator(true)),
                InstitutionProfileDto::getWebsite, InstitutionProfileDto::setWebsite);
        bindProfile(binder.forField(facebookUrlField)
                        .withValidator(urlValidator(false)),
                InstitutionProfileDto::getFacebookUrl, InstitutionProfileDto::setFacebookUrl);
        bindProfile(binder.forField(twitterUrlField)
                        .withValidator(urlValidator(false)),
                InstitutionProfileDto::getTwitterUrl, InstitutionProfileDto::setTwitterUrl);
        bindProfile(binder.forField(linkedinUrlField)
                        .withValidator(urlValidator(false)),
                InstitutionProfileDto::getLinkedinUrl, InstitutionProfileDto::setLinkedinUrl);
        bindProfile(binder.forField(instagramUrlField)
                        .withValidator(urlValidator(false)),
                InstitutionProfileDto::getInstagramUrl, InstitutionProfileDto::setInstagramUrl);

        // ── Leadership ──────────────────────────────────────────────
        bindProfile(binder.forField(principalNameField),
                InstitutionProfileDto::getPrincipalName, InstitutionProfileDto::setPrincipalName);
        bindProfile(binder.forField(principalEmailField)
                        .withValidator(CommonValidators.email("Invalid email address")),
                InstitutionProfileDto::getPrincipalEmail, InstitutionProfileDto::setPrincipalEmail);
        bindProfile(binder.forField(principalPhoneField)
                        .withValidator(CommonValidators.phone("Invalid phone number")),
                InstitutionProfileDto::getPrincipalPhone, InstitutionProfileDto::setPrincipalPhone);
        bindProfile(binder.forField(vicePrincipalNameField),
                InstitutionProfileDto::getVicePrincipalName, InstitutionProfileDto::setVicePrincipalName);
        bindProfile(binder.forField(vicePrincipalEmailField)
                        .withValidator(CommonValidators.email("Invalid email address")),
                InstitutionProfileDto::getVicePrincipalEmail, InstitutionProfileDto::setVicePrincipalEmail);
        bindProfile(binder.forField(vicePrincipalPhoneField)
                        .withValidator(CommonValidators.phone("Invalid phone number")),
                InstitutionProfileDto::getVicePrincipalPhone, InstitutionProfileDto::setVicePrincipalPhone);
        bindProfile(binder.forField(academicDirectorNameField),
                InstitutionProfileDto::getAcademicDirectorName, InstitutionProfileDto::setAcademicDirectorName);

        // ── Academic ────────────────────────────────────────────────
        binder.forField(academicLevelsCombo)
                .bind(
                        dto -> {
                            InstitutionProfileDto p = dto.getInstitutionProfile();
                            return (p == null || p.getAcademicLevels() == null)
                                    ? new HashSet<>()
                                    : new HashSet<>(p.getAcademicLevels());
                        },
                        (dto, value) -> {
                            InstitutionProfileDto p = ensureProfile(dto);
                            p.setAcademicLevels(value == null ? new ArrayList<>() : new ArrayList<>(value));
                        });

        bindProfile(binder.forField(studentCountField),
                InstitutionProfileDto::getStudentCount, InstitutionProfileDto::setStudentCount);
        bindProfile(binder.forField(teacherCountField),
                InstitutionProfileDto::getTeacherCount, InstitutionProfileDto::setTeacherCount);
        bindProfile(binder.forField(staffCountField),
                InstitutionProfileDto::getStaffCount, InstitutionProfileDto::setStaffCount);
        bindProfile(binder.forField(maxStudentCapacityField),
                InstitutionProfileDto::getMaxStudentCapacity, InstitutionProfileDto::setMaxStudentCapacity);
        bindProfile(binder.forField(openingHoursField),
                InstitutionProfileDto::getOpeningHours, InstitutionProfileDto::setOpeningHours);
        bindProfile(binder.forField(currentSchoolYearCodeField),
                InstitutionProfileDto::getCurrentSchoolYearCode, InstitutionProfileDto::setCurrentSchoolYearCode);
        bindProfile(binder.forField(currentAcademicPeriodCodeField),
                InstitutionProfileDto::getCurrentAcademicPeriodCode, InstitutionProfileDto::setCurrentAcademicPeriodCode);
        bindProfile(binder.forField(gradingSystemCombo),
                InstitutionProfileDto::getGradingSystem, InstitutionProfileDto::setGradingSystem);
        bindProfile(binder.forField(passingGradeField)
                        .withValidator(new IntegerRangeValidator(
                                I18n.t("administration.institution.error.passingGrade.range"), 0, 100)),
                InstitutionProfileDto::getPassingGrade, InstitutionProfileDto::setPassingGrade);
        bindProfile(binder.forField(maxGradeField)
                        .withValidator(new IntegerRangeValidator(
                                I18n.t("administration.institution.error.maxGrade.range"), 0, 100)),
                InstitutionProfileDto::getMaxGrade, InstitutionProfileDto::setMaxGrade);

        // ── Localization ────────────────────────────────────────────
        bindProfile(binder.forField(defaultLanguageCombo),
                InstitutionProfileDto::getDefaultLanguage, InstitutionProfileDto::setDefaultLanguage);
        bindProfile(binder.forField(timezoneCombo),
                InstitutionProfileDto::getTimezone, InstitutionProfileDto::setTimezone);
        bindProfile(binder.forField(dateFormatCombo),
                InstitutionProfileDto::getDateFormat, InstitutionProfileDto::setDateFormat);
        bindProfile(binder.forField(currencyCombo),
                InstitutionProfileDto::getCurrency, InstitutionProfileDto::setCurrency);
        bindProfile(binder.forField(numeralSystemCombo),
                InstitutionProfileDto::getNumeralSystem, InstitutionProfileDto::setNumeralSystem);

        // ── Theme / colors ──────────────────────────────────────────
        bindProfile(binder.forField(faviconUrlField),
                InstitutionProfileDto::getFaviconUrl, InstitutionProfileDto::setFaviconUrl);
        bindProfile(binder.forField(primaryHexColorPicker),
                InstitutionProfileDto::getPrimaryColor, InstitutionProfileDto::setPrimaryColor);
        bindProfile(binder.forField(secondaryHexColorPicker),
                InstitutionProfileDto::getSecondaryColor, InstitutionProfileDto::setSecondaryColor);
        bindProfile(binder.forField(loginBackgroundImageField),
                InstitutionProfileDto::getLoginBackgroundImage, InstitutionProfileDto::setLoginBackgroundImage);
        bindProfile(binder.forField(showPoweredByCheck),
                InstitutionProfileDto::isShowPoweredBy, InstitutionProfileDto::setShowPoweredBy);

        // ── Maintenance ─────────────────────────────────────────────
        bindProfile(binder.forField(maintenanceModeCheck),
                InstitutionProfileDto::isMaintenanceMode, InstitutionProfileDto::setMaintenanceMode);
        bindProfile(binder.forField(maintenanceMessageArea),
                InstitutionProfileDto::getMaintenanceMessage, InstitutionProfileDto::setMaintenanceMessage);
    }

    // ==================================================================
    // Save / Discard
    // ==================================================================
    private void onSave() {
        if (!binder.writeBeanIfValid(institution)) {
            Notification.show(I18n.t("administration.institution.save.invalid"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return;
        }

        try {
            /* 1. Save institution (create or update) */
            ResponseEntity<InstitutionDto> response = (institution.getId() == null)
                    ? service.create(institution)
                    : service.update(institution.getId(), institution);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("HTTP " + response.getStatusCode());
            }
            if (response.getBody() != null) {
                copyInto(response.getBody(), institution);
            }
            // amounts are displayed with the saved currency from now on
            if (institution.getInstitutionProfile() != null) {
                StudioMoney.use(institution.getInstitutionProfile().getCurrency());
                eu.isygoit.ui.edyra.studio.i18n.InstitutionDefaults.saved(institution.getInstitutionProfile());
            }

            Long institutionId = institution.getId();
            int failures = 0;

            /* 2. Logo upload */
            if (selectedLogoFile != null && institutionId != null) {
                try {
                    ResponseEntity<InstitutionDto> logoResp =
                            service.uploadImage(institutionId, selectedLogoFile);
                    if (!logoResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        Notification.show(
                                        I18n.t("administration.institution.logo.error",
                                                "HTTP " + logoResp.getStatusCode()),
                                        5000, Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    } else if (logoResp.getBody() != null) {
                        institution.setImagePath(logoResp.getBody().getImagePath());
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Logo upload failed for institution {}", institutionId, ex);
                    Notification.show(
                                    I18n.t("administration.institution.logo.error", ex.getMessage()),
                                    5000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            }

            /* 2b. Logo removal */
            if (logoMarkedForRemoval && selectedLogoFile == null && institutionId != null) {
                try {
                    ResponseEntity<Boolean> delResp = service.deleteImage(institutionId);
                    if (delResp.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(delResp.getBody())) {
                        institution.setImagePath(null);
                    } else {
                        failures++;
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Logo delete failed for institution {}", institutionId, ex);
                    Notification.show(
                                    I18n.t("administration.institution.logo.error", ex.getMessage()),
                                    5000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            }

            /* 3. Single file — delete when flagged, then upload if a new one is staged */
            if (singleFileManager.isMarkedForDeletion()
                    && singleFileManager.getPendingFile() == null && institutionId != null) {
                try {
                    service.deleteFile(institutionId);
                    institution.setOriginalFileName(null);
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file delete failed for institution {}", institutionId, ex);
                }
            }
            if (singleFileManager.getPendingFile() != null && institutionId != null) {
                try {
                    ResponseEntity<InstitutionDto> fileResp =
                            service.uploadFile(institutionId,
                                    singleFileManager.getPendingFile().toMultipartFile());
                    singleFileManager.getPendingFile().storeSingleCategory(cat -> service.updateFileCategory(institutionId, cat));
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        Notification.show(
                                        I18n.t("administration.institution.file.error",
                                                "HTTP " + fileResp.getStatusCode()),
                                        5000, Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    } else if (fileResp.getBody() != null) {
                        institution.setOriginalFileName(fileResp.getBody().getOriginalFileName());
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for institution {}", institutionId, ex);
                    Notification.show(
                                    I18n.t("administration.institution.file.error", ex.getMessage()),
                                    5000, Notification.Position.BOTTOM_END)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            }

            /* 4. Multi-file (staged) */
            if (institutionId != null && additionalFilesManager != null) {
                for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
                    try {
                        ResponseEntity<List<InstitutionLinkedFileDto>> upResp =
                                service.uploadAdditionalFile(institutionId, pending.toMultipartFile());
                        pending.storeCategory(upResp, (fid, cat) -> service.updateAdditionalFileCategory(institutionId, fid, cat));
                        if (!upResp.getStatusCode().is2xxSuccessful()) {
                            failures++;
                            Notification.show(
                                            I18n.t("administration.institution.upload.error",
                                                    "HTTP " + upResp.getStatusCode()),
                                            5000, Notification.Position.BOTTOM_END)
                                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        }
                    } catch (Exception ex) {
                        failures++;
                        log.error("Multi-file upload failed for institution {}", institutionId, ex);
                        Notification.show(
                                        I18n.t("administration.institution.upload.error", ex.getMessage()),
                                        5000, Notification.Position.BOTTOM_END)
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    }
                }
                additionalFilesManager.clearPendingFiles();
                // the list held by the DTO predates the uploads: drop it so the server list is fetched again
                institution.setAdditionalFiles(null);
            }

            /* 5. Reset staged media, rehydrate from updated DTO */
            selectedLogoFile = null;
            binder.readBean(institution);
            hydrateLogoFromDto();
            renderExistingSingleFile();
            loadExistingFiles();

            if (failures == 0) {
                Notification.show(I18n.t("administration.institution.save.success"),
                                3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } else {
                Notification.show(
                                I18n.t("administration.institution.save.success.with.warnings", failures),
                                5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
            }
        } catch (Exception e) {
            log.error("Failed to save institution", e);
            Notification.show(I18n.t("administration.institution.save.error", e.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void onDiscard() {
        if (institution.getId() != null) {
            ResponseEntity<InstitutionDto> response = service.findById(institution.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                copyInto(response.getBody(), institution);
            }
        }
        binder.readBean(institution);

        // reset staged state
        selectedLogoFile = null;
        hydrateLogoFromDto();
        renderExistingSingleFile();
        loadExistingFiles();

        Notification.show(I18n.t("administration.institution.discard.success"),
                3000, Notification.Position.BOTTOM_END);
    }

    /**
     * Binds a Vaadin field to a nested {@link InstitutionProfileDto} property, null-safely.
     */
    private <T> void bindProfile(Binder.BindingBuilder<InstitutionDto, T> builder,
                                 Function<InstitutionProfileDto, T> getter,
                                 BiConsumer<InstitutionProfileDto, T> setter) {
        builder.bind(
                dto -> {
                    InstitutionProfileDto p = dto.getInstitutionProfile();
                    return p == null ? null : getter.apply(p);
                },
                (dto, value) -> setter.accept(ensureProfile(dto), value));
    }

    private InstitutionProfileDto ensureProfile(InstitutionDto dto) {
        InstitutionProfileDto p = dto.getInstitutionProfile();
        if (p == null) {
            p = new InstitutionProfileDto();
            p.setAcademicLevels(new ArrayList<>());
            dto.setInstitutionProfile(p);
        }
        return p;
    }

    /**
     * In-place copy so the shared reference stays stable across rebuilds.
     */
    private void copyInto(InstitutionDto src, InstitutionDto dst) {
        if (src == null || dst == null) return;
        dst.setId(src.getId());
        dst.setCode(src.getCode());
        dst.setStatus(src.getStatus());
        dst.setImagePath(src.getImagePath());
        dst.setOriginalFileName(src.getOriginalFileName());
        dst.setAdditionalFiles(src.getAdditionalFiles());

        InstitutionProfileDto sp = src.getInstitutionProfile();
        if (sp == null) {
            dst.setInstitutionProfile(null);
            return;
        }
        InstitutionProfileDto dp = dst.getInstitutionProfile();
        if (dp == null) {
            dp = new InstitutionProfileDto();
            dst.setInstitutionProfile(dp);
        }
        dp.setId(sp.getId());
        dp.setLegalName(sp.getLegalName());
        dp.setDisplayName(sp.getDisplayName());
        dp.setShortName(sp.getShortName());
        dp.setInstitutionType(sp.getInstitutionType());
        dp.setFundingType(sp.getFundingType());
        dp.setLegalForm(sp.getLegalForm());
        dp.setRegistrationNumber(sp.getRegistrationNumber());
        dp.setTaxIdentifier(sp.getTaxIdentifier());
        dp.setAccreditationBody(sp.getAccreditationBody());
        dp.setDescription(sp.getDescription());
        dp.setFoundedYear(sp.getFoundedYear());
        dp.setEstablishedDate(sp.getEstablishedDate());

        dp.setCampusName(sp.getCampusName());
        dp.setAddressLine1(sp.getAddressLine1());
        dp.setAddressLine2(sp.getAddressLine2());
        dp.setCity(sp.getCity());
        dp.setState(sp.getState());
        dp.setPostalCode(sp.getPostalCode());
        dp.setCountry(sp.getCountry());
        dp.setLatitude(sp.getLatitude());
        dp.setLongitude(sp.getLongitude());

        dp.setPhone(sp.getPhone());
        dp.setPhoneAlt(sp.getPhoneAlt());
        dp.setFax(sp.getFax());
        dp.setContactEmail(sp.getContactEmail());
        dp.setEmailAlt(sp.getEmailAlt());
        dp.setWebsite(sp.getWebsite());
        dp.setFacebookUrl(sp.getFacebookUrl());
        dp.setTwitterUrl(sp.getTwitterUrl());
        dp.setLinkedinUrl(sp.getLinkedinUrl());
        dp.setInstagramUrl(sp.getInstagramUrl());

        dp.setPrincipalName(sp.getPrincipalName());
        dp.setPrincipalEmail(sp.getPrincipalEmail());
        dp.setPrincipalPhone(sp.getPrincipalPhone());
        dp.setVicePrincipalName(sp.getVicePrincipalName());
        dp.setVicePrincipalEmail(sp.getVicePrincipalEmail());
        dp.setVicePrincipalPhone(sp.getVicePrincipalPhone());
        dp.setAcademicDirectorName(sp.getAcademicDirectorName());

        dp.setAcademicLevels(sp.getAcademicLevels() == null
                ? new ArrayList<>()
                : new ArrayList<>(sp.getAcademicLevels()));
        dp.setStudentCount(sp.getStudentCount());
        dp.setTeacherCount(sp.getTeacherCount());
        dp.setStaffCount(sp.getStaffCount());
        dp.setMaxStudentCapacity(sp.getMaxStudentCapacity());
        dp.setOpeningHours(sp.getOpeningHours());

        dp.setCurrentSchoolYearCode(sp.getCurrentSchoolYearCode());
        dp.setCurrentAcademicPeriodCode(sp.getCurrentAcademicPeriodCode());
        dp.setGradingSystem(sp.getGradingSystem());
        dp.setPassingGrade(sp.getPassingGrade());
        dp.setMaxGrade(sp.getMaxGrade());

        dp.setDefaultLanguage(sp.getDefaultLanguage());
        dp.setTimezone(sp.getTimezone());
        dp.setDateFormat(sp.getDateFormat());
        dp.setCurrency(sp.getCurrency());
        dp.setNumeralSystem(sp.getNumeralSystem());

        dp.setLogoUrl(sp.getLogoUrl());
        dp.setFaviconUrl(sp.getFaviconUrl());
        dp.setPrimaryColor(sp.getPrimaryColor());
        dp.setSecondaryColor(sp.getSecondaryColor());
        dp.setLoginBackgroundImage(sp.getLoginBackgroundImage());
        dp.setShowPoweredBy(sp.isShowPoweredBy());

        dp.setMaintenanceMode(sp.isMaintenanceMode());
        dp.setMaintenanceMessage(sp.getMaintenanceMessage());
    }

    // ==================================================================
    // Field descriptor for section builder
    // ==================================================================
    private record Field(Component component, int colspan) {
    }
}