package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Transport representation of {@link eu.isygoit.model.Subject} — detail
 * projection. Adds {@code description} and the list of
 * {@link SubjectForLevelDto} (one entry per level at which the subject is
 * taught).
 *
 * <p>The list is <b>owned</b> by the subject: a save cascades to its
 * children (new entries inserted, removed entries deleted, kept entries
 * updated). A level with no entry is simply not taught.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDto extends SubjectMinDto {

    private String description;

    private List<SubjectForLevelDto> subjectForLevels;
}