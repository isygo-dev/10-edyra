package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumCanteenReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CanteenReservationMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String studentCode;
    private String menuCode;
    private LocalDate mealDate;
    private int quantity;
    private IEnumCanteenReservationStatus.Types status;
}
