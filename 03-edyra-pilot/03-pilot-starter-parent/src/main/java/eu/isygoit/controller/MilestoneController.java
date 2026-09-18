package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.MilestoneServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.MilestoneMapper;
import eu.isygoit.model.Milestone;
import eu.isygoit.service.impl.MilestoneService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Milestone", description = "Endpoints for managing project milestones")
@RestController
@RequestMapping(path = "/api/v1/private/milestone")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = MilestoneMapper.class,
        minMapper = MilestoneMapper.class,
        service = MilestoneService.class)
public class MilestoneController
        extends MappedCrudTenantController<Long, Milestone, MilestoneDto, MilestoneDto, MilestoneService>
        implements MilestoneServiceApi {
}