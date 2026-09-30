package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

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
     * Soft-activation flag. {@code false} = archived staff member.
     */
    private Boolean active;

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
    private List<StaffLinkedFileDto> additionalFiles;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}