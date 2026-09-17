package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.StaffMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.StaffLinkedFileMapper;
import eu.isygoit.mapper.StaffMapper;
import eu.isygoit.mapper.StaffMinMapper;
import eu.isygoit.model.Staff;
import eu.isygoit.service.impl.StaffMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Multi-file controller for {@link Staff}.
 * <p>
 * Mirrors {@link InstitutionMultiFileController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = StaffMapper.class, minMapper = StaffMinMapper.class)
@InjectService(StaffMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/staff")
public class StaffMultiFileController
        extends MappedMultiFileTenatController<Long, Staff, StaffLinkedFileDto,
        StaffMinDto, StaffDto, StaffMultiFileService>
        implements StaffMultiFileServiceApi {

    @Autowired
    private StaffLinkedFileMapper staffLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return staffLinkedFileMapper;
    }
}