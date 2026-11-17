package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Transport representation of {@link eu.isygoit.model.RecipientGroup} —
 * detail projection.
 *
 * <p>Adds {@code description} and the three audience lists. Exactly one of
 * {@code schoolLevels}, {@code schoolClasses} or {@code emails} is populated
 * at a time, according to {@code (kind, scope)}:
 *
 * <table>
 *   <tr><th>kind</th><th>scope</th><th>schoolYear</th><th>populated list</th></tr>
 *   <tr><td>STUDENT / PARENT / STAFF</td><td>ALL</td><td>—</td><td>none</td></tr>
 *   <tr><td>STUDENT / PARENT / STAFF</td><td>LEVEL</td><td>required</td><td>schoolLevels</td></tr>
 *   <tr><td>STUDENT / PARENT / STAFF</td><td>CLASS</td><td>required</td><td>schoolClasses</td></tr>
 *   <tr><td>CUSTOM_EMAIL</td><td>NONE</td><td>—</td><td>emails</td></tr>
 * </table>
 *
 * <p>{@code schoolYear} is inherited from {@link RecipientGroupMinDto} — it is
 * the <b>code</b> of the targeted {@link eu.isygoit.model.SchoolYear}, not the
 * entity, so it round-trips as a plain string alongside the other audience
 * codes.
 *
 * <p>{@code emails} is server-computed for non-{@code CUSTOM_EMAIL} kinds —
 * the server recomputes it from {@code (kind, scope, lists)} on every save,
 * and ignores whatever the client sent in that field.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RecipientGroupDto extends RecipientGroupMinDto {

    private String description;

    @Builder.Default
    private List<String> schoolLevels = new ArrayList<>();

    @Builder.Default
    private List<String> schoolClasses = new ArrayList<>();

    @Builder.Default
    private List<String> emails = new ArrayList<>();
}