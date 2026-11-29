package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.RegulationMapper;
import eu.isygoit.mapper.RegulationMinMapper;
import eu.isygoit.model.Regulation;
import eu.isygoit.service.impl.RegulationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The type School Level controller.
 */
@Slf4j
@Validated
@Tag(name = "Regulation", description = "Endpoints for managing regulation")
@RestController
@RequestMapping(path = "/api/v1/private/regulation")
@InjectMapperAndService(handler = StudioExceptionHandler.class, mapper = RegulationMapper.class, minMapper = RegulationMinMapper.class, service = RegulationService.class)
public class RegulationController extends MappedCrudTenantController<Long, Regulation, RegulationMinDto, RegulationDto, RegulationService>
        implements RegulationServiceApi {

}
