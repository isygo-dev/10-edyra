package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectDmsLinkedFileService;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.FileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Department;
import eu.isygoit.model.DepartmentFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.DepartmentRepository;
import eu.isygoit.service.IDepartmentFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Single-file service implementation for {@link Department}.
 * <p>Mirrors {@link StudentFileService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = DepartmentRepository.class)
public class DepartmentFileService
        extends FileTenantService<Long, Department, DepartmentRepository>
        implements IDepartmentFileService {

    @Override
    protected String getUploadDirectory() {
        return "/Department/file";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(DepartmentFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("DPTF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}