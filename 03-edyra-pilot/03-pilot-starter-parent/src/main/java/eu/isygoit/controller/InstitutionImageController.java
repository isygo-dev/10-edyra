package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.InstitutionFileServiceApi;
import eu.isygoit.api.InstitutionImageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedFileTenantController;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedImageTenantController;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionMinDto;
import eu.isygoit.mapper.InstitutionMapper;
import eu.isygoit.mapper.InstitutionMinMapper;
import eu.isygoit.model.Institution;
import eu.isygoit.service.impl.InstitutionFileService;
import eu.isygoit.service.impl.InstitutionImageService;
import eu.isygoit.service.impl.InstitutionMultiFileService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * The type Institution multi file controller.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = InstitutionMapper.class, minMapper = InstitutionMinMapper.class)
@InjectService(InstitutionMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/institution")
public class InstitutionImageController extends MappedImageTenantController<Long, Institution,
        InstitutionMinDto, InstitutionDto, InstitutionImageService>
        implements InstitutionImageServiceApi {
}
