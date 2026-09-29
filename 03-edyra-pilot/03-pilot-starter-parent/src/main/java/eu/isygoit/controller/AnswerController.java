package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AnswerServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AnswerDto;
import eu.isygoit.dto.data.AnswerMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.AnswerMapper;
import eu.isygoit.mapper.AnswerMinMapper;
import eu.isygoit.model.Answer;
import eu.isygoit.service.impl.AnswerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Answer", description = "Endpoints for managing survey answers")
@RestController
@RequestMapping(path = "/api/v1/private/answer")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = AnswerMapper.class,
        minMapper = AnswerMinMapper.class,
        service = AnswerService.class)
public class AnswerController
        extends MappedCrudTenantController<Long, Answer, AnswerMinDto, AnswerDto, AnswerService>
        implements AnswerServiceApi {
}