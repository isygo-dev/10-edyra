package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.SchoolClassMapper;
import eu.isygoit.mapper.SchoolClassMinMapper;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.service.impl.SchoolClassService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "SchoolClass", description = "Endpoints for managing school classes")
@RestController
@RequestMapping(path = "/api/v1/private/school-class")
//@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN')")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = SchoolClassMapper.class,
        minMapper = SchoolClassMinMapper.class,
        service = SchoolClassService.class)
public class SchoolClassController
        extends MappedCrudTenantController<Long, SchoolClass, SchoolClassMinDto, SchoolClassDto, SchoolClassService>
        implements SchoolClassServiceApi {
}