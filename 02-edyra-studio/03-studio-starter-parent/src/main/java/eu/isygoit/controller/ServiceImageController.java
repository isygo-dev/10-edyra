package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.ServiceImageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedImageTenantController;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.mapper.ServiceMapper;
import eu.isygoit.mapper.ServiceMinMapper;
import eu.isygoit.service.impl.ServiceImageService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Image controller for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentImageController} for consistency across the studio domain.
 */
@InjectMapper(mapper = ServiceMapper.class, minMapper = ServiceMinMapper.class)
@InjectService(ServiceImageService.class)
@RestController
@RequestMapping("/api/v1/private/service")
public class ServiceImageController
        extends MappedImageTenantController<Long, eu.isygoit.model.Service,
        ServiceMinDto, ServiceDto, ServiceImageService>
        implements ServiceImageServiceApi {
}