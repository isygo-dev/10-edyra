package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WellbeingFollowUpActionDto {

    private Long id;
    private LocalDateTime actionAt;
    private String performedBy;
    private String actionText;
}
