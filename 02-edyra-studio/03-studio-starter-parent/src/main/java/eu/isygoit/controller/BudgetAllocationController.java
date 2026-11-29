package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.BudgetAllocationServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.BudgetAllocationMapper;
import eu.isygoit.mapper.BudgetAllocationMinMapper;
import eu.isygoit.model.BudgetAllocation;
import eu.isygoit.service.impl.BudgetAllocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "BudgetAllocation", description = "Endpoints for managing BudgetAllocation")
@RestController
@RequestMapping(path = "/api/v1/private/budget-allocation")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = BudgetAllocationMapper.class,
        minMapper = BudgetAllocationMinMapper.class,
        service = BudgetAllocationService.class)
public class BudgetAllocationController
        extends MappedCrudTenantController<Long, BudgetAllocation, BudgetAllocationMinDto, BudgetAllocationDto, BudgetAllocationService>
        implements BudgetAllocationServiceApi {
}