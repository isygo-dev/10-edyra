package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.ParentFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedFileTenantController;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.mapper.ParentMapper;
import eu.isygoit.mapper.ParentMinMapper;
import eu.isygoit.model.Parent;
import eu.isygoit.service.impl.ParentFileService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Single-file controller for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionFileController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = ParentMapper.class, minMapper = ParentMinMapper.class)
@InjectService(ParentFileService.class)
@RestController
@RequestMapping("/api/v1/private/parent")
public class ParentFileController
        extends MappedFileTenantController<Long, Parent, ParentMinDto, ParentDto, ParentFileService>
        implements ParentFileServiceApi {
}