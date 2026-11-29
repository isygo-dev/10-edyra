package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SurveyServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SurveyMapper;
import eu.isygoit.mapper.SurveyMinMapper;
import eu.isygoit.model.Survey;
import eu.isygoit.service.impl.SurveyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Survey", description = "Endpoints for managing surveys")
@RestController
@RequestMapping(path = "/api/v1/private/survey")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SurveyMapper.class,
        minMapper = SurveyMinMapper.class,
        service = SurveyService.class)
public class SurveyController
        extends MappedCrudTenantController<Long, Survey, SurveyMinDto, SurveyDto, SurveyService>
        implements SurveyServiceApi {
}