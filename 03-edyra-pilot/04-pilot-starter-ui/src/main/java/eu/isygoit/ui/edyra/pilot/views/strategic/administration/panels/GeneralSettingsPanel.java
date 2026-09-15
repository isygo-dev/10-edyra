package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.InstitutionServiceApi;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.HexColorPicker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

@Slf4j
public class GeneralSettingsPanel extends VerticalLayout {

    // ==================================================================
    // Services & state
    // ==================================================================
    private final InstitutionServiceApi service;
    private final InstitutionDto institution;
    private final Binder<InstitutionDto> binder = new Binder<>(InstitutionDto.class);

    // ─── Identity ─────────────────────────────────────────────────────
    private TextField codeField;
    private Checkbox activeCheck;
    private TextField legalNameField;
    private TextField displayNameField;
    private TextField shortNameField;
    private TextField institutionCodeField;
    private ComboBox<String> institutionTypeCombo;
    private ComboBox<String> fundingTypeCombo;
    private TextField legalFormField;
    private TextField registrationNumberField;
    private TextField taxIdentifierField;
    private TextField accreditationBodyField;
    private TextArea  descriptionArea;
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
    private TextField phoneField;
    private TextField phoneAltField;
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
    private TextField principalPhoneField;
    private TextField vicePrincipalNameField;
    private EmailField vicePrincipalEmailField;
    private TextField vicePrincipalPhoneField;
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
    private ComboBox<String> timezoneCombo;
    private ComboBox<String> dateFormatCombo;

    // ─── Branding ─────────────────────────────────────────────────────
    private TextField logoUrlField;
    private TextField faviconUrlField;
    private HexColorPicker primaryHexColorPicker;
    private HexColorPicker secondaryHexColorPicker;
    private TextField loginBackgroundImageField;
    private Checkbox showPoweredByCheck;

    // ─── Maintenance ──────────────────────────────────────────────────
    private Checkbox maintenanceModeCheck;
    private TextArea maintenanceMessageArea;

    // ==================================================================
    // Constructor
    // ==================================================================
    public GeneralSettingsPanel(InstitutionServiceApi service) {
        this.service = service;

        setPadding(false);
        // Vertical rhythm comes from .admin-panel's gap so it can tighten on
        // small screens; Vaadin's spacing token is fixed.
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");
        addClassName("institution-panel");

        this.institution = loadOrCreateInstitution();

        buildForm();
        bindFields();
        binder.readBean(institution);
    }

    /** Public API for the parent view to reload from the backend. */
    public void refresh() {
        InstitutionDto fresh = loadOrCreateInstitution();
        copyInto(fresh, institution);
        binder.readBean(institution);
    }

    // ==================================================================
    // Load / Create via the service interface
    // ==================================================================
    private InstitutionDto loadOrCreateInstitution() {
        // 1) Try to read the first existing institution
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

        // 2) Nothing yet → create a default record
        InstitutionDto seed = InstitutionDto.builder()
                .code("INST-001")
                .active(true)
                .institutionProfile(InstitutionProfileDto.builder()
                        .academicLevels(new ArrayList<>())
                        .build())
                .build();
        ResponseEntity<InstitutionDto> created = service.create(seed);
        if (created.getStatusCode().is2xxSuccessful() && created.getBody() != null) {
            InstitutionDto dto = created.getBody();
            if (dto.getInstitutionProfile() == null) {
                dto.setInstitutionProfile(new InstitutionProfileDto());
            }
            return dto;
        }

        // 3) Fallback
        log.warn("Could not load or create Institution via API; using in-memory default");
        InstitutionDto dto = seed;
        dto.setId(1L);
        return dto;
    }

    // ==================================================================
    // Form construction
    // ==================================================================
    private void buildForm() {
        // ── Identity ────────────────────────────────────────────────
        codeField = new TextField(I18n.t("administration.institution.field.code"));
        codeField.setRequired(true);
        codeField.setPlaceholder("INST-001");

        activeCheck = new Checkbox(I18n.t("administration.institution.field.active"));

        legalNameField = new TextField(I18n.t("administration.institution.field.legalName"));
        legalNameField.setPlaceholder(I18n.t("administration.institution.helper.legalName"));

        displayNameField = new TextField(I18n.t("administration.institution.field.displayName"));
        shortNameField = new TextField(I18n.t("administration.institution.field.shortName"));
        shortNameField.setMaxLength(20);

        institutionCodeField = new TextField(I18n.t("administration.institution.field.institutionCode"));

        institutionTypeCombo = new ComboBox<>(I18n.t("administration.institution.field.institutionType"));
        institutionTypeCombo.setItems("NURSERY", "PRIMARY_SCHOOL", "MIDDLE_SCHOOL",
                "HIGH_SCHOOL", "UNIVERSITY", "VOCATIONAL", "OTHER");

        fundingTypeCombo = new ComboBox<>(I18n.t("administration.institution.field.fundingType"));
        fundingTypeCombo.setItems("PUBLIC", "PRIVATE", "MIXED", "CHARTER");

        legalFormField = new TextField(I18n.t("administration.institution.field.legalForm"));
        legalFormField.setPlaceholder("EPLE, SARL, ASSOCIATION…");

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

        Div identitySection = createSection("administration.institution.section.identity",
                VaadinIcon.BUILDING, new Field[]{
                        field(codeField), field(activeCheck),
                        wide(legalNameField, 2),
                        field(displayNameField), field(shortNameField), field(institutionCodeField),
                        field(institutionTypeCombo), field(fundingTypeCombo), field(legalFormField),
                        field(registrationNumberField), field(taxIdentifierField), field(accreditationBodyField),
                        wide(descriptionArea, 3),
                        field(foundedYearField), field(establishedDatePicker)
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
                        wide(campusNameField, 3),
                        wide(addressLine1Field, 2), field(postalCodeField),
                        wide(addressLine2Field, 2), field(cityField),
                        field(stateField), field(countryField),
                        field(latitudeField), field(longitudeField)
                });

        // ── Contact ─────────────────────────────────────────────────
        phoneField = new TextField(I18n.t("administration.institution.field.phone"));
        phoneAltField = new TextField(I18n.t("administration.institution.field.phoneAlt"));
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
        principalPhoneField = new TextField(I18n.t("administration.institution.field.principalPhone"));
        vicePrincipalNameField = new TextField(I18n.t("administration.institution.field.vicePrincipalName"));
        vicePrincipalEmailField = new EmailField(I18n.t("administration.institution.field.vicePrincipalEmail"));
        vicePrincipalPhoneField = new TextField(I18n.t("administration.institution.field.vicePrincipalPhone"));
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

        passingGradeField = new IntegerField(I18n.t("administration.institution.field.passingGrade"));
        passingGradeField.setMin(0);
        passingGradeField.setMax(100);

        maxGradeField = new IntegerField(I18n.t("administration.institution.field.maxGrade"));
        maxGradeField.setMin(0);
        maxGradeField.setMax(100);

        Div academicSection = createSection("administration.institution.section.academic",
                VaadinIcon.ACADEMY_CAP, new Field[]{
                        wide(academicLevelsCombo, 3),
                        field(studentCountField), field(teacherCountField), field(staffCountField),
                        field(maxStudentCapacityField), field(openingHoursField),
                        field(currentSchoolYearCodeField), field(currentAcademicPeriodCodeField),
                        field(gradingSystemCombo), field(passingGradeField), field(maxGradeField)
                });

        // ── Localization ────────────────────────────────────────────
        defaultLanguageCombo = new ComboBox<>(I18n.t("administration.institution.field.defaultLanguage"));
        defaultLanguageCombo.setItems("fr", "en", "es", "de", "it", "pt", "ar");

        timezoneCombo = new ComboBox<>(I18n.t("administration.institution.field.timezone"));
        timezoneCombo.setItems("Europe/Paris", "Europe/London", "Europe/Berlin",
                "America/New_York", "America/Los_Angeles", "Asia/Tokyo",
                "Asia/Dubai", "Africa/Tunis", "Australia/Sydney");

        dateFormatCombo = new ComboBox<>(I18n.t("administration.institution.field.dateFormat"));
        dateFormatCombo.setItems("DD/MM/YYYY", "MM/DD/YYYY", "YYYY-MM-DD");

        Div localizationSection = createSection("administration.institution.section.localization",
                VaadinIcon.GLOBE, new Field[]{
                        field(defaultLanguageCombo), field(timezoneCombo), field(dateFormatCombo)
                });

        // ── Branding ────────────────────────────────────────────────
        logoUrlField = new TextField(I18n.t("administration.institution.field.logoUrl"));
        logoUrlField.setPlaceholder("/images/logo.png");

        faviconUrlField = new TextField(I18n.t("administration.institution.field.faviconUrl"));
        faviconUrlField.setPlaceholder("/images/favicon.ico");

        primaryHexColorPicker = new HexColorPicker(I18n.t("administration.institution.field.primaryColor"));
        primaryHexColorPicker.setHelperText(I18n.t("administration.institution.helper.colorFormat"));

        secondaryHexColorPicker = new HexColorPicker(I18n.t("administration.institution.field.secondaryColor"));
        secondaryHexColorPicker.setHelperText(I18n.t("administration.institution.helper.colorFormat"));

        loginBackgroundImageField = new TextField(I18n.t("administration.institution.field.loginBackgroundImage"));
        loginBackgroundImageField.setPlaceholder("/images/login-bg.jpg");

        showPoweredByCheck = new Checkbox(I18n.t("administration.institution.field.showPoweredBy"));

        Div brandingSection = createSection("administration.institution.section.branding",
                VaadinIcon.PALETTE, new Field[]{
                        field(logoUrlField), field(faviconUrlField), field(loginBackgroundImageField),
                        field(primaryHexColorPicker), field(secondaryHexColorPicker),
                        wide(showPoweredByCheck, 1)
                });

        // ── Maintenance ─────────────────────────────────────────────
        maintenanceModeCheck = new Checkbox(I18n.t("administration.institution.field.maintenanceMode"));

        maintenanceMessageArea = new TextArea(I18n.t("administration.institution.field.maintenanceMessage"));
        maintenanceMessageArea.setMinHeight("80px");
        maintenanceMessageArea.setMaxLength(500);

        Div maintenanceSection = createSection("administration.institution.section.maintenance",
                VaadinIcon.TOOLS, new Field[]{
                        field(maintenanceModeCheck),
                        wide(maintenanceMessageArea, 3)
                });

        // ── Save bar ────────────────────────────────────────────────
        Button discardButton = new Button(I18n.t("administration.institution.button.discard"),
                VaadinIcon.REFRESH.create());
        discardButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        discardButton.addClickListener(e -> onDiscard());

        Button saveButton = new Button(I18n.t("administration.institution.button.save"),
                VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> onSave());

        // Sticks to the bottom of the viewport while the (very long) form is
        // scrolled — see .admin-save-bar. Padding/gap live there too.
        HorizontalLayout saveBar = new HorizontalLayout(discardButton, saveButton);
        saveBar.setWidthFull();
        saveBar.setSpacing(false);
        saveBar.setPadding(false);
        saveBar.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        saveBar.addClassName("admin-save-bar");

        add(identitySection, addressSection, contactSection, leadershipSection,
                academicSection, localizationSection, brandingSection, maintenanceSection,
                saveBar);
    }

    // ==================================================================
    // Binding
    // ==================================================================
    private void bindFields() {
        // ── Root InstitutionDto fields ──────────────────────────────
        binder.forField(codeField)
                .asRequired(I18n.t("administration.institution.error.codeRequired"))
                .bind(InstitutionDto::getCode, InstitutionDto::setCode);
        binder.forField(activeCheck)
                .bind(dto -> Boolean.TRUE.equals(dto.getActive()),
                        InstitutionDto::setActive);

        // ── Identity (profile) ──────────────────────────────────────
        bindProfile(binder.forField(legalNameField)
                        .asRequired(I18n.t("administration.institution.error.legalNameRequired")),
                InstitutionProfileDto::getLegalName, InstitutionProfileDto::setLegalName);
        bindProfile(binder.forField(displayNameField),
                InstitutionProfileDto::getDisplayName, InstitutionProfileDto::setDisplayName);
        bindProfile(binder.forField(shortNameField),
                InstitutionProfileDto::getShortName, InstitutionProfileDto::setShortName);
        bindProfile(binder.forField(institutionCodeField),
                InstitutionProfileDto::getInstitutionCode, InstitutionProfileDto::setInstitutionCode);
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
        bindProfile(binder.forField(phoneField),
                InstitutionProfileDto::getPhone, InstitutionProfileDto::setPhone);
        bindProfile(binder.forField(phoneAltField),
                InstitutionProfileDto::getPhoneAlt, InstitutionProfileDto::setPhoneAlt);
        bindProfile(binder.forField(faxField),
                InstitutionProfileDto::getFax, InstitutionProfileDto::setFax);
        bindProfile(binder.forField(contactEmailField),
                InstitutionProfileDto::getContactEmail, InstitutionProfileDto::setContactEmail);
        bindProfile(binder.forField(emailAltField),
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
        bindProfile(binder.forField(principalEmailField),
                InstitutionProfileDto::getPrincipalEmail, InstitutionProfileDto::setPrincipalEmail);
        bindProfile(binder.forField(principalPhoneField),
                InstitutionProfileDto::getPrincipalPhone, InstitutionProfileDto::setPrincipalPhone);
        bindProfile(binder.forField(vicePrincipalNameField),
                InstitutionProfileDto::getVicePrincipalName, InstitutionProfileDto::setVicePrincipalName);
        bindProfile(binder.forField(vicePrincipalEmailField),
                InstitutionProfileDto::getVicePrincipalEmail, InstitutionProfileDto::setVicePrincipalEmail);
        bindProfile(binder.forField(vicePrincipalPhoneField),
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

        // ── Branding ────────────────────────────────────────────────
        bindProfile(binder.forField(logoUrlField),
                InstitutionProfileDto::getLogoUrl, InstitutionProfileDto::setLogoUrl);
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
            ResponseEntity<InstitutionDto> response = (institution.getId() == null)
                    ? service.create(institution)
                    : service.update(institution.getId(), institution);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("HTTP " + response.getStatusCode());
            }
            if (response.getBody() != null) {
                copyInto(response.getBody(), institution);
                binder.readBean(institution);
            }
            Notification.show(I18n.t("administration.institution.save.success"),
                            3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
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
        Notification.show(I18n.t("administration.institution.discard.success"),
                3000, Notification.Position.BOTTOM_END);
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    /** Binds a Vaadin field to a nested {@link InstitutionProfileDto} property, null-safely. */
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

    /** Creates a section card with a header (icon + title) and a responsive FormLayout. */
    private Div createSection(String titleKey, VaadinIcon icon, Field[] fields) {
        Div section = new Div();
        section.addClassName("admin-section");
        section.setWidthFull();

        Div header = new Div();
        header.addClassName("admin-section__header");

        Icon ico = icon.create();
        ico.addClassName("admin-section__icon");

        H4 title = new H4(I18n.t(titleKey));
        title.addClassName("admin-section__title");
        title.addClassName(LumoUtility.Margin.NONE);

        header.add(ico, title);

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

        section.add(header, form);
        return section;
    }

    private static com.vaadin.flow.data.validator.RegexpValidator urlValidator(boolean required) {
        return new com.vaadin.flow.data.validator.RegexpValidator(
                I18n.t("administration.institution.error.invalidUrl"),
                "^(https?://).+") {
            @Override
            public ValidationResult apply(String value, com.vaadin.flow.data.binder.ValueContext context) {
                if (!required && (value == null || value.isBlank())) {
                    return ValidationResult.ok();
                }
                return super.apply(value, context);
            }
        };
    }

    /** In-place copy so the shared reference stays stable across rebuilds. */
    private void copyInto(InstitutionDto src, InstitutionDto dst) {
        if (src == null || dst == null) return;
        dst.setId(src.getId());
        dst.setCode(src.getCode());
        dst.setActive(src.getActive());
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
        dp.setInstitutionCode(sp.getInstitutionCode());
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
    private record Field(Component component, int colspan) {}

    private static Field field(Component c)              { return new Field(c, 1); }
    private static Field wide(Component c, int colspan)  { return new Field(c, colspan); }
}