package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.QuestionServiceApi;
import eu.isygoit.com.rest.controller.impl.MappedCrudController;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.dto.data.QuestionMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.QuestionMapper;
import eu.isygoit.mapper.QuestionMinMapper;
import eu.isygoit.model.Question;
import eu.isygoit.service.impl.QuestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Question", description = "Endpoints for managing survey questions")
@RestController
@RequestMapping(path = "/api/v1/private/question")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = QuestionMapper.class,
        minMapper = QuestionMinMapper.class,
        service = QuestionService.class)
public class QuestionController
        extends MappedCrudController<Long, Question, QuestionMinDto, QuestionDto, QuestionService>
        implements QuestionServiceApi {
}