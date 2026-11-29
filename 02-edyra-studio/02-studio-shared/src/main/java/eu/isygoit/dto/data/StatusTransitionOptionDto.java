package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * A status the subject may move to, with what currently prevents it. A change is possible when {@code blockers}
 * is empty; the blockers are stable codes the client translates ({@code status.blocker.<code>}).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusTransitionOptionDto {

    /**
     * Name of the target status constant.
     */
    private String status;

    /**
     * The change must come with a reason.
     */
    private boolean reasonRequired;

    /**
     * Codes of the conditions not met yet; empty when the change can be made now.
     */
    @Builder.Default
    private List<String> blockers = new ArrayList<>();
}
