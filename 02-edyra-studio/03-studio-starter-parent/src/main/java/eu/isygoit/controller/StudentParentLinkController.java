package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StudentParentLinkServiceApi;
import eu.isygoit.com.rest.controller.impl.MappedCrudController;
import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.StudentParentLinkMapper;
import eu.isygoit.model.StudentParentLink;
import eu.isygoit.service.impl.StudentParentLinkService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "StudentParentLink", description = "Endpoints for managing student–parent links")
@RestController
@RequestMapping(path = "/api/v1/private/student-parent-link")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = StudentParentLinkMapper.class,
        minMapper = StudentParentLinkMapper.class,
        service = StudentParentLinkService.class)
public class StudentParentLinkController
        extends MappedCrudController<Long, StudentParentLink, StudentParentLinkDto, StudentParentLinkDto, StudentParentLinkService>
        implements StudentParentLinkServiceApi {
}