package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.SchoolLevelMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.SchoolLevelLinkedFileMapper;
import eu.isygoit.mapper.SchoolLevelMapper;
import eu.isygoit.mapper.SchoolLevelMinMapper;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.service.impl.SchoolLevelMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = SchoolLevelMapper.class, minMapper = SchoolLevelMinMapper.class)
@InjectService(SchoolLevelMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/schoollevel")
public class SchoolLevelMultiFileController
        extends MappedMultiFileTenatController<Long, SchoolLevel, SchoolLevelLinkedFileDto,
        SchoolLevelMinDto, SchoolLevelDto, SchoolLevelMultiFileService>
        implements SchoolLevelMultiFileServiceApi {

    @Autowired
    private SchoolLevelLinkedFileMapper schoolLevelLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return schoolLevelLinkedFileMapper;
    }
}