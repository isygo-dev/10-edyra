package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.ReportMapper;
import eu.isygoit.mapper.ReportMinMapper;
import eu.isygoit.model.Report;
import eu.isygoit.service.impl.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Report", description = "Endpoints for managing reports")
@RestController
@RequestMapping(path = "/api/v1/private/report")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = ReportMapper.class,
        minMapper = ReportMinMapper.class,
        service = ReportService.class)
public class ReportController
        extends MappedCrudTenantController<Long, Report, ReportMinDto, ReportDto, ReportService>
        implements ReportServiceApi {
}