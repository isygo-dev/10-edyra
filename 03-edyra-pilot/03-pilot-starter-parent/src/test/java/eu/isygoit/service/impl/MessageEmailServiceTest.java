package eu.isygoit.service.impl;

import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.model.Message;
import eu.isygoit.model.RecipientGroup;
import eu.isygoit.repository.MessageRepository;
import eu.isygoit.repository.RecipientGroupRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageEmailServiceTest {

    private static final String TENANT = "school-a";
    private static final Long MESSAGE_ID = 17L;

    @Mock
    private MessageRepository messageRepository;
    @Mock
    private RecipientGroupRepository recipientGroupRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Test
    void publishesOneEventPerUniqueAddressAndMarksMessageSent() {
        Message message = Message.builder()
                .id(MESSAGE_ID)
                .tenant(TENANT)
                .title("School update")
                .content("Important notice")
                .status(IEnumMessageStatus.Types.READY)
                .targetGroups(List.of("RG-1", "RG-2"))
                .build();
        when(messageRepository.findByTenantIgnoreCaseAndId(TENANT, MESSAGE_ID))
                .thenReturn(Optional.of(message));
        when(recipientGroupRepository.findByTenantIgnoreCaseAndCodeIgnoreCase(TENANT, "RG-1"))
                .thenReturn(Optional.of(group(List.of("parent@example.com", "staff@example.com"))));
        when(recipientGroupRepository.findByTenantIgnoreCaseAndCodeIgnoreCase(TENANT, "RG-2"))
                .thenReturn(Optional.of(group(List.of(" PARENT@example.com ", "teacher@example.com"))));
        new MessageEmailService(messageRepository, recipientGroupRepository, eventPublisher)
                .sendEmail(TENANT, MESSAGE_ID);

        ArgumentCaptor<MessageEmailRequestedEvent> eventCaptor =
                ArgumentCaptor.forClass(MessageEmailRequestedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(TENANT, eventCaptor.getValue().tenant());
        assertEquals(MESSAGE_ID, eventCaptor.getValue().messageId());
        assertEquals("School update", eventCaptor.getValue().title());
        assertEquals("Important notice", eventCaptor.getValue().content());
        assertEquals(List.of("parent@example.com", "staff@example.com", "teacher@example.com"),
                eventCaptor.getValue().recipients());
        assertEquals(IEnumMessageStatus.Types.SENT, message.getStatus());
        assertNotNull(message.getSendDate());
        verify(messageRepository).save(message);
    }

    @Test
    void rejectsMessagesWithoutRecipientAddresses() {
        Message message = Message.builder()
                .id(MESSAGE_ID)
                .status(IEnumMessageStatus.Types.READY)
                .targetGroups(List.of("RG-1"))
                .build();
        when(messageRepository.findByTenantIgnoreCaseAndId(TENANT, MESSAGE_ID))
                .thenReturn(Optional.of(message));
        when(recipientGroupRepository.findByTenantIgnoreCaseAndCodeIgnoreCase(TENANT, "RG-1"))
                .thenReturn(Optional.of(group(List.of())));

        assertThrows(ResponseStatusException.class,
                () -> new MessageEmailService(messageRepository, recipientGroupRepository, eventPublisher)
                        .sendEmail(TENANT, MESSAGE_ID));

        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void rejectsDraftMessages() {
        Message message = Message.builder()
                .id(MESSAGE_ID)
                .status(IEnumMessageStatus.Types.DRAFT)
                .targetGroups(List.of("RG-1"))
                .build();
        when(messageRepository.findByTenantIgnoreCaseAndId(TENANT, MESSAGE_ID))
                .thenReturn(Optional.of(message));

        assertThrows(ResponseStatusException.class,
                () -> new MessageEmailService(messageRepository, recipientGroupRepository, eventPublisher)
                        .sendEmail(TENANT, MESSAGE_ID));

        verify(eventPublisher, never()).publishEvent(any());
    }

    private RecipientGroup group(List<String> emails) {
        RecipientGroup group = new RecipientGroup();
        group.setEmails(emails);
        return group;
    }
}
