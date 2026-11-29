package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Staff minimal representation — used in lists, lookups, and cross-entity
 * references.
 * <p>
 * Mirrors {@link eu.isygoit.model.Staff}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StaffMinDto extends FileEntityDto<Long>
        implements IImageUploadDto, IFileUploadDto {

    /**
     * Surrogate identifier. Example: {@code 1024L}.
     */
    private Long id;

    /**
     * Business code unique per tenant. Example: {@code "STF-2024-00187"}.
     */
    private String code;

    /**
     * Honorific. Example: {@code "M."}, {@code "Mme"}, {@code "Dr"}, {@code "Pr"}.
     */
    private String title;

    /**
     * Contract legal nature. Example: {@code PERMANENT}, {@code FIXED_TERM}.
     */
    private IEnumContractType.Types contractType;

    /**
     * Soft-activation flag. {@code false} = archived staff member.
     */
    private IEnumStaffStatus.Types status;

    /**
     * First name. Example: {@code "Amina"}.
     */
    private String firstName;

    /**
     * Last name. Example: {@code "Ben Salah"}.
     */
    private String lastName;

    /**
     * Professional email. Example: {@code "amina.bensalah@greenwood-high.edu"}.
     */
    private String email;

    /**
     * Primary phone. Example: {@code "+216 22 345 678"}.
     */
    private String phone;

    /**
     * Gender identity. Example: {@code FEMALE}, {@code MALE}.
     */
    private IEnumGender.Types gender;

    /**
     * Legacy department name. Example: {@code "Science"}.
     */
    private String department;

    /**
     * Department / service. Example: {@code "Science Department"}.
     */
    private String service;

    /**
     * Physical site / campus. Example: {@code "Main Campus"}.
     */
    private String site;

    /**
     * Functional role. Example: {@code TEACHER}, {@code PRINCIPAL}.
     */
    private IEnumStaffRole.Types role;

    /**
     * Storage path or URL of the profile picture (IImageUploadDto).
     */
    private String imagePath;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}