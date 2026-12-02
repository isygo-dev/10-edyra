package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Objective;

import java.util.List;
import java.util.Map;

public final class ObjectiveBuilder {

    public static final String EARLY_COMPACT_DAYS = "early-compact-days";
    public static final String EARLY_COMPACT_DAYS_STRICT = "early-compact-days-strict";
    private static final int COMFORT_TIER = 1;

    private ObjectiveBuilder() {
    }

    public static List<Objective> build(boolean simplified, boolean strict) {
        if (simplified) {
            return List.of();
        }
        String id = strict ? EARLY_COMPACT_DAYS_STRICT : EARLY_COMPACT_DAYS;
        return List.of(new Objective(id, "minimize_slot_cost", 1, COMFORT_TIER, null, null, Map.of()));
    }

    public static boolean isComfortObjective(String id) {
        return EARLY_COMPACT_DAYS.equals(id);
    }
}
