package eu.isygoit.dto.data;

import eu.isygoit.dto.response.ScenarioComparison;

import java.util.List;
import java.util.Map;

public record TimetablePlanComparisonDto(
        ScenarioComparison comparison,
        Map<String, String> taskLabels,
        Map<String, String> resourceLabels,
        Map<String, List<Map<String, Object>>> qualityBySide) {
}
