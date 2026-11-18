package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Outcome of the bulk entry of members: how many prospects were registered, how many lines were ignored because the
 * person is already registered for the cohort, and the lines that were refused.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionGroupBulkResultDto {

    private int created;
    private int duplicates;
    @Builder.Default
    private List<AdmissionGroupLineErrorDto> errors = new ArrayList<>();
}
