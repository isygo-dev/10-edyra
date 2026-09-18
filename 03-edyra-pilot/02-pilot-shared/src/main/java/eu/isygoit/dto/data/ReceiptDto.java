package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptDto extends AuditableIdAssignableDto<Long> {
    private String recipientName;
    private String recipientProfile; // FAMILY, TEACHER, STAFF
    private boolean read;
    private LocalDateTime readDate;
}