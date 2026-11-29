package eu.isygoit.service.impl;

import eu.isygoit.annotation.*;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Parent;
import eu.isygoit.model.ParentLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.ParentLinkedFileRepository;
import eu.isygoit.repository.ParentRepository;
import eu.isygoit.service.IParentMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Multi-file service implementation for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionMultiFileService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = ParentRepository.class)
@InjectLinkedFileRepository(value = ParentLinkedFileRepository.class)
public class ParentMultiFileService
        extends MultiFileTenantService<Long, Parent, ParentLinkedFile, ParentRepository, ParentLinkedFileRepository>
        implements IParentMultiFileService {

    @Override
    protected String getUploadDirectory() {
        return "/Parent/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(ParentLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("PRLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}