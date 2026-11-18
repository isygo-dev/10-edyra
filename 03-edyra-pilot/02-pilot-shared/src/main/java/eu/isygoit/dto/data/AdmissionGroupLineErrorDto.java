package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A line of a bulk entry that was refused: its number (1-based) and a stable cause code the client translates
 * ({@code admission.group.bulk.error.<cause>}): {@code columns}, {@code name}, {@code email}, {@code limit}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionGroupLineErrorDto {

    private int line;
    private String cause;
}
