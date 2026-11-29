package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SubjectMapper;
import eu.isygoit.mapper.SubjectMinMapper;
import eu.isygoit.model.Subject;
import eu.isygoit.service.impl.SubjectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Subject", description = "Endpoints for managing subjects")
@RestController
@RequestMapping(path = "/api/v1/private/subject")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SubjectMapper.class,
        minMapper = SubjectMinMapper.class,
        service = SubjectService.class)
public class SubjectController
        extends MappedCrudTenantController<Long, Subject, SubjectMinDto, SubjectDto, SubjectService>
        implements SubjectServiceApi {
}