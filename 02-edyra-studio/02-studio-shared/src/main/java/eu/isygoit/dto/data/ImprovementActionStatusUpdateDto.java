package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumImprovementActionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImprovementActionStatusUpdateDto {
    private IEnumImprovementActionStatus.Types status;
}
