package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TeachingGroupServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TeachingGroupDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.TeachingGroupMapper;
import eu.isygoit.model.TeachingGroup;
import eu.isygoit.service.impl.TeachingGroupService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "Teaching groups", description = "Manage pedagogical groups")
@RestController
@RequestMapping(path = "/api/v1/private/teaching-group")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = TeachingGroupMapper.class,
        minMapper = TeachingGroupMapper.class,
        service = TeachingGroupService.class)
public class TeachingGroupController
        extends MappedCrudTenantController<Long, TeachingGroup, TeachingGroupDto, TeachingGroupDto,
        TeachingGroupService>
        implements TeachingGroupServiceApi {
}
