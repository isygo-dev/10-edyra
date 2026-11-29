package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.com.rest.controller.impl.MappedCrudController;
import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.InstitutionProfileMapper;
import eu.isygoit.model.InstitutionProfile;
import eu.isygoit.service.impl.InstitutionProfileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "InstitutionProfile", description = "Endpoints for managing institution profile")
@RestController
@RequestMapping(path = "/api/v1/private/institution-profile")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = InstitutionProfileMapper.class,
        minMapper = InstitutionProfileMapper.class,
        service = InstitutionProfileService.class)
public class InstitutionProfileController
        extends MappedCrudController<Long, InstitutionProfile, InstitutionProfileDto, InstitutionProfileDto, InstitutionProfileService>
        implements InstitutionProfileServiceApi {
}