package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.SchoolYearMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.SchoolYearLinkedFileMapper;
import eu.isygoit.mapper.SchoolYearMapper;
import eu.isygoit.mapper.SchoolYearMinMapper;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.service.impl.SchoolYearMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = SchoolYearMapper.class, minMapper = SchoolYearMinMapper.class)
@InjectService(SchoolYearMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/schoolyear")
public class SchoolYearMultiFileController
        extends MappedMultiFileTenatController<Long, SchoolYear, SchoolYearLinkedFileDto,
        SchoolYearMinDto, SchoolYearDto, SchoolYearMultiFileService>
        implements SchoolYearMultiFileServiceApi {

    @Autowired
    private SchoolYearLinkedFileMapper schoolYearLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return schoolYearLinkedFileMapper;
    }
}