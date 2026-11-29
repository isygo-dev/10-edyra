package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.KpiMapper;
import eu.isygoit.mapper.KpiMinMapper;
import eu.isygoit.model.Kpi;
import eu.isygoit.service.impl.KpiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Kpi", description = "Endpoints for managing KPIs")
@RestController
@RequestMapping(path = "/api/v1/private/kpi")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = KpiMapper.class,
        minMapper = KpiMinMapper.class,
        service = KpiService.class)
public class KpiController
        extends MappedCrudTenantController<Long, Kpi, KpiMinDto, KpiDto, KpiService>
        implements KpiServiceApi {
}