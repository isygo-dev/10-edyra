package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.ServiceFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedFileTenantController;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.mapper.ServiceMapper;
import eu.isygoit.mapper.ServiceMinMapper;
import eu.isygoit.service.impl.ServiceFileService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Single-file controller for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentFileController} for consistency across the studio domain.
 */
@InjectMapper(mapper = ServiceMapper.class, minMapper = ServiceMinMapper.class)
@InjectService(ServiceFileService.class)
@RestController
@RequestMapping("/api/v1/private/service")
public class ServiceFileController
        extends MappedFileTenantController<Long, eu.isygoit.model.Service,
        ServiceMinDto, ServiceDto, ServiceFileService>
        implements ServiceFileServiceApi {
}