package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto extends AuditableIdAssignableDto<Long> {
    private Long id;
    private String title;
    private String content;
    private String sender;
    private LocalDateTime sendDate;
    private LocalDateTime expiryDate;
    private String priority;          // HIGH, MEDIUM, LOW
    private String type;              // INFO, ALERT, ANNOUNCEMENT
    private String status;            // DRAFT, SENT, ARCHIVED

    // Targeting
    @Builder.Default
    private List<String> targetProfiles = new ArrayList<>(); // FAMILY, TEACHER, STAFF
    @Builder.Default
    private List<String> targetLevels = new ArrayList<>();   // e.g., "3A", "4B"
    @Builder.Default
    private List<String> targetClasses = new ArrayList<>();  // e.g., "3A", "Terminale S"

    // Tracking
    private int totalRecipients;
    private int readCount;
    private List<ReceiptDto> receipts = new ArrayList<>();

    // Attachments (simplified as list of URLs)
    @Builder.Default
    private List<String> attachments = new ArrayList<>();

    // Helper to compute read rate
    public double getReadRate() {
        if (totalRecipients == 0) return 0;
        return (double) readCount / totalRecipients * 100;
    }
}