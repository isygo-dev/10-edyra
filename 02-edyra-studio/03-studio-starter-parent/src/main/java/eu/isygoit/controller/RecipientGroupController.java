package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.RecipientGroupMapper;
import eu.isygoit.mapper.RecipientGroupMinMapper;
import eu.isygoit.model.RecipientGroup;
import eu.isygoit.service.impl.RecipientGroupService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "RecipientGroup", description = "Endpoints for managing recipient groups")
@RestController
@RequestMapping(path = "/api/v1/private/recipient-group")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = RecipientGroupMapper.class,
        minMapper = RecipientGroupMinMapper.class,
        service = RecipientGroupService.class)
public class RecipientGroupController
        extends MappedCrudTenantController<Long, RecipientGroup, RecipientGroupMinDto, RecipientGroupDto, RecipientGroupService>
        implements RecipientGroupServiceApi {
}