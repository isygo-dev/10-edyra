package eu.isygoit.dto.data;

public record TimetablePlanPrecheckCheckDto(
        String code,
        String severity,
        String labelKey,
        String scope,
        Long requiredMinutes,
        Long availableMinutes,
        String detailKey,
        String fixHint) {
}
