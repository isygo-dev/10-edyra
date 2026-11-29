package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AuditLogServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AuditLogDto;
import eu.isygoit.dto.data.AuditLogMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.AuditLogMapper;
import eu.isygoit.mapper.AuditLogMinMapper;
import eu.isygoit.model.AuditLog;
import eu.isygoit.service.impl.AuditLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "AuditLog", description = "Endpoints for auditing sensitive access")
@RestController
@RequestMapping(path = "/api/v1/private/audit-log")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = AuditLogMapper.class,
        minMapper = AuditLogMinMapper.class,
        service = AuditLogService.class)
public class AuditLogController
        extends MappedCrudTenantController<Long, AuditLog, AuditLogMinDto, AuditLogDto, AuditLogService>
        implements AuditLogServiceApi {
}