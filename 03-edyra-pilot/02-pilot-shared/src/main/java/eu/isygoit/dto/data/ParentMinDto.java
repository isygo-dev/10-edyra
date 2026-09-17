package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Parent minimal representation — used in lists, lookups, and cross-entity
 * references (e.g. as father/mother inside {@link StudentParentLinkDto}).
 * <p>
 * Mirrors {@link eu.isygoit.model.Parent}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ParentMinDto extends AuditableIdAssignableDto<Long>
        implements IImageUploadDto, IFileUploadDto {

    /**
     * Surrogate identifier. Example: {@code 3001L}.
     */
    private Long id;

    /**
     * Business code unique per tenant. Example: {@code "PRT-2024-00012"}.
     */
    private String code;

    /**
     * Soft-activation flag. {@code false} = archived parent.
     */
    private Boolean active;

    /**
     * First name. Example: {@code "Mohamed"}.
     */
    private String firstName;

    /**
     * Last name. Example: {@code "Trabelsi"}.
     */
    private String lastName;

    /**
     * Primary email. Example: {@code "mohamed.trabelsi@example.com"}.
     */
    private String email;

    /**
     * Primary phone. Example: {@code "+216 98 111 222"}.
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
    private List<ParentLinkedFileDto> additionalFiles;
}