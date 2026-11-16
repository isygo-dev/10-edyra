package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Outcome of a status change applied to many enrollments at once (e.g. end of school year): how many moved, and the
 * enrollments that were left as they are with the first reason code of each ({@code status.blocker.<code>}).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkTransitionResultDto {

    /**
     * Enrollments moved to the target status.
     */
    private int done;

    /**
     * Enrollments left unchanged.
     */
    private int skipped;

    /**
     * One entry per skipped enrollment: {@code <registration number or code>: <blocker code or error>}.
     */
    @Builder.Default
    private List<String> skippedDetails = new ArrayList<>();
}
