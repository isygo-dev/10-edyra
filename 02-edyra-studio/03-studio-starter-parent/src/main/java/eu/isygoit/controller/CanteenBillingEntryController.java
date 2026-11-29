package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.CanteenBillingEntryServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.CanteenBillingEntryDto;
import eu.isygoit.dto.data.CanteenBillingEntryMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.CanteenBillingEntryMapper;
import eu.isygoit.mapper.CanteenBillingEntryMinMapper;
import eu.isygoit.model.CanteenBillingEntry;
import eu.isygoit.service.impl.CanteenBillingEntryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Canteen billing entry", description = "Endpoints for managing canteen billing entries")
@RestController
@RequestMapping(path = "/api/v1/private/canteen-billing-entry")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = CanteenBillingEntryMapper.class,
        minMapper = CanteenBillingEntryMinMapper.class,
        service = CanteenBillingEntryService.class)
public class CanteenBillingEntryController
        extends MappedCrudTenantController<Long, CanteenBillingEntry, CanteenBillingEntryMinDto,
        CanteenBillingEntryDto, CanteenBillingEntryService>
        implements CanteenBillingEntryServiceApi {
}
