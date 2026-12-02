package eu.isygoit.dto.data;

import java.util.List;

public record PlanIssue(
        String code,
        String severity,
        String entityKind,
        String entityCode,
        String messageKey,
        String message,
        List<String> args,
        String fixHint,
        String deepLink,
        String path) {

    public PlanIssue {
        args = args == null ? List.of() : List.copyOf(args);
    }
}
