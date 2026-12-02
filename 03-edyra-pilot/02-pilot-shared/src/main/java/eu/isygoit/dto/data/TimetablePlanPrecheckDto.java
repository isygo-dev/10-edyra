package eu.isygoit.dto.data;

import java.util.List;

public record TimetablePlanPrecheckDto(boolean valid, boolean planValidationRequired, List<PlanIssue> issues) {

    public TimetablePlanPrecheckDto {
        issues = issues == null ? List.of() : List.copyOf(issues);
    }
}
