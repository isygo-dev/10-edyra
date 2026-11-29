package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.DepartmentImageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedImageTenantController;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.mapper.DepartmentMapper;
import eu.isygoit.mapper.DepartmentMinMapper;
import eu.isygoit.model.Department;
import eu.isygoit.service.impl.DepartmentImageService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Image controller for {@link Department}.
 * <p>Mirrors {@link StudentImageController} for consistency across the studio domain.
 */
@InjectMapper(mapper = DepartmentMapper.class, minMapper = DepartmentMinMapper.class)
@InjectService(DepartmentImageService.class)
@RestController
@RequestMapping("/api/v1/private/department")
public class DepartmentImageController
        extends MappedImageTenantController<Long, Department, DepartmentMinDto, DepartmentDto, DepartmentImageService>
        implements DepartmentImageServiceApi {
}