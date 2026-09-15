package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumScriptLanguage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Full regulation DTO — adds the execution payload on top of {@link RegulationMinDto}.
 * <p>
 * Enums are exposed directly for type safety and automatic Jackson validation.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RegulationDto extends RegulationMinDto {

    // ─── VALUE mode payload ────────────────────────────────────────
    /** Serialized payload for {@code VALUE} mode. */
    private String value;

    // ─── SCRIPT mode payload ───────────────────────────────────────
    private IEnumScriptLanguage.Types scriptLanguage;

    /** Sandboxed expression / script body. */
    private String script;

    /** FQN of the input record, e.g. {@code com.edyra.rules.absence.AbsenceInput}. */
    private String inputType;

    /** FQN of the output record, e.g. {@code com.edyra.rules.absence.AbsenceOutput}. */
    private String outputType;

    /** SHA-256 of {@link #script} — computed server-side, read-only for clients. */
    private String scriptHash;
}