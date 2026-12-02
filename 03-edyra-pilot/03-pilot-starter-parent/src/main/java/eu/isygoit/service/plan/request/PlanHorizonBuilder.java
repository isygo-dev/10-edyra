package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Horizon;

import java.time.LocalDate;
import java.time.ZoneId;

public final class PlanHorizonBuilder {

    private static final int TICK_SECONDS = 60;

    private PlanHorizonBuilder() {
    }

    public static Horizon build(LocalDate weekStartDate, ZoneId zone) {
        return new Horizon(
                weekStartDate.atStartOfDay(zone).toInstant(),
                weekStartDate.plusWeeks(1).atStartOfDay(zone).toInstant(),
                TICK_SECONDS);
    }
}
