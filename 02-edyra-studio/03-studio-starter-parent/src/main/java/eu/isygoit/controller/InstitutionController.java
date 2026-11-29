package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.InstitutionServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.InstitutionMapper;
import eu.isygoit.mapper.InstitutionMinMapper;
import eu.isygoit.model.Institution;
import eu.isygoit.service.impl.InstitutionService;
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
@Tag(name = "Institution", description = "Endpoints for managing institution")
@RestController
@RequestMapping(path = "/api/v1/private/institution")
@InjectMapperAndService(handler = StudioExceptionHandler.class, mapper = InstitutionMapper.class, minMapper = InstitutionMinMapper.class, service = InstitutionService.class)
public class InstitutionController extends MappedCrudTenantController<Long, Institution, InstitutionMinDto, InstitutionDto, InstitutionService>
        implements InstitutionServiceApi {

}
