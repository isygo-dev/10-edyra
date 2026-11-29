package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumCanteenBillingEntryType;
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
public class CanteenBillingEntryMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String studentCode;
    private LocalDate transactionDate;
    private IEnumCanteenBillingEntryType.Types type;
    private BigDecimal amount;
    private String currency;
    private String reference;
}
