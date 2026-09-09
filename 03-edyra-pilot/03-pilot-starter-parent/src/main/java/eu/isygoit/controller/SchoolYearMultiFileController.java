package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.SchoolYearMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.SchoolYearLinkedFileMapper;
import eu.isygoit.mapper.SchoolYearMapper;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.service.impl.SchoolYearMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * The type SchoolYear multi file controller.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = SchoolYearMapper.class, minMapper = SchoolYearMapper.class)
@InjectService(SchoolYearMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/schoolyear")
public class SchoolYearMultiFileController extends MappedMultiFileTenatController<Long, SchoolYear, SchoolYearLinkedFileDto,
        SchoolYearDto, SchoolYearDto, SchoolYearMultiFileService>
        implements SchoolYearMultiFileServiceApi {

    @Autowired
    private SchoolYearLinkedFileMapper SchoolYearLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return SchoolYearLinkedFileMapper;
    }
}
