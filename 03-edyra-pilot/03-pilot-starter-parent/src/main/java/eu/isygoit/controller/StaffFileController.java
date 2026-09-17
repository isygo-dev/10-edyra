package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.StaffFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedFileTenantController;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.mapper.StaffMapper;
import eu.isygoit.mapper.StaffMinMapper;
import eu.isygoit.model.Staff;
import eu.isygoit.service.impl.StaffFileService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Single-file controller for {@link Staff}.
 * <p>
 * Mirrors {@link InstitutionFileController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = StaffMapper.class, minMapper = StaffMinMapper.class)
@InjectService(StaffFileService.class)
@RestController
@RequestMapping("/api/v1/private/staff")
public class StaffFileController
        extends MappedFileTenantController<Long, Staff, StaffMinDto, StaffDto, StaffFileService>
        implements StaffFileServiceApi {
}