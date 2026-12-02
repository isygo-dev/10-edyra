package eu.isygoit.dto.data;

import java.util.List;

public record TimetablePlanPrecheckDto(
        boolean valid,
        boolean planValidationRequired,
        List<PlanIssue> issues,
        List<TimetablePlanPrecheckCheckDto> checks,
        TimetablePlanRequestSummaryDto requestSummary) {

    public TimetablePlanPrecheckDto {
        issues = issues == null ? List.of() : List.copyOf(issues);
        checks = checks == null ? List.of() : List.copyOf(checks);
    }

    public TimetablePlanPrecheckDto(boolean valid, boolean planValidationRequired, List<PlanIssue> issues) {
        this(valid, planValidationRequired, issues, List.of(), null);
    }
}
