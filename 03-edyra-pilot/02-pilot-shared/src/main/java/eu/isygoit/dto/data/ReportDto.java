package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDto {
    private Long id;
    private String name;
    private ReportType type;           // ACADEMIC, FINANCE, COMPLIANCE, etc.
    private String description;
    private Map<String, Object> parameters;  // e.g., { "dateFrom": "2025-01-01", "dateTo": "2025-12-31", "classes": ["3A", "3B"] }
    private String schedule;           // e.g., "DAILY", "WEEKLY", "MONTHLY", or cron expression
    private List<String> recipients;   // email addresses
    private String format;             // PDF, CSV, EXCEL
    private LocalDateTime lastGeneratedAt;
    private String lastGeneratedBy;
    private boolean active;

    public enum ReportType {
        ACADEMIC, FINANCE, COMPLIANCE, ATTENDANCE, PERFORMANCE, CUSTOM
    }
}