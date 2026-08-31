package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {

    private Long id;
    private Long enrollmentId;
    private Double amount;
    private LocalDate paymentDate;
    private String paymentMethod;      // "CASH", "CHECK", "TRANSFER", "CARD"
    private String reference;
    private String notes;
}