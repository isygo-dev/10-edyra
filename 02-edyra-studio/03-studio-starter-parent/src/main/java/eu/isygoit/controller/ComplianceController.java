package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.dto.data.ComplianceMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.ComplianceMapper;
import eu.isygoit.mapper.ComplianceMinMapper;
import eu.isygoit.model.Compliance;
import eu.isygoit.service.impl.ComplianceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Compliance", description = "Endpoints for managing compliance records")
@RestController
@RequestMapping(path = "/api/v1/private/compliance")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = ComplianceMapper.class,
        minMapper = ComplianceMinMapper.class,
        service = ComplianceService.class)
public class ComplianceController
        extends MappedCrudTenantController<Long, Compliance, ComplianceMinDto, ComplianceDto, ComplianceService>
        implements ComplianceServiceApi {
}