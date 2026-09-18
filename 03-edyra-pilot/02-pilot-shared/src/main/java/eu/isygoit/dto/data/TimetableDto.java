package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableDto extends TimetableMinDto {

    /**
     * Read-only, resolved display name of the school class.
     */
    private String schoolClassName;

    @Builder.Default
    private List<TimetableSlotDto> slots = new ArrayList<>();
}