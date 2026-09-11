package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.AcademicPeriodMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.mapper.AcademicPeriodLinkedFileMapper;
import eu.isygoit.mapper.AcademicPeriodMapper;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.service.impl.AcademicPeriodMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * The type AcademicPeriod multi file controller.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = AcademicPeriodMapper.class, minMapper = AcademicPeriodMapper.class)
@InjectService(AcademicPeriodMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/academicperiod")
public class AcademicPeriodMultiFileController extends MappedMultiFileTenatController<Long, AcademicPeriod, AcademicPeriodLinkedFileDto,
        AcademicPeriodDto, AcademicPeriodDto, AcademicPeriodMultiFileService>
        implements AcademicPeriodMultiFileServiceApi {

    @Autowired
    private AcademicPeriodLinkedFileMapper AcademicPeriodLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return AcademicPeriodLinkedFileMapper;
    }
}
