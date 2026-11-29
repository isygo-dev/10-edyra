package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TeachingRequirementServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TeachingRequirementDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.TeachingRequirementMapper;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.service.impl.TeachingRequirementService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "Teaching requirements", description = "Manage exact weekly lesson demands")
@RestController
@RequestMapping(path = "/api/v1/private/teaching-requirement")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = TeachingRequirementMapper.class,
        minMapper = TeachingRequirementMapper.class,
        service = TeachingRequirementService.class)
public class TeachingRequirementController
        extends MappedCrudTenantController<Long, TeachingRequirement, TeachingRequirementDto,
        TeachingRequirementDto, TeachingRequirementService>
        implements TeachingRequirementServiceApi {
}
