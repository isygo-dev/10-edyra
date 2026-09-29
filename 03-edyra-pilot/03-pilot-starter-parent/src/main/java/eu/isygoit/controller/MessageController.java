package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.MessageMapper;
import eu.isygoit.mapper.MessageMinMapper;
import eu.isygoit.model.Message;
import eu.isygoit.service.impl.MessageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Message", description = "Endpoints for managing messages")
@RestController
@RequestMapping(path = "/api/v1/private/message")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = MessageMapper.class,
        minMapper = MessageMinMapper.class,
        service = MessageService.class)
public class MessageController
        extends MappedCrudTenantController<Long, Message, MessageMinDto, MessageDto, MessageService>
        implements MessageServiceApi {
}