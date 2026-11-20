package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_INSTITUTION_PROFILE,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_INSTITUTION_PROFILE_LEGAL_NAME,
                columnNames = {SchemaColumnConstantName.C_LEGAL_NAME}))
public class InstitutionProfile extends AuditableEntity<Long> implements IIdAssignable<Long> {

    @Id
    @SequenceGenerator(name = "institution_profile_seq_generator",
            sequenceName = "institution_profile_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "institution_profile_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    // =================================================================
    // Identity
    // =================================================================

    @Criteria
    @Column(name = SchemaColumnConstantName.C_LEGAL_NAME, length = SchemaConstantSize.LEGAL_NAME)
    private String legalName;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_DISPLAY_NAME, length = SchemaConstantSize.S_NAME)
    private String displayName;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SHORT_NAME, length = SchemaConstantSize.SHORT_NAME)
    private String shortName;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_INSTITUTION_TYPE, length = SchemaConstantSize.INSTITUTION_TYPE)
    private String institutionType;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_FUNDING_TYPE, length = SchemaConstantSize.INSTITUTION_TYPE)
    private String fundingType;

    @Column(name = SchemaColumnConstantName.C_LEGAL_FORM, length = SchemaConstantSize.LEGAL_FORM)
    private String legalForm;

    @Column(name = SchemaColumnConstantName.C_REGISTRATION_NUMBER, length = SchemaConstantSize.REGISTRATION_NUMBER)
    private String registrationNumber;

    @Column(name = SchemaColumnConstantName.C_TAX_IDENTIFIER, length = SchemaConstantSize.REGISTRATION_NUMBER)
    private String taxIdentifier;

    @Column(name = SchemaColumnConstantName.C_ACCREDITATION_BODY, length = SchemaConstantSize.S_NAME)
    private String accreditationBody;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION_LONG)
    private String description;

    @Column(name = SchemaColumnConstantName.C_FOUNDED_YEAR)
    private Integer foundedYear;

    @Column(name = SchemaColumnConstantName.C_ESTABLISHED_DATE)
    private LocalDate establishedDate;

    // =================================================================
    // Address
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_CAMPUS_NAME, length = SchemaConstantSize.S_NAME)
    private String campusName;

    @Column(name = SchemaColumnConstantName.C_ADDRESS_LINE1, length = SchemaConstantSize.ADDRESS_LINE)
    private String addressLine1;

    @Column(name = SchemaColumnConstantName.C_ADDRESS_LINE2, length = SchemaConstantSize.ADDRESS_LINE)
    private String addressLine2;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CITY, length = SchemaConstantSize.CITY)
    private String city;

    @Column(name = SchemaColumnConstantName.C_STATE, length = SchemaConstantSize.STATE)
    private String state;

    @Column(name = SchemaColumnConstantName.C_POSTAL_CODE, length = SchemaConstantSize.POSTAL_CODE)
    private String postalCode;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_COUNTRY, length = SchemaConstantSize.COUNTRY)
    private String country;

    @Column(name = SchemaColumnConstantName.C_LATITUDE)
    private Double latitude;

    @Column(name = SchemaColumnConstantName.C_LONGITUDE)
    private Double longitude;

    // =================================================================
    // Contact
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_PHONE, length = SchemaConstantSize.PHONE)
    private String phone;

    @Column(name = SchemaColumnConstantName.C_PHONE_ALT, length = SchemaConstantSize.PHONE)
    private String phoneAlt;

    @Column(name = SchemaColumnConstantName.C_FAX, length = SchemaConstantSize.PHONE)
    private String fax;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CONTACT_EMAIL, length = SchemaConstantSize.EMAIL)
    private String contactEmail;

    @Column(name = SchemaColumnConstantName.C_EMAIL_ALT, length = SchemaConstantSize.EMAIL)
    private String emailAlt;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_WEBSITE, length = SchemaConstantSize.URL)
    private String website;

    @Column(name = SchemaColumnConstantName.C_FACEBOOK_URL, length = SchemaConstantSize.URL)
    private String facebookUrl;

    @Column(name = SchemaColumnConstantName.C_TWITTER_URL, length = SchemaConstantSize.URL)
    private String twitterUrl;

    @Column(name = SchemaColumnConstantName.C_LINKEDIN_URL, length = SchemaConstantSize.URL)
    private String linkedinUrl;

    @Column(name = SchemaColumnConstantName.C_INSTAGRAM_URL, length = SchemaConstantSize.URL)
    private String instagramUrl;

    // =================================================================
    // Leadership
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_PRINCIPAL_NAME, length = SchemaConstantSize.S_NAME)
    private String principalName;

    @Column(name = SchemaColumnConstantName.C_PRINCIPAL_EMAIL, length = SchemaConstantSize.EMAIL)
    private String principalEmail;

    @Column(name = SchemaColumnConstantName.C_PRINCIPAL_PHONE, length = SchemaConstantSize.PHONE)
    private String principalPhone;

    @Column(name = SchemaColumnConstantName.C_VICE_PRINCIPAL_NAME, length = SchemaConstantSize.S_NAME)
    private String vicePrincipalName;

    @Column(name = SchemaColumnConstantName.C_VICE_PRINCIPAL_EMAIL, length = SchemaConstantSize.EMAIL)
    private String vicePrincipalEmail;

    @Column(name = SchemaColumnConstantName.C_VICE_PRINCIPAL_PHONE, length = SchemaConstantSize.PHONE)
    private String vicePrincipalPhone;

    @Column(name = SchemaColumnConstantName.C_ACADEMIC_DIRECTOR_NAME, length = SchemaConstantSize.S_NAME)
    private String academicDirectorName;

    // =================================================================
    // Academic info
    // =================================================================

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", name = SchemaColumnConstantName.C_ACADEMIC_SCHOOL_LEVELS)
    private List<String> academicLevels;

    @Column(name = SchemaColumnConstantName.C_STUDENT_COUNT)
    private Integer studentCount;

    @Column(name = SchemaColumnConstantName.C_TEACHER_COUNT)
    private Integer teacherCount;

    @Column(name = SchemaColumnConstantName.C_STAFF_COUNT)
    private Integer staffCount;

    @Column(name = SchemaColumnConstantName.C_MAX_STUDENT_CAPACITY)
    private Integer maxStudentCapacity;

    @Column(name = SchemaColumnConstantName.C_OPENING_HOURS, length = SchemaConstantSize.OPENING_HOURS)
    private String openingHours;

    // =================================================================
    // Academic context
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_CURRENT_SCHOOL_YEAR_CODE, length = SchemaConstantSize.CODE)
    private String currentSchoolYearCode;

    @Column(name = SchemaColumnConstantName.C_CURRENT_ACADEMIC_PERIOD_CODE, length = SchemaConstantSize.CODE)
    private String currentAcademicPeriodCode;

    @Column(name = SchemaColumnConstantName.C_GRADING_SYSTEM, length = SchemaConstantSize.GRADING_SYSTEM)
    private String gradingSystem;

    @Column(name = SchemaColumnConstantName.C_PASSING_GRADE)
    private Integer passingGrade;

    @Column(name = SchemaColumnConstantName.C_MAX_GRADE)
    private Integer maxGrade;

    // =================================================================
    // Localization (institution-level defaults)
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_DEFAULT_LANGUAGE, length = SchemaConstantSize.LANGUAGE)
    private String defaultLanguage;

    @Column(name = SchemaColumnConstantName.C_TIMEZONE, length = SchemaConstantSize.TIMEZONE)
    private String timezone;

    @Column(name = SchemaColumnConstantName.C_DATE_FORMAT, length = SchemaConstantSize.DATE_FORMAT)
    private String dateFormat;

    /**
     * Currency of every amount of the institution (fees, payments, budgets, prices).
     */
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CURRENCY, length = eu.isygoit.enums.IEnumCurrency.STR_ENUM_SIZE)
    private eu.isygoit.enums.IEnumCurrency.Types currency;

    /**
     * Digits numbers and dates are written with (Latin 1,600,000 or Arabic-Indic).
     */
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_NUMERAL_SYSTEM, length = eu.isygoit.enums.IEnumNumeralSystem.STR_ENUM_SIZE)
    private eu.isygoit.enums.IEnumNumeralSystem.Types numeralSystem;

    // =================================================================
    // Branding
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_LOGO_URL, length = SchemaConstantSize.URL_LONG)
    private String logoUrl;

    @Column(name = SchemaColumnConstantName.C_FAVICON_URL, length = SchemaConstantSize.URL_LONG)
    private String faviconUrl;

    @Column(name = SchemaColumnConstantName.C_PRIMARY_COLOR, length = SchemaConstantSize.COLOR_CODE)
    private String primaryColor;

    @Column(name = SchemaColumnConstantName.C_SECONDARY_COLOR, length = SchemaConstantSize.COLOR_CODE)
    private String secondaryColor;

    @Column(name = SchemaColumnConstantName.C_LOGIN_BACKGROUND_IMAGE, length = SchemaConstantSize.URL_LONG)
    private String loginBackgroundImage;

    @Column(name = SchemaColumnConstantName.C_SHOW_POWERED_BY)
    private Boolean showPoweredBy;

    // =================================================================
    // Institution-level maintenance
    // =================================================================

    @Criteria
    @Column(name = SchemaColumnConstantName.C_MAINTENANCE_MODE)
    private Boolean maintenanceMode;

    @Column(name = SchemaColumnConstantName.C_MAINTENANCE_MESSAGE, length = SchemaConstantSize.DESCRIPTION)
    private String maintenanceMessage;
}