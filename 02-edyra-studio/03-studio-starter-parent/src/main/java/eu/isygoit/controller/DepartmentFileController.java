package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.DepartmentFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedFileTenantController;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.mapper.DepartmentMapper;
import eu.isygoit.mapper.DepartmentMinMapper;
import eu.isygoit.model.Department;
import eu.isygoit.service.impl.DepartmentFileService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Single-file controller for {@link Department}.
 * <p>Mirrors {@link StudentFileController} for consistency across the studio domain.
 */
@InjectMapper(mapper = DepartmentMapper.class, minMapper = DepartmentMinMapper.class)
@InjectService(DepartmentFileService.class)
@RestController
@RequestMapping("/api/v1/private/department")
public class DepartmentFileController
        extends MappedFileTenantController<Long, Department, DepartmentMinDto, DepartmentDto, DepartmentFileService>
        implements DepartmentFileServiceApi {
}