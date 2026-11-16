package eu.isygoit.service.impl;

import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.exception.MessageNoRecipientEmailsException;
import eu.isygoit.exception.MessageNoRecipientGroupsException;
import eu.isygoit.exception.MessageNotFoundException;
import eu.isygoit.exception.MessageNotReadyException;
import eu.isygoit.exception.RecipientGroupNotFoundException;
import eu.isygoit.model.Message;
import eu.isygoit.model.RecipientGroup;
import eu.isygoit.repository.MessageRepository;
import eu.isygoit.repository.RecipientGroupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageEmailService {

    private final MessageRepository messageRepository;
    private final RecipientGroupRepository recipientGroupRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void sendEmail(String tenant, Long messageId) {
        Message message = messageRepository.findByTenantIgnoreCaseAndId(tenant, messageId)
                .orElseThrow(() -> new MessageNotFoundException(
                        "Message not found: id=" + messageId + ", tenant=" + tenant));

        if (message.getStatus() != IEnumMessageStatus.Types.READY) {
            throw new MessageNotReadyException(
                    "Only READY messages can be sent. Current status: " + message.getStatus()
                            + " (messageId=" + messageId + ")");
        }

        if (message.getTargetGroups() == null || message.getTargetGroups().isEmpty()) {
            throw new MessageNoRecipientGroupsException(
                    "Message has no recipient groups (messageId=" + messageId + ")");
        }

        Map<String, String> recipients = new LinkedHashMap<>();
        for (String groupCode : message.getTargetGroups()) {
            RecipientGroup group = recipientGroupRepository
                    .findByTenantIgnoreCaseAndCodeIgnoreCase(tenant, groupCode)
                    .orElseThrow(() -> new RecipientGroupNotFoundException(
                            "Recipient group no longer exists: code=" + groupCode
                                    + ", tenant=" + tenant));

            if (group.getEmails() != null) {
                group.getEmails().stream()
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .forEach(email -> recipients.putIfAbsent(email.toLowerCase(Locale.ROOT), email));
            }
        }

        if (recipients.isEmpty()) {
            throw new MessageNoRecipientEmailsException(
                    "Recipient groups have no email addresses (messageId=" + messageId
                            + ", groups=" + message.getTargetGroups() + ")");
        }

        message.setStatus(IEnumMessageStatus.Types.SENT);
        message.setSendDate(LocalDateTime.now());
        messageRepository.save(message);

        log.info("Publishing MessageEmailRequestedEvent tenant={} messageId={} recipients={}",
                tenant, messageId, recipients.size());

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