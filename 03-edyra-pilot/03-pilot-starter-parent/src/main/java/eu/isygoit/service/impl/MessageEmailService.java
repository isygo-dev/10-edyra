package eu.isygoit.service.impl;

import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.model.Message;
import eu.isygoit.model.RecipientGroup;
import eu.isygoit.repository.MessageRepository;
import eu.isygoit.repository.RecipientGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageEmailService {

    private final MessageRepository messageRepository;
    private final RecipientGroupRepository recipientGroupRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void sendEmail(String tenant, Long messageId) {
        Message message = messageRepository.findByTenantIgnoreCaseAndId(tenant, messageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found"));
        if (message.getStatus() != IEnumMessageStatus.Types.READY) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only ready messages can be sent");
        }
        if (message.getTargetGroups() == null || message.getTargetGroups().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message has no recipient groups");
        }

        Map<String, String> recipients = new LinkedHashMap<>();
        for (String groupCode : message.getTargetGroups()) {
            RecipientGroup group = recipientGroupRepository.findByTenantIgnoreCaseAndCodeIgnoreCase(tenant, groupCode)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "A message recipient group no longer exists"));
            if (group.getEmails() != null) {
                group.getEmails().stream()
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .forEach(email -> recipients.putIfAbsent(email.toLowerCase(Locale.ROOT), email));
            }
        }
        if (recipients.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message recipient groups have no email addresses");
        }

        message.setStatus(IEnumMessageStatus.Types.SENT);
        message.setSendDate(java.time.LocalDateTime.now());
        messageRepository.save(message);
        eventPublisher.publishEvent(new MessageEmailRequestedEvent(
                tenant,
                messageId,
                value(message.getTitle()),
                value(message.getContent()),
                recipients.values().stream().toList()));
    }

    private String value(String text) {
        return text == null ? "" : text;
    }
}
