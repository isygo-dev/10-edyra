package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Institution general information — mirrors {@code InstitutionProfile}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionProfileDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    // ─── Identity ───────────────────────────────────────────────
    private String legalName;
    private String displayName;
    private String shortName;
    private String institutionType;
    private String fundingType;
    private String legalForm;
    private String registrationNumber;
    private String taxIdentifier;
    private String accreditationBody;
    private String description;
    private Integer foundedYear;
    private LocalDate establishedDate;

    // ─── Address ────────────────────────────────────────────────
    private String campusName;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private Double latitude;
    private Double longitude;

    // ─── Contact ────────────────────────────────────────────────
    private String phone;
    private String phoneAlt;
    private String fax;
    private String contactEmail;
    private String emailAlt;
    private String website;
    private String facebookUrl;
    private String twitterUrl;
    private String linkedinUrl;
    private String instagramUrl;

    // ─── Leadership ─────────────────────────────────────────────
    private String principalName;
    private String principalEmail;
    private String principalPhone;
    private String vicePrincipalName;
    private String vicePrincipalEmail;
    private String vicePrincipalPhone;
    private String academicDirectorName;

    // ─── Academic info ──────────────────────────────────────────
    @Builder.Default
    private List<String> academicLevels = new ArrayList<>();
    private Integer studentCount;
    private Integer teacherCount;
    private Integer staffCount;
    private Integer maxStudentCapacity;
    private String openingHours;

    // ─── Academic context ───────────────────────────────────────
    private String currentSchoolYearCode;
    private String currentAcademicPeriodCode;
    private String gradingSystem;
    private Integer passingGrade;
    private Integer maxGrade;

    // ─── Localization (institution-level defaults) ──────────────
    private String defaultLanguage;
    private String timezone;
    private String dateFormat;
    /**
     * Currency of every amount of the institution.
     */
    private eu.isygoit.enums.IEnumCurrency.Types currency;
    /**
     * Digits numbers and dates are written with.
     */
    private eu.isygoit.enums.IEnumNumeralSystem.Types numeralSystem;

    // ─── Branding ───────────────────────────────────────────────
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor;
    private String secondaryColor;
    private String loginBackgroundImage;
    private boolean showPoweredBy;

    // ─── Institution-level maintenance ──────────────────────────
    private boolean maintenanceMode;
    private String maintenanceMessage;
}