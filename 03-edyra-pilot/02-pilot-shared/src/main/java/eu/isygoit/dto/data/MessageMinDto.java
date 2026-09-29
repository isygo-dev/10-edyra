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
public class MessageMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String title;
    private String sender;
    private LocalDateTime sendDate;
    private LocalDateTime expiryDate;
    private String priority;
    private String type;
    private String status;
    private int totalRecipients;
    private int readCount;
}
