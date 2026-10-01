package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

/**
 * Parent full representation — identity, contact, professional profile,
 * messaging preferences, and platform-access link.
 * <p>
 * Mirrors {@link eu.isygoit.model.Parent}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ParentDto extends ParentMinDto {

    /* ---- Identity ---- */

    /**
     * Honorific. Example: {@code "M."}, {@code "Mme"}, {@code "Dr"}.
     */
    private String title;

    /**
     * Gender identity. Example: {@code MALE}, {@code FEMALE}.
     */
    private IEnumGender.Types gender;

    /**
     * Date of birth. Example: {@code 1980-03-22}.
     */
    private LocalDate birthDate;

    /**
     * National ID / SSN / NIN. Example: {@code "04512389"}.
     */
    private String nationalId;

    /**
     * Nationality. Example: {@code "Tunisia"}.
     */
    private String nationality;

    /* ---- Contact ---- */

    /**
     * Secondary phone. Example: {@code "+216 71 555 666"}.
     */
    private String phoneAlt;

    /**
     * Street address. Example: {@code "22 avenue Habib Bourguiba"}.
     */
    private String address;

    /**
     * City. Example: {@code "Tunis"}.
     */
    private String city;

    /**
     * Postal / ZIP code. Example: {@code "1001"}.
     */
    private String postalCode;

    /**
     * Country. Example: {@code "Tunisia"}.
     */
    private String country;

    /* ---- Professional / personal ---- */

    /**
     * Profession. Example: {@code "Engineer"}.
     */
    private String occupation;

    /**
     * Employer name. Example: {@code "Tunisie Telecom"}.
     */
    private String employer;

    /* ---- Platform / messaging preferences ---- */

    /**
     * Optional link to the {@code Account} / {@code User} for portal access.
     */
    private String accountCode;

    /**
     * Preferred language for notifications. Example: {@code FR}, {@code EN}, {@code AR}.
     */
    private IEnumLanguage.Types preferredLanguage;

    /**
     * Whether the parent accepts email notifications.
     */
    private Boolean receiveEmailNotifications;

    /**
     * Whether the parent accepts SMS notifications.
     */
    private Boolean receiveSmsNotifications;

    /**
     * Whether the parent accepts push notifications.
     */
    private Boolean receivePushNotifications;

    /**
     * Additional multi-file attachments.
     */
    private List<ParentLinkedFileDto> additionalFiles;
}