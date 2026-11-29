package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumPaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;

    /**
     * Write-side of the {@code enrollment} link — id of the parent
     * {@code Enrollment} (non-codifiable).
     */
    private Long enrollment;

    private Double amount;
    private LocalDate paymentDate;
    private IEnumPaymentMethod.Types paymentMethod;
}