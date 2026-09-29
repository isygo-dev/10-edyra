package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto extends MessageMinDto {

    private String content;

    @Builder.Default
    private List<String> targetProfiles = new ArrayList<>();
    @Builder.Default
    private List<String> targetLevels = new ArrayList<>();
    @Builder.Default
    private List<String> targetClasses = new ArrayList<>();

    private List<ReceiptDto> receipts = new ArrayList<>();

    @Builder.Default
    private List<String> attachments = new ArrayList<>();

    public double getReadRate() {
        if (getTotalRecipients() == 0) return 0;
        return (double) getReadCount() / getTotalRecipients() * 100;
    }
}