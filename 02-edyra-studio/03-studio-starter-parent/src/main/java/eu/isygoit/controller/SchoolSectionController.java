package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SchoolSectionMapper;
import eu.isygoit.mapper.SchoolSectionMinMapper;
import eu.isygoit.model.SchoolSection;
import eu.isygoit.service.impl.SchoolSectionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "SchoolSection", description = "Endpoints for managing school sections")
@RestController
@RequestMapping(path = "/api/v1/private/school-section")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SchoolSectionMapper.class,
        minMapper = SchoolSectionMinMapper.class,
        service = SchoolSectionService.class)
public class SchoolSectionController
        extends MappedCrudTenantController<Long, SchoolSection, SchoolSectionMinDto, SchoolSectionDto, SchoolSectionService>
        implements SchoolSectionServiceApi {
}