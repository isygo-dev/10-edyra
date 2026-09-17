package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.ParentImageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedImageTenantController;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.mapper.ParentMapper;
import eu.isygoit.mapper.ParentMinMapper;
import eu.isygoit.model.Parent;
import eu.isygoit.service.impl.ParentImageService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Image controller for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionImageController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = ParentMapper.class, minMapper = ParentMinMapper.class)
@InjectService(ParentImageService.class)
@RestController
@RequestMapping("/api/v1/private/parent")
public class ParentImageController
        extends MappedImageTenantController<Long, Parent, ParentMinDto, ParentDto, ParentImageService>
        implements ParentImageServiceApi {
}