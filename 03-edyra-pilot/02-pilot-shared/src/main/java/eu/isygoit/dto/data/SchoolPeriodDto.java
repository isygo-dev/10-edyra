package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolPeriodDto {
    private Long id;
    private String name;                // e.g., "Trimestre 1", "Semestre 1"
    private String schoolYear;          // e.g., "2025-2026"
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;              // PLANNED, ACTIVE, CLOSED
}