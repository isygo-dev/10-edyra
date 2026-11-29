package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.ServiceMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceLinkedFileDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.ServiceLinkedFileMapper;
import eu.isygoit.mapper.ServiceMapper;
import eu.isygoit.mapper.ServiceMinMapper;
import eu.isygoit.service.impl.ServiceMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Multi-file controller for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentMultiFileController} for consistency across the studio domain.
 */
@InjectMapper(mapper = ServiceMapper.class, minMapper = ServiceMinMapper.class)
@InjectService(ServiceMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/service")
public class ServiceMultiFileController
        extends MappedMultiFileTenatController<Long, eu.isygoit.model.Service, ServiceLinkedFileDto,
        ServiceMinDto, ServiceDto, ServiceMultiFileService>
        implements ServiceMultiFileServiceApi {

    @Autowired
    private ServiceLinkedFileMapper serviceLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return serviceLinkedFileMapper;
    }
}