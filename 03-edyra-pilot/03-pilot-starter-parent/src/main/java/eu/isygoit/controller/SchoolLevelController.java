package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.SchoolLevelMapper;
import eu.isygoit.mapper.SchoolLevelMinMapper;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.service.impl.SchoolLevelService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "School Level", description = "Endpoints for managing School Level")
@RestController
@RequestMapping(path = "/api/v1/private/school-level")
//@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN')")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = SchoolLevelMapper.class,
        minMapper = SchoolLevelMinMapper.class,
        service = SchoolLevelService.class)
public class SchoolLevelController
        extends MappedCrudTenantController<Long, SchoolLevel, SchoolLevelMinDto, SchoolLevelDto, SchoolLevelService>
        implements SchoolLevelServiceApi {
}