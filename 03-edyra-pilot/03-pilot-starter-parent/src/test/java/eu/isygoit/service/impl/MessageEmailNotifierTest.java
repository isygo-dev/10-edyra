package eu.isygoit.service.impl;

import eu.isygoit.dto.data.MailMessageDto;
import eu.isygoit.enums.IEnumEmailTemplate;
import eu.isygoit.remote.mms.MmsMailMessageService;
import eu.isygoit.types.MsgTemplateVariables;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageEmailNotifierTest {

    @Mock
    private MmsMailMessageService mailMessageService;

    @Test
    void sendsOneEmailToEachQueuedRecipient() throws Exception {
        when(mailMessageService.sendMail(
                eq("school-a"), eq(IEnumEmailTemplate.Types.MESSAGE_TEMPLATE), any()))
                .thenReturn(ResponseEntity.ok().build());

        new MessageEmailNotifier(mailMessageService).onMessageEmailRequested(
                new MessageEmailRequestedEvent(
                        "school-a",
                        17L,
                        "School update",
                        "Important notice",
                        List.of("parent@example.com", "staff@example.com")));

        ArgumentCaptor<MailMessageDto> mailCaptor = ArgumentCaptor.forClass(MailMessageDto.class);
        verify(mailMessageService, times(2)).sendMail(
                eq("school-a"), eq(IEnumEmailTemplate.Types.MESSAGE_TEMPLATE), mailCaptor.capture());
        assertEquals(List.of("parent@example.com", "staff@example.com"),
                mailCaptor.getAllValues().stream().map(MailMessageDto::getToAddr).toList());
        assertEquals("School update",
                mailCaptor.getValue().getVariablesAsMap(mailCaptor.getValue().getVariables())
                        .get(MsgTemplateVariables.V_ITEM_TITLE));
        assertEquals("Important notice",
                mailCaptor.getValue().getVariablesAsMap(mailCaptor.getValue().getVariables())
                        .get(MsgTemplateVariables.V_MESSAGE_CONTENT));
    }
}
