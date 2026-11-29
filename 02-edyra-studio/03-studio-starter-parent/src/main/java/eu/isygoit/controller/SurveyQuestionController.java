package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.QuestionServiceApi;
import eu.isygoit.com.rest.controller.impl.MappedCrudController;
import eu.isygoit.dto.data.SurveyQuestionDto;
import eu.isygoit.dto.data.SurveyQuestionMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SurveyQuestionMapper;
import eu.isygoit.mapper.SurveyQuestionMinMapper;
import eu.isygoit.model.SurveyQuestion;
import eu.isygoit.service.impl.SurveyQuestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Question", description = "Endpoints for managing survey questions")
@RestController
@RequestMapping(path = "/api/v1/private/survey-question")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SurveyQuestionMapper.class,
        minMapper = SurveyQuestionMinMapper.class,
        service = SurveyQuestionService.class)
public class SurveyQuestionController
        extends MappedCrudController<Long, SurveyQuestion, SurveyQuestionMinDto, SurveyQuestionDto, SurveyQuestionService>
        implements QuestionServiceApi {
}