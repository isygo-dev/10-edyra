package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private Long message;
    private String recipientName;
    private String recipientProfile;
    private boolean read;
    private LocalDateTime readDate;
}
