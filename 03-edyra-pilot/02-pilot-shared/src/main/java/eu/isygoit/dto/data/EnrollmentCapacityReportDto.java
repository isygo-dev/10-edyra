package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentCapacityReportDto {

    private String schoolYear;
    private int nearCapacityThresholdPercent;
    private long unassignedPendingCount;
    private List<ClassCapacity> classes;
    private List<LevelCapacity> levels;

    public enum CapacitySource {
        SCHOOL_CLASS,
        SCHOOL_LEVEL,
        SUM_OF_CLASSES,
        UNKNOWN
    }

    public enum CapacityAlert {
        UNKNOWN,
        NORMAL,
        NEAR_CAPACITY,
        AT_CAPACITY,
        OVER_CAPACITY
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassCapacity {
        private String code;
        private String name;
        private String schoolLevel;
        private String schoolLevelName;
        private Integer capacity;
        private CapacitySource capacitySource;
        private long confirmedCount;
        private long pendingCount;
        private long reEnrolledCount;
        private Double occupancyPercent;
        private Double projectedOccupancyPercent;
        private CapacityAlert alert;
        private Map<String, Long> enrollmentCountsByStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LevelCapacity {
        private String code;
        private String name;
        private Integer capacity;
        private CapacitySource capacitySource;
        private long confirmedCount;
        private long pendingCount;
        private long reEnrolledCount;
        private Double occupancyPercent;
        private Double projectedOccupancyPercent;
        private CapacityAlert alert;
        private Map<String, Long> enrollmentCountsByStatus;
    }
}
