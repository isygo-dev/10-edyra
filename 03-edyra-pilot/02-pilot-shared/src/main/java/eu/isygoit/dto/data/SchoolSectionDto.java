package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Transport representation of {@link eu.isygoit.model.SchoolSection} — detail
 * projection. Adds {@code description} on top of {@link SchoolSectionMinDto}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolSectionDto extends SchoolSectionMinDto {

    private String description;
}