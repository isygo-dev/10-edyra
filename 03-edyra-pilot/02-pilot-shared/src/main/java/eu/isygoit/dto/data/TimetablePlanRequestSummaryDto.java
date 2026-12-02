package eu.isygoit.dto.data;

import java.time.Instant;

public record TimetablePlanRequestSummaryDto(
        String schoolYear,
        String timezone,
        int classCount,
        int teacherCount,
        int roomCount,
        int resourceCount,
        int taskCount,
        int slotCount,
        int constraintCount,
        int objectiveCount,
        long requiredTeachingMinutes,
        Long teacherWeeklyCapacityMinutes,
        Long classWeeklyCapacityMinutes,
        Long roomWeeklyCapacityMinutes,
        int tickSeconds,
        Instant horizonStart,
        Instant horizonEnd,
        String solverEngine,
        String solverProfile,
        String feasibilityMode,
        Integer maxTimeSeconds,
        Integer workerCount,
        Double gapTolerance,
        Boolean deterministic) {
}
