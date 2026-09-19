package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceDto extends AuditableIdAssignableDto<Long> {

    private String className;
    private String subjectName;
    private int year;
    private double averageScore;
    private double passRate;
    private int studentCount;
    private double benchmark;
    private double standardDeviation;
    private double previousYearAverage;
    private int rank;
    private double establishmentAverage;
    private double progressRate;
    private double satisfactionRate;
    private int absenteeismDays;
    private int topScore;
    private int lowScore;
}