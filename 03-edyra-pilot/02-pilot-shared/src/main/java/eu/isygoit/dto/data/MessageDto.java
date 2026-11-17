package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Transport representation of {@link eu.isygoit.model.Message} — detail
 * projection. Adds {@code content}, the targeted recipient-group codes and
 * the attachments list.
 *
 * <p>{@code targetGroups} stores the {@code code} of each
 * {@link eu.isygoit.model.RecipientGroup} the message is addressed to;
 * a group's materialized {@code emails} are resolved server-side at delivery
 * time. Stored as codes (snapshot) so that editing a group later does not
 * retroactively change the audience of already-sent messages.
 *
 * <p>{@code additionalFiles} is the attachment list managed by
 * {@code AdditionalFilesManager} in the form/detail dialogs.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto extends MessageMinDto {

    private String content;

    /**
     * Codes of the {@code RecipientGroup}s targeted by this message.
     */
    @Builder.Default
    private List<String> targetGroups = new ArrayList<>();

    /**
     * Attachments managed through the multi-file upload widget.
     */
    @Builder.Default
    private List<MessageLinkedFileDto> additionalFiles = new ArrayList<>();
}