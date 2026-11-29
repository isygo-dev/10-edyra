package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.BudgetLineServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineItemMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.BudgetLineItemMinMapper;
import eu.isygoit.mapper.BudgetLineMapper;
import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.service.impl.BudgetLineService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "BudgetLine", description = "Endpoints for managing BudgetLine")
@RestController
@RequestMapping(path = "/api/v1/private/budget-line")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = BudgetLineMapper.class,
        minMapper = BudgetLineItemMinMapper.class,
        service = BudgetLineService.class)
public class BudgetLineController
        extends MappedCrudTenantController<Long, BudgetLineItem, BudgetLineItemMinDto, BudgetLineItemDto, BudgetLineService>
        implements BudgetLineServiceApi {
}