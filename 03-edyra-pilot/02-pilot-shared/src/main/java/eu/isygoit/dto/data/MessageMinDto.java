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

/**
 * Transport representation of {@link eu.isygoit.model.Message} — list
 * projection. Mirrors the entity's business fields that the list/cards/grid
 * render; the {@code content} body, the {@code targetGroups} and the
 * {@code attachments} live on the detail DTO.
 *
 * <p>Only server-populated counters ({@code totalRecipients}, {@code readCount})
 * are omitted — the entity no longer carries them; the read-receipts
 * infrastructure is being tracked separately.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MessageMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String title;
    private String sender;
    private LocalDateTime sendDate;
    private LocalDateTime expiryDate;

    private IEnumMessagePriority.Types priority;
    private IEnumMessageType.Types type;
    private IEnumMessageStatus.Types status;
}