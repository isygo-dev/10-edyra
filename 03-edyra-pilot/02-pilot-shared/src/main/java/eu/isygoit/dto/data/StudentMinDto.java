package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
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
     * Soft-activation flag. {@code false} = archived student.
     */
    private Boolean active;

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

    /**
     * Original name of the single attached file (IFileUploadDto).
     */
    private String originalFileName;

    /**
     * Additional multi-file attachments.
     */
    private List<StudentLinkedFileDto> additionalFiles;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}