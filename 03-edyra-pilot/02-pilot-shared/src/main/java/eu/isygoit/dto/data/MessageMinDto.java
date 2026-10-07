package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MessageMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String title;
    private String sender;
    private LocalDateTime sendDate;
    private LocalDateTime expiryDate;

    private IEnumMessagePriority.Types priority;
    private IEnumMessageType.Types type;
    private IEnumMessageStatus.Types status;

    private int totalRecipients;
    private int readCount;
}
