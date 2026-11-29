package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CanteenMenuMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String title;
    private LocalDate mealDate;
    private BigDecimal price;
    private String currency;
    private boolean published;
}
