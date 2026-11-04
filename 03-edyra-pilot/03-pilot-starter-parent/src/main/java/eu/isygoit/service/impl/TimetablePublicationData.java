package eu.isygoit.service.impl;

import java.util.List;

public record TimetablePublicationData(String timetableCode,
                                       String timetableName,
                                       String className,
                                       String startDate,
                                       String endDate,
                                       byte[] pdf,
                                       List<Recipient> recipients) {

    public record Recipient(String email, String name, String type) {
    }
}
