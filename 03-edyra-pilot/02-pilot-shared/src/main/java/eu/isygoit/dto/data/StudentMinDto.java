package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumStudentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Student minimal representation — used in lists, lookups, and cross-entity
 * references (e.g. inside enrollment / class DTOs).
 * <p>
 * Mirrors {@link eu.isygoit.model.Student}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StudentMinDto extends FileEntityDto<Long>
        implements IImageUploadDto, IFileUploadDto {

    /**
     * Surrogate identifier. Example: {@code 2451L}.
     */
    private Long id;

    /**
     * Business code unique per tenant. Example: {@code "STU-2024-00451"}.
     */
    private String code;

    /**
     * Honorific. Example: {@code "M."}, {@code "Mme"}, {@code "Mlle"}.
     */
    private String title;

    /**
     * Gender identity. Example: {@code FEMALE}, {@code MALE}.
     */
    private IEnumGender.Types gender;

    /**
     * Internal admission number. Example: {@code "ADM-2024-7890"}.
     */
    private String admissionNumber;

    /**
     * Registration number delivered to the student. Example: {@code "REG-2024-451"}.
     */
    private String registrationNumber;

    /**
     * Soft-activation flag. {@code false} = archived student.
     */
    private IEnumStudentStatus.Types status;

    /**
     * First name. Example: {@code "Yasmine"}.
     */
    private String firstName;

    /**
     * Last name. Example: {@code "Trabelsi"}.
     */
    private String lastName;

    /**
     * Student email. Example: {@code "yasmine.trabelsi@student.greenwood-high.edu"}.
     */
    private String email;

    /**
     * Student phone. Example: {@code "+216 55 123 456"}.
     */
    private String phone;

    /**
     * Storage path or URL of the profile picture (IImageUploadDto).
     */
    private String imagePath;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}