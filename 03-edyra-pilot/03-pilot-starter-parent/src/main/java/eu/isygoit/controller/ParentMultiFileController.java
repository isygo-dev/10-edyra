package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.ParentMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.ParentLinkedFileMapper;
import eu.isygoit.mapper.ParentMapper;
import eu.isygoit.mapper.ParentMinMapper;
import eu.isygoit.model.Parent;
import eu.isygoit.service.impl.ParentMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Multi-file controller for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionMultiFileController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = ParentMapper.class, minMapper = ParentMinMapper.class)
@InjectService(ParentMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/parent")
public class ParentMultiFileController
        extends MappedMultiFileTenatController<Long, Parent, ParentLinkedFileDto,
        ParentMinDto, ParentDto, ParentMultiFileService>
        implements ParentMultiFileServiceApi {

    @Autowired
    private ParentLinkedFileMapper parentLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return parentLinkedFileMapper;
    }
}