package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.DepartmentMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentLinkedFileDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.mapper.DepartmentLinkedFileMapper;
import eu.isygoit.mapper.DepartmentMapper;
import eu.isygoit.mapper.DepartmentMinMapper;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.model.Department;
import eu.isygoit.service.impl.DepartmentMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Multi-file controller for {@link Department}.
 * <p>Mirrors {@link StudentMultiFileController} for consistency across the studio domain.
 */
@InjectMapper(mapper = DepartmentMapper.class, minMapper = DepartmentMinMapper.class)
@InjectService(DepartmentMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/department")
public class DepartmentMultiFileController
        extends MappedMultiFileTenatController<Long, Department, DepartmentLinkedFileDto,
        DepartmentMinDto, DepartmentDto, DepartmentMultiFileService>
        implements DepartmentMultiFileServiceApi {

    @Autowired
    private DepartmentLinkedFileMapper departmentLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return departmentLinkedFileMapper;
    }
}