package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.MilestoneServiceApi;
import eu.isygoit.com.rest.controller.impl.MappedCrudController;
import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.MilestoneMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.MilestoneMapper;
import eu.isygoit.mapper.MilestoneMinMapper;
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
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = MilestoneMapper.class,
        minMapper = MilestoneMinMapper.class,
        service = MilestoneService.class)
public class MilestoneController
        extends MappedCrudController<Long, Milestone, MilestoneMinDto, MilestoneDto, MilestoneService>
        implements MilestoneServiceApi {
}