package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.SchoolLevelMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.SchoolLevelLinkedFileMapper;
import eu.isygoit.mapper.SchoolLevelMapper;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.service.impl.SchoolLevelMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * The type SchoolLevel multi file controller.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = SchoolLevelMapper.class, minMapper = SchoolLevelMapper.class)
@InjectService(SchoolLevelMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/schoollevel")
public class SchoolLevelMultiFileController extends MappedMultiFileTenatController<Long, SchoolLevel, SchoolLevelLinkedFileDto,
        SchoolLevelDto, SchoolLevelDto, SchoolLevelMultiFileService>
        implements SchoolLevelMultiFileServiceApi {

    @Autowired
    private SchoolLevelLinkedFileMapper SchoolLevelLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return SchoolLevelLinkedFileMapper;
    }
}
