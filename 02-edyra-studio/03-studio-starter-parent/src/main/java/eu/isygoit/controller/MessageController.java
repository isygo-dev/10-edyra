package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.MessageMapper;
import eu.isygoit.mapper.MessageMinMapper;
import eu.isygoit.model.Message;
import eu.isygoit.service.impl.MessageEmailService;
import eu.isygoit.service.impl.MessageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Validated
@Tag(name = "Message", description = "Endpoints for managing messages")
@RestController
@RequestMapping(path = "/api/v1/private/message")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = MessageMapper.class,
        minMapper = MessageMinMapper.class,
        service = MessageService.class)
public class MessageController
        extends MappedCrudTenantController<Long, Message, MessageMinDto, MessageDto, MessageService>
        implements MessageServiceApi {

    @Autowired
    private MessageEmailService messageEmailService;

    @Override
    public ResponseEntity<Void> sendEmail(Long id) {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        messageEmailService.sendEmail(tenant, id);
        return ResponseEntity.ok().build();
    }

    @Override
    public List<String> getAvailableProfiles() {
        return List.of("FAMILY", "TEACHER", "STAFF");
    }

    @Override
    public List<String> getAvailableLevels() {
        return List.of("6A", "6B", "5D", "4C", "3A", "3B", "Seconde 1", "Terminale A");
    }

    @Override
    public List<String> getAvailableClasses() {
        return getAvailableLevels();
    }
}