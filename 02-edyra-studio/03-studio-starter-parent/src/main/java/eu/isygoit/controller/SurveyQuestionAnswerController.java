package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AnswerServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SurveyQuestionAnswerMinDto;
import eu.isygoit.dto.data.SurveyQuestionSurveyQuestionAnswerDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SurveyQuestionAnswerMapper;
import eu.isygoit.mapper.SurveyQuestionAnswerMinMapper;
import eu.isygoit.model.SurveyQuestionAnswer;
import eu.isygoit.service.impl.SurveyQuestionAnswerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Answer", description = "Endpoints for managing survey answers")
@RestController
@RequestMapping(path = "/api/v1/private/survey-question-answer")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SurveyQuestionAnswerMapper.class,
        minMapper = SurveyQuestionAnswerMinMapper.class,
        service = SurveyQuestionAnswerService.class)
public class SurveyQuestionAnswerController
        extends MappedCrudTenantController<Long, SurveyQuestionAnswer, SurveyQuestionAnswerMinDto, SurveyQuestionSurveyQuestionAnswerDto, SurveyQuestionAnswerService>
        implements AnswerServiceApi {
}