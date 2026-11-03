package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WellbeingFollowUpUpdateDto {

    private String responsible;
    private LocalDate dueDate;
    private IEnumWellbeingFollowUpStatus.Types status;
}
