package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SchoolYearMapper;
import eu.isygoit.mapper.SchoolYearMinMapper;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.service.impl.SchoolYearService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "School Year", description = "Endpoints for managing School Year")
@RestController
@RequestMapping(path = "/api/v1/private/school-year")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SchoolYearMapper.class,
        minMapper = SchoolYearMinMapper.class,
        service = SchoolYearService.class)
public class SchoolYearController
        extends MappedCrudTenantController<Long, SchoolYear, SchoolYearMinDto, SchoolYearDto, SchoolYearService>
        implements SchoolYearServiceApi {
}