package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.ImageTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Department;
import eu.isygoit.model.DepartmentFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.DepartmentRepository;
import eu.isygoit.service.IDepartmentImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Image service implementation for {@link Department}.
 * <p>Mirrors {@link StudentImageService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = DepartmentRepository.class)
public class DepartmentImageService
        extends ImageTenantService<Long, Department, DepartmentRepository>
        implements IDepartmentImageService {

    @Override
    protected String getUploadDirectory() {
        return "/Department/image";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(DepartmentFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("DPTI")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}