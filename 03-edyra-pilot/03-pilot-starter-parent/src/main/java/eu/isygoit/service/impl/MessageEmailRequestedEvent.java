package eu.isygoit.service.impl;

import java.util.List;

public record MessageEmailRequestedEvent(
        String tenant,
        Long messageId,
        String title,
        String content,
        List<String> recipients) {

    public MessageEmailRequestedEvent {
        recipients = List.copyOf(recipients);
    }
}
