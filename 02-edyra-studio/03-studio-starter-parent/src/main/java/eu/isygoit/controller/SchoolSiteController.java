package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SchoolSiteDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SchoolSiteMapper;
import eu.isygoit.mapper.SchoolSiteMinMapper;
import eu.isygoit.model.SchoolSite;
import eu.isygoit.service.impl.SchoolSiteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "School Site", description = "Endpoints for managing school sites")
@RestController
@RequestMapping(path = "/api/v1/private/school-site")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = SchoolSiteMapper.class,
        minMapper = SchoolSiteMinMapper.class,
        service = SchoolSiteService.class)
public class SchoolSiteController
        extends MappedCrudTenantController<Long, SchoolSite, SchoolSiteMinDto, SchoolSiteDto, SchoolSiteService>
        implements SchoolSiteServiceApi {
}
