package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.BudgetServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.BudgetMapper;
import eu.isygoit.mapper.BudgetMinMapper;
import eu.isygoit.model.Budget;
import eu.isygoit.service.impl.BudgetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Budget", description = "Endpoints for managing Budget")
@RestController
@RequestMapping(path = "/api/v1/private/budget")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = BudgetMapper.class,
        minMapper = BudgetMinMapper.class,
        service = BudgetService.class)
public class BudgetController
        extends MappedCrudTenantController<Long, Budget, BudgetMinDto, BudgetDto, BudgetService>
        implements BudgetServiceApi {
}