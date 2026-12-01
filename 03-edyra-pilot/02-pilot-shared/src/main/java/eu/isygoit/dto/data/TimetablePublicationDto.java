package eu.isygoit.dto.data;

import java.time.Instant;
import java.util.Map;

public record TimetablePublicationDto(
        Long id,
        Long timetableId,
        String timetableCode,
        String schoolClass,
        String schoolYear,
        Long planRunId,
        String scenarioId,
        Long previousPublicationId,
        Instant publishedAt,
        String publishedBy,
        Map<String, Object> snapshot,
        Map<String, Object> changes) {
}
