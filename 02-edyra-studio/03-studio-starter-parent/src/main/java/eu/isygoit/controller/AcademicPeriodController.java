package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AcademicPeriodServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.AcademicPeriodMapper;
import eu.isygoit.mapper.AcademicPeriodMinMapper;
import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.service.impl.AcademicPeriodService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "AcademicPeriod", description = "Endpoints for managing AcademicPeriod")
@RestController
@RequestMapping(path = "/api/v1/private/academicperiod")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = AcademicPeriodMapper.class,
        minMapper = AcademicPeriodMinMapper.class,
        service = AcademicPeriodService.class)
public class AcademicPeriodController
        extends MappedCrudTenantController<Long, AcademicPeriod, AcademicPeriodMinDto, AcademicPeriodDto, AcademicPeriodService>
        implements AcademicPeriodServiceApi {
}