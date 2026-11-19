package eu.isygoit.service.impl;

import eu.isygoit.dto.data.MailMessageDto;
import eu.isygoit.enums.IEnumEmailTemplate;
import eu.isygoit.remote.mms.MmsMailMessageFeignService;
import eu.isygoit.types.MsgTemplateVariables;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEmailNotifier {

    private final MmsMailMessageFeignService mailMessageService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMessageEmailRequested(MessageEmailRequestedEvent event) {
        Map<String, String> variables = Map.of(
                MsgTemplateVariables.V_ITEM_TITLE, event.title(),
                MsgTemplateVariables.V_MESSAGE_CONTENT, event.content());

        for (int index = 0; index < event.recipients().size(); index++) {
            String recipient = event.recipients().get(index);
            try {
                MailMessageDto mailMessage = MailMessageDto.builder()
                        .senderTenant(event.tenant())
                        .templateName(IEnumEmailTemplate.Types.MESSAGE_TEMPLATE)
                        .fromAddr("noreply@lafontaine.com")
                        .toAddr(recipient)
                        .subject(event.title())
                        .variables(MailMessageDto.getVariablesAsString(variables))
                        .build();
                ResponseEntity<?> response = mailMessageService.sendMail(
                        event.tenant(), IEnumEmailTemplate.Types.MESSAGE_TEMPLATE, mailMessage);
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    log.error("Email service rejected message {} for recipient {} of {} (HTTP {})",
                            event.messageId(), index + 1, event.recipients().size(),
                            response == null ? "no response" : response.getStatusCode().value());
                }
            } catch (Exception exception) {
                log.error("Failed to send message {} to recipient {} of {}",
                        event.messageId(), index + 1, event.recipients().size(), exception);
            }
        }
    }
}
