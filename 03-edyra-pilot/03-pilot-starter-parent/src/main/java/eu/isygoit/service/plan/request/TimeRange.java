package eu.isygoit.service.plan.request;

import java.time.LocalTime;

public record TimeRange(LocalTime start, LocalTime end) {
}
