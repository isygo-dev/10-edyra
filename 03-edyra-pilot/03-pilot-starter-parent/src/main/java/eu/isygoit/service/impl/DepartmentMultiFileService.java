package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Department;
import eu.isygoit.model.DepartmentLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.DepartmentLinkedFileRepository;
import eu.isygoit.repository.DepartmentRepository;
import eu.isygoit.service.IDepartmentMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Multi-file service implementation for {@link Department}.
 * <p>Mirrors {@link StudentMultiFileService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = DepartmentRepository.class)
@InjectLinkedFileRepository(value = DepartmentLinkedFileRepository.class)
public class DepartmentMultiFileService
        extends MultiFileTenantService<Long, Department, DepartmentLinkedFile,
        DepartmentRepository, DepartmentLinkedFileRepository>
        implements IDepartmentMultiFileService {

    @Override
    protected String getUploadDirectory() {
        return "/Department/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(DepartmentLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("DPTLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}