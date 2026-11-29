package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.dto.data.RiskAssessmentMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.RiskAssessmentMapper;
import eu.isygoit.mapper.RiskAssessmentMinMapper;
import eu.isygoit.model.RiskAssessment;
import eu.isygoit.service.impl.RiskAssessmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "RiskAssessment", description = "Endpoints for managing risk assessments")
@RestController
@RequestMapping(path = "/api/v1/private/risk-assessment")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = RiskAssessmentMapper.class,
        minMapper = RiskAssessmentMinMapper.class,
        service = RiskAssessmentService.class)
public class RiskAssessmentController
        extends MappedCrudTenantController<Long, RiskAssessment, RiskAssessmentMinDto, RiskAssessmentDto, RiskAssessmentService>
        implements RiskAssessmentServiceApi {
}