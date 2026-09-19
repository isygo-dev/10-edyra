package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiWidgetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class KpiDto extends AuditableIdAssignableDto<Long> {
    private Long id;
    private String name;
    private String description;
    private String category;          // e.g., "ACADEMIC", "ATTENDANCE", "SATISFACTION", "FINANCIAL"
    private String unit;              // e.g., "%", "days", "students", "€"
    private double currentValue;
    private double targetValue;
    private double alertThreshold;    // threshold that triggers an alert (e.g., < 60% for pass rate)
    private String status;            // "OK", "WARNING", "CRITICAL"
    private IEnumKpiFrequency.Types calculationFrequency; // "DAILY", "WEEKLY", "MONTHLY", "QUARTERLY"
    private LocalDateTime lastCalculated;
    private IEnumKpiWidgetType.Types widgetType;        // "GAUGE", "CHART", "NUMBER", "PROGRESS"
    private boolean active;

    // Helper to compute status based on current value and threshold
    public void updateStatus() {
        if (currentValue >= targetValue) {
            status = "OK";
        } else if (currentValue >= alertThreshold) {
            status = "WARNING";
        } else {
            status = "CRITICAL";
        }
    }
}