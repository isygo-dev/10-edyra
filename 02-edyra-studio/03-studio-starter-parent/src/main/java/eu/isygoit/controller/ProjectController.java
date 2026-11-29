package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.ProjectMapper;
import eu.isygoit.mapper.ProjectMinMapper;
import eu.isygoit.model.Project;
import eu.isygoit.service.impl.ProjectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Project", description = "Endpoints for managing projects")
@RestController
@RequestMapping(path = "/api/v1/private/project")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = ProjectMapper.class,
        minMapper = ProjectMinMapper.class,
        service = ProjectService.class)
public class ProjectController
        extends MappedCrudTenantController<Long, Project, ProjectMinDto, ProjectDto, ProjectService>
        implements ProjectServiceApi {
}