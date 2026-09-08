package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceDto {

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